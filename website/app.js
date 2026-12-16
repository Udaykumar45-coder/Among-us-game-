(() => {
  // 1. Twinkling Starfield Backdrop
  const starCanvas = document.getElementById("starfield");
  const starCtx = starCanvas.getContext("2d");
  let stars = [];

  function resizeStars() {
    starCanvas.width = window.innerWidth;
    starCanvas.height = window.innerHeight;
    stars = Array.from({ length: 90 }, () => ({
      x: Math.random() * starCanvas.width,
      y: Math.random() * starCanvas.height,
      r: Math.random() * 1.6 + 0.5,
      s: Math.random() * 0.4 + 0.15,
      a: Math.random() * 0.65 + 0.25,
    }));
  }

  function renderStars() {
    starCtx.clearRect(0, 0, starCanvas.width, starCanvas.height);
    for (const st of stars) {
      st.x -= st.s;
      if (st.x < 0) st.x = starCanvas.width;
      starCtx.fillStyle = `rgba(239, 247, 255, ${st.a})`;
      starCtx.beginPath();
      starCtx.arc(st.x, st.y, st.r, 0, Math.PI * 2);
      starCtx.fill();
    }
    requestAnimationFrame(renderStars);
  }

  window.addEventListener("resize", resizeStars);
  resizeStars();
  renderStars();

  // Shared Crewmate Renderer
  function drawCrewmate(ctx, x, y, scale, color, hat, pet, dir = 1, walk = 0) {
    const bounce = walk > 0 ? Math.abs(Math.sin(walk)) * 3.5 : 0;
    const py = y - bounce;

    if (pet === "alien") {
      const px = x - dir * 28 * scale;
      const ppy = y + 12 * scale;
      ctx.fillStyle = "#3fe04b";
      ctx.strokeStyle = "#0d260f";
      ctx.lineWidth = 2.2 * scale;
      ctx.beginPath();
      ctx.ellipse(px, ppy, 8 * scale, 10 * scale, 0, 0, Math.PI * 2);
      ctx.fill();
      ctx.stroke();
      ctx.fillStyle = "#ffffff";
      ctx.beginPath();
      ctx.arc(px, ppy - 3 * scale, 3 * scale, 0, Math.PI * 2);
      ctx.fill();
      ctx.fillStyle = "#000000";
      ctx.beginPath();
      ctx.arc(px, ppy - 3 * scale, 1.3 * scale, 0, Math.PI * 2);
      ctx.fill();
    } else if (pet === "mini") {
      const px = x - dir * 28 * scale;
      const ppy = y + 12 * scale;
      ctx.fillStyle = color;
      ctx.strokeStyle = "#0c1016";
      ctx.lineWidth = 2.2 * scale;
      roundRect(ctx, px - 7 * scale, ppy - 9 * scale, 14 * scale, 17 * scale, 6 * scale, true, true);
      ctx.fillStyle = "#9be8f5";
      ctx.beginPath();
      ctx.ellipse(px + 2 * scale * dir, ppy - 3 * scale, 5 * scale, 3 * scale, 0, 0, Math.PI * 2);
      ctx.fill();
    }

    ctx.save();
    ctx.translate(x, py);
    ctx.scale(dir, 1);

    ctx.fillStyle = "rgba(0,0,0,0.35)";
    ctx.beginPath();
    ctx.ellipse(0, 20 * scale, 15 * scale, 5 * scale, 0, 0, Math.PI * 2);
    ctx.fill();

    ctx.strokeStyle = "#0c1016";
    ctx.lineWidth = 3 * scale;
    ctx.fillStyle = color;

    // Backpack
    roundRect(ctx, -20 * scale, -8 * scale, 10 * scale, 22 * scale, 5 * scale, true, true);

    // Legs
    const stride = walk > 0 ? Math.sin(walk) * 5.5 : 0;
    roundRect(ctx, (-12 + stride) * scale, 10 * scale, 9 * scale, 12 * scale, 4 * scale, true, true);
    roundRect(ctx, (2 - stride) * scale, 10 * scale, 9 * scale, 12 * scale, 4 * scale, true, true);

    // Body
    roundRect(ctx, -14 * scale, -18 * scale, 28 * scale, 32 * scale, 13 * scale, true, true);

    // Visor
    ctx.fillStyle = "#89e3f5";
    ctx.beginPath();
    ctx.ellipse(6 * scale, -6 * scale, 11 * scale, 7.2 * scale, 0, 0, Math.PI * 2);
    ctx.fill();
    ctx.stroke();

    ctx.fillStyle = "rgba(255,255,255,0.75)";
    ctx.beginPath();
    ctx.ellipse(9 * scale, -8.5 * scale, 4.5 * scale, 2 * scale, 0, 0, Math.PI * 2);
    ctx.fill();

    // Hats
    if (hat === "ears") {
      ctx.fillStyle = "#4e342e";
      ctx.beginPath();
      ctx.moveTo(-10 * scale, -16 * scale);
      ctx.lineTo(-14 * scale, -29 * scale);
      ctx.lineTo(-2 * scale, -18 * scale);
      ctx.closePath();
      ctx.fill();
      ctx.stroke();
      ctx.beginPath();
      ctx.moveTo(2 * scale, -18 * scale);
      ctx.lineTo(10 * scale, -29 * scale);
      ctx.lineTo(12 * scale, -16 * scale);
      ctx.closePath();
      ctx.fill();
      ctx.stroke();
    } else if (hat === "crown") {
      ctx.fillStyle = "#ffd54f";
      ctx.beginPath();
      ctx.moveTo(-10 * scale, -17 * scale);
      ctx.lineTo(-12 * scale, -28 * scale);
      ctx.lineTo(-4 * scale, -22 * scale);
      ctx.lineTo(0, -30 * scale);
      ctx.lineTo(5 * scale, -22 * scale);
      ctx.lineTo(12 * scale, -28 * scale);
      ctx.lineTo(10 * scale, -17 * scale);
      ctx.closePath();
      ctx.fill();
      ctx.stroke();
    } else if (hat === "leaf") {
      ctx.strokeStyle = "#2e7d32";
      ctx.beginPath();
      ctx.moveTo(0, -18 * scale);
      ctx.lineTo(0, -27 * scale);
      ctx.stroke();
      ctx.fillStyle = "#66bb6a";
      ctx.beginPath();
      ctx.ellipse(6 * scale, -27 * scale, 7 * scale, 4 * scale, 0, 0, Math.PI * 2);
      ctx.fill();
    } else if (hat === "cap") {
      ctx.fillStyle = "#1e88e5";
      roundRect(ctx, -12 * scale, -24 * scale, 24 * scale, 9 * scale, 4 * scale, true, true);
      ctx.fillRect(6 * scale, -19 * scale, 12 * scale, 4 * scale);
    }

    ctx.restore();
  }

  function roundRect(ctx, x, y, w, h, r, fill, stroke) {
    ctx.beginPath();
    ctx.moveTo(x + r, y);
    ctx.arcTo(x + w, y, x + w, y + h, r);
    ctx.arcTo(x + w, y + h, x, y + h, r);
    ctx.arcTo(x, y + h, x, y, r);
    ctx.arcTo(x, y, x + w, y, r);
    ctx.closePath();
    if (fill) ctx.fill();
    if (stroke) ctx.stroke();
  }

  // 2. Hero Cafeteria Scene Preview
  const heroCanvas = document.getElementById("heroCrewCanvas");
  const heroCtx = heroCanvas.getContext("2d");
  let heroTick = 0;

  function renderHeroScene() {
    heroTick += 0.05;
    const w = heroCanvas.width;
    const h = heroCanvas.height;
    heroCtx.clearRect(0, 0, w, h);

    // Diagonal Cafeteria Floor
    heroCtx.fillStyle = "#9c9484";
    heroCtx.fillRect(0, 0, w, h);
    heroCtx.strokeStyle = "#8b8373";
    heroCtx.lineWidth = 14;
    for (let d = -h; d < w + h; d += 44) {
      heroCtx.beginPath();
      heroCtx.moveTo(d, 0);
      heroCtx.lineTo(d + h, h);
      heroCtx.stroke();
    }

    // Center Cafeteria Round Table + Emergency Button
    heroCtx.fillStyle = "#336794";
    heroCtx.strokeStyle = "#15222e";
    heroCtx.lineWidth = 4;
    heroCtx.beginPath();
    heroCtx.arc(w / 2, h / 2 + 12, 54, 0, Math.PI * 2);
    heroCtx.fill();
    heroCtx.stroke();

    heroCtx.fillStyle = "#d69b24";
    heroCtx.fillRect(w / 2 - 16, h / 2 - 4, 32, 32);
    heroCtx.fillStyle = "#c94a60";
    heroCtx.fillRect(w / 2 - 10, h / 2 + 2, 20, 20);

    // Animated Crewmates
    drawCrewmate(heroCtx, w / 2 - 120 + Math.sin(heroTick * 0.6) * 28, h / 2 + 35, 1.35, "#f37021", "ears", "alien", 1, heroTick * 2.2);
    drawCrewmate(heroCtx, w / 2 + 115, h / 2 - 20, 1.3, "#50ef39", "none", "mini", -1, heroTick * 1.9);
    drawCrewmate(heroCtx, w / 2 + 82, h / 2 + 78, 1.25, "#d61a1a", "crown", "none", -1, 0);

    requestAnimationFrame(renderHeroScene);
  }
  renderHeroScene();

  // 3. Interactive Polygonal Skeld Blueprint Map
  const mapCanvas = document.getElementById("skeldBlueprintCanvas");
  const mapCtx = mapCanvas.getContext("2d");
  const btnMapCrew = document.getElementById("btnMapCrew");
  const btnMapSabotage = document.getElementById("btnMapSabotage");

  const WORLD_W = 2400;
  const WORLD_H = 1460;
  let mapSabotageMode = false;
  let selectedRoomName = "Cafeteria";

  const rooms = [
    {
      name: "Cafeteria",
      x: 920, y: 120, w: 440, h: 350,
      poly: [[920,196],[996,120],[1284,120],[1360,196],[1360,394],[1284,470],[996,470],[920,394]],
      desc: "Central spawn hub featuring 5 round dining tables with curved benches, the Emergency Meeting button, and an eastern vent connecting to Admin and O2.",
      tasks: ["Emergency Meeting Button (1 per player)"],
      vent: "Vent Group A: Cafeteria ↔ Admin ↔ O2",
    },
    {
      name: "Weapons",
      x: 1580, y: 170, w: 220, h: 210,
      poly: [[1580,170],[1705,170],[1800,265],[1800,380],[1606,380],[1580,354]],
      desc: "Octagonal laser defense bay with a swivel gunner chair and green holographic reticle.",
      tasks: ["Clear Asteroids (Visual Task — twin exterior lasers)"],
      vent: "No direct vent — watch Cafeteria and O2 hallways.",
    },
    {
      name: "O2",
      x: 1470, y: 460, w: 190, h: 160,
      poly: [[1470,524],[1534,460],[1660,460],[1660,620],[1470,620]],
      desc: "Oxygen life-support plant bay. Critical target during O2 sabotage emergencies.",
      tasks: ["Clean O2 Filter", "O2 Sabotage Repair Panel"],
      vent: "Vent Group A: O2 ↔ Cafeteria ↔ Admin",
    },
    {
      name: "Navigation",
      x: 1980, y: 450, w: 240, h: 270,
      poly: [[1980,450],[2125,450],[2220,535],[2220,635],[2125,720],[1980,720]],
      desc: "Pointed forward starship bridge with dual pilot seats and starry front viewport.",
      tasks: ["Chart Course"],
      vent: "Deep bow wing — isolated on east side.",
    },
    {
      name: "Shields",
      x: 1590, y: 890, w: 230, h: 230,
      poly: [[1590,936],[1636,890],[1820,890],[1820,1032],[1732,1120],[1590,1120]],
      desc: "Southeastern deflector bay linking Navigation, Communications, and Storage.",
      tasks: ["Junction to Navigation & Storage"],
      vent: "High-traffic southeast intersection.",
    },
    {
      name: "Communications",
      x: 1270, y: 1120, w: 230, h: 170,
      poly: [[1270,1120],[1500,1120],[1500,1246],[1456,1290],[1314,1290],[1270,1246]],
      desc: "Southern radio & antenna bay off the lower Storage-Shields corridor.",
      tasks: ["Ship Telemetry & Radio Array"],
      vent: "Dead-end southern alcove — check carefully for bodies.",
    },
    {
      name: "Storage",
      x: 940, y: 840, w: 310, h: 400,
      poly: [[940,882],[982,840],[1250,840],[1250,1240],[1035,1240],[940,1145]],
      desc: "Yellow-grid cargo warehouse stacked with 3D green crates and blue/red fuel drums.",
      tasks: ["Fuel Engines"],
      vent: "Central crossroads connecting Cafeteria, Admin, Electrical & Comms.",
    },
    {
      name: "Admin",
      x: 1320, y: 650, w: 260, h: 200,
      poly: [[1320,650],[1580,650],[1580,796],[1526,850],[1320,850]],
      desc: "Mauve-tiled command room housing the green Admin Radar Table and Card Swipe reader.",
      tasks: ["Swipe Card", "Fix Wiring", "Admin Live Crew Radar"],
      vent: "Vent Group A: Admin ↔ Cafeteria ↔ O2",
    },
    {
      name: "Electrical",
      x: 610, y: 690, w: 250, h: 260,
      poly: [[610,690],[860,690],[860,882],[792,950],[610,950]],
      desc: "High-danger power bay with snaking floor cables and yellow lightning breaker cabinets.",
      tasks: ["Fix Wiring", "Lights Sabotage Repair"],
      vent: "Vent Group C: Electrical ↔ MedBay ↔ Security",
    },
    {
      name: "Lower Engine",
      x: 240, y: 860, w: 240, h: 250,
      poly: [[240,860],[480,860],[480,1110],[308,1110],[240,1042]],
      desc: "Houses the massive coral-bronze Lower Engine turbine with cyan plasma nozzles.",
      tasks: ["Align Engine Output (Lower)", "Reactor Sabotage Stabilizer"],
      vent: "Vent Group B: Lower Engine ↔ Reactor ↔ Upper Engine",
    },
    {
      name: "Reactor",
      x: 60, y: 500, w: 210, h: 310,
      poly: [[60,558],[118,500],[270,500],[270,810],[118,810],[60,752]],
      desc: "Western nuclear core chamber glowing cyan at the far left end of The Skeld.",
      tasks: ["Reactor Meltdown Stabilization"],
      vent: "Vent Group B: Reactor ↔ Upper Engine ↔ Lower Engine",
    },
    {
      name: "Upper Engine",
      x: 240, y: 190, w: 240, h: 250,
      poly: [[240,258],[308,190],[480,190],[480,440],[240,440]],
      desc: "Upper propulsion bay with safety railings and engine alignment console.",
      tasks: ["Align Engine Output (Upper)", "Reactor Sabotage Stabilizer"],
      vent: "Vent Group B: Upper Engine ↔ Reactor ↔ Lower Engine",
    },
    {
      name: "Security",
      x: 470, y: 480, w: 170, h: 200,
      poly: [[470,506],[496,480],[640,480],[640,680],[496,680],[470,654]],
      desc: "Live surveillance station monitoring 4 key hallway cameras simultaneously.",
      tasks: ["Security Cameras Live Feed"],
      vent: "Vent Group C: Security ↔ MedBay ↔ Electrical",
    },
    {
      name: "MedBay",
      x: 640, y: 370, w: 230, h: 220,
      poly: [[640,370],[870,370],[870,590],[696,590],[640,534]],
      desc: "Bio-medical bay featuring the glowing emerald MedBay scanner pad.",
      tasks: ["Submit Scan (Visual Task — green bio-scan rings)"],
      vent: "Vent Group C: MedBay ↔ Security ↔ Electrical",
    },
  ];

  const halls = [
    [480,250,440,90],[695,340,80,40],[310,440,85,420],[270,610,200,80],
    [1360,230,220,85],[1660,380,85,510],[1620,515,360,85],[1090,470,90,370],
    [1180,710,140,85],[480,975,460,85],[690,950,85,60],[1250,1030,340,80],[1350,1100,85,40],
  ];

  const sabotages = [
    { label: "☢", x: 165, y: 655 },
    { label: "⚡", x: 735, y: 820 },
    { label: "O2", x: 1565, y: 540 },
  ];

  function renderBlueprint() {
    const sx = mapCanvas.width / WORLD_W;
    const sy = mapCanvas.height / WORLD_H;
    mapCtx.clearRect(0, 0, mapCanvas.width, mapCanvas.height);

    // Halls
    mapCtx.fillStyle = mapSabotageMode ? "rgba(245, 180, 180, 0.58)" : "rgba(135, 184, 216, 0.58)";
    mapCtx.strokeStyle = "rgba(255,255,255,0.65)";
    mapCtx.lineWidth = 1.4;
    for (const [hx, hy, hw, hh] of halls) {
      mapCtx.fillRect(hx * sx, hy * sy, hw * sx, hh * sy);
      mapCtx.strokeRect(hx * sx, hy * sy, hw * sx, hh * sy);
    }

    // Polygonal Rooms
    for (const r of rooms) {
      const isSelected = r.name === selectedRoomName;
      mapCtx.beginPath();
      r.poly.forEach(([px, py], idx) => {
        if (idx === 0) mapCtx.moveTo(px * sx, py * sy);
        else mapCtx.lineTo(px * sx, py * sy);
      });
      mapCtx.closePath();
      mapCtx.fillStyle = mapSabotageMode
        ? (isSelected ? "rgba(255, 62, 62, 0.92)" : "rgba(212, 20, 20, 0.82)")
        : (isSelected ? "rgba(44, 148, 212, 0.92)" : "rgba(27, 99, 153, 0.84)");
      mapCtx.fill();
      mapCtx.strokeStyle = isSelected ? "#ffe58a" : "#ffffff";
      mapCtx.lineWidth = isSelected ? 3 : 2;
      mapCtx.stroke();

      mapCtx.fillStyle = "#ffffff";
      mapCtx.font = "700 11px system-ui, sans-serif";
      mapCtx.textAlign = "center";
      mapCtx.textBaseline = "middle";
      mapCtx.fillText(r.name, (r.x + r.w / 2) * sx, (r.y + r.h / 2) * sy);
    }

    if (mapSabotageMode) {
      for (const s of sabotages) {
        mapCtx.fillStyle = "#e0e5eb";
        mapCtx.strokeStyle = "#1f2730";
        mapCtx.lineWidth = 2.5;
        mapCtx.beginPath();
        mapCtx.arc(s.x * sx, s.y * sy, 16, 0, Math.PI * 2);
        mapCtx.fill();
        mapCtx.stroke();

        mapCtx.fillStyle = "#222a32";
        mapCtx.font = "900 12px system-ui, sans-serif";
        mapCtx.fillText(s.label, s.x * sx, s.y * sy);
      }
    }
  }

  function selectRoom(room) {
    selectedRoomName = room.name;
    document.getElementById("roomRoleTag").textContent = room.name.toUpperCase();
    document.getElementById("roomTitle").textContent = room.name;
    document.getElementById("roomDesc").textContent = room.desc;
    document.getElementById("roomVentInfo").textContent = room.vent;
    const ul = document.getElementById("roomTasksList");
    ul.innerHTML = "";
    for (const t of room.tasks) {
      const li = document.createElement("li");
      li.textContent = t;
      ul.appendChild(li);
    }
    renderBlueprint();
  }

  mapCanvas.addEventListener("click", (e) => {
    const rect = mapCanvas.getBoundingClientRect();
    const wx = ((e.clientX - rect.left) / rect.width) * WORLD_W;
    const wy = ((e.clientY - rect.top) / rect.height) * WORLD_H;
    const found = rooms.find((r) => wx >= r.x && wx <= r.x + r.w && wy >= r.y && wy <= r.y + r.h);
    if (found) selectRoom(found);
  });

  btnMapCrew.addEventListener("click", () => {
    mapSabotageMode = false;
    btnMapCrew.classList.add("active");
    btnMapSabotage.classList.remove("active");
    renderBlueprint();
  });

  btnMapSabotage.addEventListener("click", () => {
    mapSabotageMode = true;
    btnMapSabotage.classList.add("active");
    btnMapCrew.classList.remove("active");
    renderBlueprint();
  });

  renderBlueprint();

  // 4. Interactive Hangar Crewmate Customizer
  const hangarCanvas = document.getElementById("hangarCanvas");
  const hangarCtx = hangarCanvas.getContext("2d");
  const suitColors = [
    ["Orange", "#f37021"], ["Red", "#d61a1a"], ["Blue", "#1e88e5"],
    ["Green", "#137a2d"], ["Lime", "#50ef39"], ["Yellow", "#f4ee3a"],
    ["Purple", "#8e24aa"], ["Cyan", "#00acc1"], ["Pink", "#ee54bb"],
    ["Brown", "#71491e"], ["White", "#eceff1"],
  ];
  const hats = [
    ["ears", "Fox Ears"], ["crown", "Crown"], ["leaf", "Sprout"], ["cap", "Cap"], ["none", "No Hat"],
  ];
  const pets = [
    ["alien", "Green Alien"], ["mini", "Mini Crew"], ["none", "No Pet"],
  ];

  let activeColor = "#f37021";
  let activeHat = "ears";
  let activePet = "alien";

  const swatchBox = document.getElementById("suitSwatches");
  suitColors.forEach(([name, hex], i) => {
    const btn = document.createElement("button");
    btn.type = "button";
    btn.className = "swatch-btn" + (i === 0 ? " active" : "");
    btn.style.background = hex;
    btn.title = name;
    btn.setAttribute("aria-label", name + " suit");
    btn.addEventListener("click", () => {
      activeColor = hex;
      document.querySelectorAll(".swatch-btn").forEach((b) => b.classList.remove("active"));
      btn.classList.add("active");
    });
    swatchBox.appendChild(btn);
  });

  const hatBox = document.getElementById("hatChips");
  hats.forEach(([id, label], i) => {
    const btn = document.createElement("button");
    btn.type = "button";
    btn.className = "choice-chip" + (i === 0 ? " active" : "");
    btn.textContent = label;
    btn.addEventListener("click", () => {
      activeHat = id;
      hatBox.querySelectorAll(".choice-chip").forEach((b) => b.classList.remove("active"));
      btn.classList.add("active");
    });
    hatBox.appendChild(btn);
  });

  const petBox = document.getElementById("petChips");
  pets.forEach(([id, label], i) => {
    const btn = document.createElement("button");
    btn.type = "button";
    btn.className = "choice-chip" + (i === 0 ? " active" : "");
    btn.textContent = label;
    btn.addEventListener("click", () => {
      activePet = id;
      petBox.querySelectorAll(".choice-chip").forEach((b) => b.classList.remove("active"));
      btn.classList.add("active");
    });
    petBox.appendChild(btn);
  });

  const nameInput = document.getElementById("crewNameInput");
  const nameLabel = document.getElementById("previewNameLabel");
  nameInput.addEventListener("input", () => {
    nameLabel.textContent = nameInput.value.trim() || "Orange";
  });

  let hangarTick = 0;
  function renderHangar() {
    hangarTick += 0.04;
    hangarCtx.clearRect(0, 0, hangarCanvas.width, hangarCanvas.height);
    drawCrewmate(hangarCtx, 152, 148, 2.35, activeColor, activeHat, activePet, 1, Math.sin(hangarTick) * 0.4 > 0 ? hangarTick * 2 : 0);
    requestAnimationFrame(renderHangar);
  }
  renderHangar();
})();
