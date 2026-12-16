package com.example.data

enum class RoomPhase {
    LOBBY, PLAYING, MEETING, ENDED
}

enum class PlayerRole {
    CREW, IMPOSTOR
}

enum class RolePreference(val label: String) {
    RANDOM("Crew + Random"),
    CREW("Crewmate"),
    IMPOSTOR("Impostor"),
}

enum class HatType(val id: String, val label: String) {
    EARS("ears", "Fox Ears"),
    CROWN("crown", "Crown"),
    LEAF("leaf", "Sprout"),
    CAP("cap", "Cap"),
    NONE("none", "No Hat");

    companion object {
        fun fromId(id: String?): HatType = entries.firstOrNull { it.id == id } ?: EARS
    }
}

enum class PetType(val id: String, val label: String) {
    ALIEN("alien", "Green Alien"),
    MINI("mini", "Mini Crew"),
    NONE("none", "No Pet");

    companion object {
        fun fromId(id: String?): PetType = entries.firstOrNull { it.id == id } ?: ALIEN
    }
}

enum class MatchWinner {
    NONE, CREW, TASKS, IMPOSTOR
}

enum class MonitorOverlayType {
    NONE, SECURITY_CAMS, ADMIN_TABLE
}

data class UserProfile(
    val nickname: String = "Orange",
    val suitColor: String = "#F37021",
    val hat: HatType = HatType.EARS,
    val pet: PetType = PetType.ALIEN,
    val matchesPlayed: Long = 0L,
    val wins: Long = 0L,
)

data class GameRoom(
    val roomCode: String = "THE SKELD",
    val hostUid: String = "local_player",
    val roomPhase: RoomPhase = RoomPhase.LOBBY,
    val tasksDone: Long = 0L,
    val totalTasks: Long = 18L,
    val sabotage: String = "",
    val matchWinner: MatchWinner = MatchWinner.NONE,
    val meetingCallerUid: String = "",
    val meetingReason: String = "",
    val voteSecondsLeft: Int = 59,
)

data class RoomPlayer(
    val id: String,
    val bot: Boolean = false,
    val name: String,
    val colorHex: String,
    val hat: HatType = HatType.NONE,
    val pet: PetType = PetType.NONE,
    val x: Double = 1140.0,
    val y: Double = 295.0,
    val dir: Int = 1,
    val walkPhase: Float = 0f,
    val petX: Float = 1112f,
    val petY: Float = 307f,
    val alive: Boolean = true,
    val playerRole: PlayerRole = PlayerRole.CREW,
    val tasks: List<String> = emptyList(),
    val doneTasks: List<String> = emptyList(),
    val venting: Boolean = false,
    val currentVentId: Int? = null,
    val meetingUsed: Boolean = false,
    val voteTarget: String = "",
) {
    val posX: Float get() = x.toFloat()
    val posY: Float get() = y.toFloat()
}

data class ReportedBody(
    val id: String,
    val victimId: String,
    val victimName: String,
    val colorHex: String,
    val x: Double,
    val y: Double,
)

data class MissionLog(
    val id: String,
    val message: String,
)

enum class BannerStyle {
    ROLE_REVEAL, MEETING_ALERT, VICTORY, DEFEAT
}

data class EventBannerState(
    val title: String,
    val subtitle: String,
    val style: BannerStyle = BannerStyle.ROLE_REVEAL,
    val isImpostorRole: Boolean = false,
    val isBodyReport: Boolean = false,
)

data class KillCutsceneState(
    val killerColorHex: String,
    val killerHat: HatType,
    val victimColorHex: String,
    val victimName: String,
)

data class EjectionSequenceState(
    val message: String,
    val ejectedColorHex: String?,
    val ejectedHat: HatType = HatType.NONE,
)
