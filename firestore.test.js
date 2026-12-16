const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_1";
const BOB_UID = "bob_uid_2";
const CHARLIE_UID = "charlie_uid_3";
const ROOM_CODE = "K9X4P";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: denied across users and rooms", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("rooms").doc(ROOM_CODE).get());
  await assertFails(unauthDb.collection("rooms").where("memberUids", "array-contains", ALICE_UID).get());
});

test("User profile: owner create, partial update, cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      nickname: "Nova",
      suitColor: "#43D9E8",
      matchesPlayed: 0,
      wins: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      nickname: "Commander",
      matchesPlayed: 1,
      wins: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read & update must fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      nickname: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field & future timestamp must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Multiplayer room: create, join, filtered list, player sync, gameplay, and terminal lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // 1. Alice creates room
  await assertSucceeds(
    aliceDb.collection("rooms").doc(ROOM_CODE).set({
      hostUid: ALICE_UID,
      roomCode: ROOM_CODE,
      phase: "LOBBY",
      memberUids: [ALICE_UID],
      tasksDone: 0,
      totalTasks: 0,
      sabotage: "",
      winner: "",
      meetingCallerUid: "",
      meetingReason: "",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("rooms").doc(ROOM_CODE).collection("players").doc(ALICE_UID).set({
      roomId: ROOM_CODE,
      uid: ALICE_UID,
      bot: false,
      name: "Alice",
      colorHex: "#43D9E8",
      x: 490,
      y: 350,
      alive: true,
      role: "CREW",
      tasks: [],
      doneTasks: [],
      venting: false,
      meetingUsed: false,
      voteTarget: "",
      memberUids: [ALICE_UID],
      createdAt: past,
      updatedAt: past,
    })
  );

  // Unfiltered list on rooms must fail
  await assertFails(bobDb.collection("rooms").get());

  // 2. Bob joins room
  await assertSucceeds(
    bobDb.collection("rooms").doc(ROOM_CODE).update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    bobDb.collection("rooms").doc(ROOM_CODE).collection("players").doc(BOB_UID).set({
      roomId: ROOM_CODE,
      uid: BOB_UID,
      bot: false,
      name: "Bob",
      colorHex: "#FF657F",
      x: 505,
      y: 345,
      alive: true,
      role: "CREW",
      tasks: [],
      doneTasks: [],
      venting: false,
      meetingUsed: false,
      voteTarget: "",
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: past,
      updatedAt: past,
    })
  );

  // Sync Alice player doc memberUids
  await assertSucceeds(
    bobDb.collection("rooms").doc(ROOM_CODE).collection("players").doc(ALICE_UID).update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Filtered queries succeed for Bob, fail for Charlie (non-member)
  await assertSucceeds(
    bobDb.collection("rooms").where("memberUids", "array-contains", BOB_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("rooms").doc(ROOM_CODE).collection("players").where("memberUids", "array-contains", BOB_UID).get()
  );
  await assertFails(
    charlieDb.collection("rooms").doc(ROOM_CODE).collection("players").where("memberUids", "array-contains", BOB_UID).get()
  );

  // 3. Host starts match & assigns roles
  await assertSucceeds(
    aliceDb.collection("rooms").doc(ROOM_CODE).update({
      phase: "PLAYING",
      totalTasks: 4,
      tasksDone: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("rooms").doc(ROOM_CODE).collection("players").doc(BOB_UID).update({
      role: "IMPOSTOR",
      tasks: [],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // 4. Bob creates body & Alice logs event
  await assertSucceeds(
    bobDb.collection("rooms").doc(ROOM_CODE).collection("bodies").doc("body_1").set({
      roomId: ROOM_CODE,
      victimId: ALICE_UID,
      victimName: "Alice",
      colorHex: "#43D9E8",
      x: 490,
      y: 350,
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("rooms").doc(ROOM_CODE).collection("logs").doc("log_1").set({
      roomId: ROOM_CODE,
      authorUid: ALICE_UID,
      message: "Match started.",
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: past,
    })
  );

  // 5. End game locks room from further edits
  await assertSucceeds(
    aliceDb.collection("rooms").doc(ROOM_CODE).update({
      phase: "ENDED",
      winner: "IMPOSTOR",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    aliceDb.collection("rooms").doc(ROOM_CODE).update({
      phase: "PLAYING",
      winner: "",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});
