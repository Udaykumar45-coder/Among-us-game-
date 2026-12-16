package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BannerStyle
import com.example.data.EjectionSequenceState
import com.example.data.EventBannerState
import com.example.data.GameRoom
import com.example.data.HatType
import com.example.data.KillCutsceneState
import com.example.data.MatchWinner
import com.example.data.MissionLog
import com.example.data.MonitorOverlayType
import com.example.data.PetType
import com.example.data.PlayerRole
import com.example.data.ProfilePreferencesStore
import com.example.data.ReportedBody
import com.example.data.RolePreference
import com.example.data.RoomPhase
import com.example.data.RoomPlayer
import com.example.data.ShipMap
import com.example.data.TaskMiniGameType
import com.example.data.TaskStation
import com.example.data.UserProfile
import com.example.ui.theme.SuitPalette
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

data class RoomSnapshotBundle(
    val room: GameRoom = GameRoom(),
    val players: List<RoomPlayer> = emptyList(),
    val bodies: List<ReportedBody> = emptyList(),
    val logs: List<MissionLog> = emptyList(),
)

class SpaceMatesViewModel(
    private val profileStore: ProfilePreferencesStore,
) : ViewModel() {

    val currentUserId: String = "player_local"

    val profileState: StateFlow<UserProfile> = profileStore.profileFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UserProfile(),
        )

    private val _roomBundle = MutableStateFlow(RoomSnapshotBundle())
    val roomBundle: StateFlow<RoomSnapshotBundle> = _roomBundle.asStateFlow()

    private val _rolePreference = MutableStateFlow(RolePreference.RANDOM)
    val rolePreference: StateFlow<RolePreference> = _rolePreference.asStateFlow()

    private val _botCount = MutableStateFlow(6)
    val botCount: StateFlow<Int> = _botCount.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _activeTaskStation = MutableStateFlow<TaskStation?>(null)
    val activeTaskStation: StateFlow<TaskStation?> = _activeTaskStation.asStateFlow()

    private val _monitorOverlay = MutableStateFlow(MonitorOverlayType.NONE)
    val monitorOverlay: StateFlow<MonitorOverlayType> = _monitorOverlay.asStateFlow()

    private val _killCooldownSec = MutableStateFlow(0f)
    val killCooldownSec: StateFlow<Float> = _killCooldownSec.asStateFlow()

    private val _eventBanner = MutableStateFlow<EventBannerState?>(null)
    val eventBanner: StateFlow<EventBannerState?> = _eventBanner.asStateFlow()

    private val _killCutscene = MutableStateFlow<KillCutsceneState?>(null)
    val killCutscene: StateFlow<KillCutsceneState?> = _killCutscene.asStateFlow()

    private val _ejectionSequence = MutableStateFlow<EjectionSequenceState?>(null)
    val ejectionSequence: StateFlow<EjectionSequenceState?> = _ejectionSequence.asStateFlow()

    private val _visualTaskEffects = MutableStateFlow<Map<String, String>>(emptyMap())
    val visualTaskEffects: StateFlow<Map<String, String>> = _visualTaskEffects.asStateFlow()

    private val _ventFlashPos = MutableStateFlow<Pair<Float, Float>?>(null)
    val ventFlashPos: StateFlow<Pair<Float, Float>?> = _ventFlashPos.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private var simJob: Job? = null
    private var voteTimerJob: Job? = null
    private var bannerJob: Job? = null
    private var cutsceneJob: Job? = null
    private var ejectionJob: Job? = null
    private var logCounter = 0L
    private var recordedEndForMatch = false
    private var stepAudioAcc = 0f

    @Volatile
    private var joyInputX = 0f

    @Volatile
    private var joyInputY = 0f

    private data class BotAiState(
        var targetX: Float? = null,
        var targetY: Float? = null,
        var waitSec: Float = 0f,
    )

    private val botAiStates = mutableMapOf<String, BotAiState>()

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun toggleMute() {
        val next = !_isMuted.value
        _isMuted.value = next
        SoundEffects.muted = next
        if (!next) SoundEffects.playClick()
    }

    fun setRolePreference(pref: RolePreference) {
        _rolePreference.value = pref
    }

    fun setBotCount(count: Int) {
        _botCount.value = count.coerceIn(3, 7)
    }

    fun updateProfile(nickname: String, suitColor: String, hat: HatType, pet: PetType) {
        viewModelScope.launch {
            profileStore.saveAppearance(nickname, suitColor, hat, pet)
        }
    }

    fun setJoystickInput(dx: Float, dy: Float) {
        joyInputX = dx
        joyInputY = dy
    }

    fun closeMonitorOverlay() {
        _monitorOverlay.value = MonitorOverlayType.NONE
    }

    fun startMatch(
        nickname: String,
        suitColor: String,
        hat: HatType,
        pet: PetType,
        forceImpostor: Boolean = false,
    ) {
        SoundEffects.playClick()
        viewModelScope.launch {
            profileStore.saveAppearance(nickname, suitColor, hat, pet)
        }
        recordedEndForMatch = false
        _activeTaskStation.value = null
        _monitorOverlay.value = MonitorOverlayType.NONE
        _killCutscene.value = null
        _ejectionSequence.value = null
        _visualTaskEffects.value = emptyMap()
        joyInputX = 0f
        joyInputY = 0f
        botAiStates.clear()
        voteTimerJob?.cancel()

        val safeName = nickname.trim().ifBlank { "Orange" }.take(12)
        val totalBots = _botCount.value.coerceIn(3, 7)

        val fallbackColor = SuitPalette.firstOrNull { !it.hex.equals(suitColor, ignoreCase = true) }?.hex ?: "#EC407A"
        val players = mutableListOf<RoomPlayer>()

        val myAngle = Random.nextFloat() * (2f * PI.toFloat())
        val myX = 1140.0 + cos(myAngle) * 85.0
        val myY = 295.0 + sin(myAngle) * 65.0
        players.add(
            RoomPlayer(
                id = currentUserId,
                bot = false,
                name = safeName,
                colorHex = suitColor,
                hat = hat,
                pet = pet,
                x = myX,
                y = myY,
                petX = (myX - 28.0).toFloat(),
                petY = (myY + 12.0).toFloat(),
            )
        )

        val presets = ShipMap.botPresets.take(totalBots)
        presets.forEachIndexed { idx, preset ->
            val angle = Random.nextFloat() * (2f * PI.toFloat())
            val bx = 1140.0 + cos(angle) * 85.0
            val by = 295.0 + sin(angle) * 65.0
            val botColor = if (preset.colorHex.equals(suitColor, ignoreCase = true)) fallbackColor else preset.colorHex
            players.add(
                RoomPlayer(
                    id = "bot_$idx",
                    bot = true,
                    name = preset.name,
                    colorHex = botColor,
                    hat = preset.hat,
                    pet = preset.pet,
                    x = bx,
                    y = by,
                    petX = (bx - 26.0).toFloat(),
                    petY = (by + 12.0).toFloat(),
                )
            )
        }

        val impostorIndex = when {
            forceImpostor || _rolePreference.value == RolePreference.IMPOSTOR -> 0
            _rolePreference.value == RolePreference.CREW -> Random.nextInt(1, players.size)
            else -> Random.nextInt(players.size)
        }

        val assignedPlayers = players.mapIndexed { idx, p ->
            val isImp = idx == impostorIndex
            val tasks = if (isImp) emptyList() else ShipMap.stations.shuffled().take(5).map { it.id }
            p.copy(
                playerRole = if (isImp) PlayerRole.IMPOSTOR else PlayerRole.CREW,
                tasks = tasks,
                doneTasks = emptyList(),
                alive = true,
                venting = false,
                currentVentId = null,
                meetingUsed = false,
                voteTarget = "",
            )
        }

        val goal = ((assignedPlayers.size - 1) * 3).coerceAtLeast(15).toLong()
        _killCooldownSec.value = 10f

        _roomBundle.value = RoomSnapshotBundle(
            room = GameRoom(
                roomCode = "THE SKELD",
                hostUid = currentUserId,
                roomPhase = RoomPhase.PLAYING,
                tasksDone = 0L,
                totalTasks = goal,
                sabotage = "",
                matchWinner = MatchWinner.NONE,
            ),
            players = assignedPlayers,
            bodies = emptyList(),
            logs = listOf(nextLog("Match launched on The Skeld. ${assignedPlayers.size} crew aboard.")),
        )

        val me = assignedPlayers.first()
        showBanner(
            title = if (me.playerRole == PlayerRole.IMPOSTOR) "IMPOSTOR" else "CREWMATE",
            subtitle = if (me.playerRole == PlayerRole.IMPOSTOR) {
                "Eliminate the crew without getting caught"
            } else {
                "There is 1 Impostor among us"
            },
            style = BannerStyle.ROLE_REVEAL,
            isImpostorRole = me.playerRole == PlayerRole.IMPOSTOR,
            durationMs = 2700L,
        )
        SoundEffects.playMeeting()
        startSimulationLoop()
    }

    fun returnToHangar() {
        simJob?.cancel()
        simJob = null
        voteTimerJob?.cancel()
        voteTimerJob = null
        bannerJob?.cancel()
        bannerJob = null
        cutsceneJob?.cancel()
        cutsceneJob = null
        ejectionJob?.cancel()
        ejectionJob = null
        _eventBanner.value = null
        _killCutscene.value = null
        _ejectionSequence.value = null
        _activeTaskStation.value = null
        _monitorOverlay.value = MonitorOverlayType.NONE
        _visualTaskEffects.value = emptyMap()
        joyInputX = 0f
        joyInputY = 0f
        _roomBundle.value = RoomSnapshotBundle()
    }

    fun handleUseAction() {
        val bundle = _roomBundle.value
        if (bundle.room.roomPhase != RoomPhase.PLAYING) return
        val me = bundle.players.firstOrNull { it.id == currentUserId } ?: return

        val nearEmergency = me.alive &&
            ShipMap.distance(me.posX, me.posY, ShipMap.EMERGENCY_BTN.x, ShipMap.EMERGENCY_BTN.y) < ShipMap.EMERGENCY_RANGE
        if (nearEmergency) {
            if (me.meetingUsed) {
                showToast("You already called an Emergency Meeting")
            } else {
                triggerMeeting(me, "Emergency Meeting", isBody = false)
            }
            return
        }

        // Security Cams & Admin Radar consoles
        val nearSecurity = ShipMap.distance(me.posX, me.posY, ShipMap.SECURITY_CAMS_CONSOLE.x, ShipMap.SECURITY_CAMS_CONSOLE.y) < ShipMap.MONITOR_RANGE
        if (nearSecurity) {
            SoundEffects.playClick()
            _monitorOverlay.value = MonitorOverlayType.SECURITY_CAMS
            return
        }

        val (station, dist) = ShipMap.nearestStation(me.posX, me.posY)
        val nearAdminMap = ShipMap.distance(me.posX, me.posY, ShipMap.ADMIN_MAP_CONSOLE.x, ShipMap.ADMIN_MAP_CONSOLE.y) < ShipMap.MONITOR_RANGE

        if (dist > ShipMap.TASK_RANGE && nearAdminMap) {
            SoundEffects.playClick()
            _monitorOverlay.value = MonitorOverlayType.ADMIN_TABLE
            return
        }

        if (dist > ShipMap.TASK_RANGE) {
            if (nearAdminMap) {
                SoundEffects.playClick()
                _monitorOverlay.value = MonitorOverlayType.ADMIN_TABLE
            } else {
                showToast("Move closer to a task station, Cams, Admin, or Emergency button")
            }
            return
        }

        if (bundle.room.sabotage.isNotEmpty() && me.alive) {
            val canFixHere = when (bundle.room.sabotage.lowercase()) {
                "lights" -> station.roomName == "Electrical"
                "o2" -> station.roomName == "O2"
                "reactor" -> station.roomName == "Upper Engine" || station.roomName == "Lower Engine" || station.roomName == "Security"
                else -> true
            }
            if (canFixHere) {
                _roomBundle.update { cur ->
                    cur.copy(
                        room = cur.room.copy(sabotage = ""),
                        logs = (cur.logs + nextLog("${me.name} fixed ${cur.room.sabotage.uppercase()} sabotage.")).takeLast(35),
                    )
                }
                SoundEffects.playTaskComplete()
                showToast("Sabotage Fixed ✓")
                return
            }
        }

        if (me.playerRole == PlayerRole.IMPOSTOR) {
            if (nearAdminMap) {
                SoundEffects.playClick()
                _monitorOverlay.value = MonitorOverlayType.ADMIN_TABLE
            } else {
                showToast("Impostors fake tasks — use Kill, Vent, or Sabotage!")
            }
            return
        }
        if (station.id in me.doneTasks) {
            if (nearAdminMap) {
                SoundEffects.playClick()
                _monitorOverlay.value = MonitorOverlayType.ADMIN_TABLE
            } else {
                showToast("Task already completed")
            }
            return
        }

        SoundEffects.playClick()
        // Trigger visual task indicator on map while player is inside MedBay Scan or Weapons Asteroids
        if (station.type == TaskMiniGameType.SCAN) {
            _visualTaskEffects.update { it + (currentUserId to "SCAN") }
        } else if (station.type == TaskMiniGameType.ASTEROIDS) {
            _visualTaskEffects.update { it + (currentUserId to "ASTEROIDS") }
        }
        _activeTaskStation.value = station
    }

    fun openAdminOrCamsIfNear(): Boolean {
        val me = _roomBundle.value.players.firstOrNull { it.id == currentUserId } ?: return false
        val nearSecurity = ShipMap.distance(me.posX, me.posY, ShipMap.SECURITY_CAMS_CONSOLE.x, ShipMap.SECURITY_CAMS_CONSOLE.y) < ShipMap.MONITOR_RANGE
        if (nearSecurity) {
            _monitorOverlay.value = MonitorOverlayType.SECURITY_CAMS
            return true
        }
        val nearAdmin = ShipMap.distance(me.posX, me.posY, ShipMap.ADMIN_MAP_CONSOLE.x, ShipMap.ADMIN_MAP_CONSOLE.y) < ShipMap.MONITOR_RANGE
        if (nearAdmin) {
            _monitorOverlay.value = MonitorOverlayType.ADMIN_TABLE
            return true
        }
        return false
    }

    fun closeTask(completed: Boolean) {
        val station = _activeTaskStation.value
        _activeTaskStation.value = null
        _visualTaskEffects.update { it - currentUserId }
        if (!completed || station == null) return

        SoundEffects.playTaskComplete()
        completeTaskForPlayer(currentUserId, station.id)
        _roomBundle.update { cur ->
            val clearSab = (cur.room.sabotage == "lights" && station.roomName == "Electrical") ||
                (cur.room.sabotage == "o2" && station.roomName == "O2")
            if (clearSab) cur.copy(room = cur.room.copy(sabotage = "")) else cur
        }
        showToast("Task Completed ✓")
    }

    private fun completeTaskForPlayer(playerId: String, taskId: String) {
        _roomBundle.update { cur ->
            val player = cur.players.firstOrNull { it.id == playerId } ?: return@update cur
            if (playerId == currentUserId && taskId in player.doneTasks) return@update cur

            val nextDone = (cur.room.tasksDone + 1L).coerceAtMost(cur.room.totalTasks)
            val allDone = cur.room.totalTasks > 0L && nextDone >= cur.room.totalTasks
            val stationTitle = ShipMap.stations.firstOrNull { it.id == taskId }?.title ?: taskId

            val updatedPlayers = cur.players.map { p ->
                if (p.id == playerId && taskId !in p.doneTasks) {
                    p.copy(doneTasks = p.doneTasks + taskId)
                } else {
                    p
                }
            }
            val updatedRoom = cur.room.copy(
                tasksDone = nextDone,
                roomPhase = if (allDone) RoomPhase.ENDED else cur.room.roomPhase,
                matchWinner = if (allDone) MatchWinner.TASKS else cur.room.matchWinner,
            )
            cur.copy(
                room = updatedRoom,
                players = updatedPlayers,
                logs = (cur.logs + nextLog("${player.name} completed $stationTitle.")).takeLast(35),
            )
        }
        checkWinBannerAndStats()
    }

    fun reportNearestBody() {
        val bundle = _roomBundle.value
        if (bundle.room.roomPhase != RoomPhase.PLAYING) return
        val me = bundle.players.firstOrNull { it.id == currentUserId } ?: return
        if (!me.alive) return
        val body = bundle.bodies.firstOrNull {
            ShipMap.distance(me.posX, me.posY, it.x.toFloat(), it.y.toFloat()) < ShipMap.REPORT_RANGE
        }
        if (body == null) {
            showToast("No dead body nearby")
            return
        }
        triggerMeeting(me, "Dead body reported: ${body.victimName}", isBody = true)
    }

    fun killNearestCrewmate() {
        val bundle = _roomBundle.value
        if (bundle.room.roomPhase != RoomPhase.PLAYING) return
        val me = bundle.players.firstOrNull { it.id == currentUserId } ?: return
        if (!me.alive || me.playerRole != PlayerRole.IMPOSTOR) return
        if (_killCooldownSec.value > 0f) {
            showToast("Kill cooldown: ${kotlin.math.ceil(_killCooldownSec.value).toInt()}s")
            return
        }
        val target = bundle.players
            .filter { it.id != currentUserId && it.alive && it.playerRole != PlayerRole.IMPOSTOR && !it.venting }
            .minByOrNull { ShipMap.distance(me.posX, me.posY, it.posX, it.posY) }
            ?.takeIf { ShipMap.distance(me.posX, me.posY, it.posX, it.posY) <= ShipMap.KILL_RANGE }

        if (target == null) {
            showToast("Move closer to a Crewmate to strike")
            return
        }

        triggerKillCutscene(me, target)
        SoundEffects.playKill()
        _killCooldownSec.value = 16f
        _roomBundle.update { cur ->
            val updatedPlayers = cur.players.map { p ->
                when (p.id) {
                    currentUserId -> p.copy(x = target.x, y = target.y)
                    target.id -> p.copy(alive = false)
                    else -> p
                }
            }
            val body = ReportedBody(
                id = "body_${target.id}_${System.currentTimeMillis()}",
                victimId = target.id,
                victimName = target.name,
                colorHex = target.colorHex,
                x = target.x,
                y = target.y,
            )
            val aliveCrew = updatedPlayers.count { it.alive && it.playerRole == PlayerRole.CREW }
            val aliveImp = updatedPlayers.count { it.alive && it.playerRole == PlayerRole.IMPOSTOR }
            val impWins = aliveImp >= aliveCrew
            cur.copy(
                room = cur.room.copy(
                    roomPhase = if (impWins) RoomPhase.ENDED else cur.room.roomPhase,
                    matchWinner = if (impWins) MatchWinner.IMPOSTOR else cur.room.matchWinner,
                ),
                players = updatedPlayers,
                bodies = cur.bodies + body,
                logs = (cur.logs + nextLog("Crewmate eliminated in ${ShipMap.getRoomAt(target.posX, target.posY)}.")).takeLast(35),
            )
        }
        checkWinBannerAndStats()
    }

    private fun triggerKillCutscene(killer: RoomPlayer, victim: RoomPlayer) {
        cutsceneJob?.cancel()
        _killCutscene.value = KillCutsceneState(
            killerColorHex = killer.colorHex,
            killerHat = killer.hat,
            victimColorHex = victim.colorHex,
            victimName = victim.name,
        )
        cutsceneJob = viewModelScope.launch {
            delay(1300L)
            _killCutscene.value = null
        }
    }

    fun toggleOrHopVent() {
        val bundle = _roomBundle.value
        if (bundle.room.roomPhase != RoomPhase.PLAYING) return
        val me = bundle.players.firstOrNull { it.id == currentUserId } ?: return
        if (!me.alive || me.playerRole != PlayerRole.IMPOSTOR) return

        if (!me.venting) {
            val (nearVent, dist) = ShipMap.nearestVent(me.posX, me.posY)
            if (dist > ShipMap.VENT_RANGE) {
                showToast("Move closer to a vent hatch")
                return
            }
            SoundEffects.playVent()
            flashVent(nearVent.x, nearVent.y)
            _roomBundle.update { cur ->
                cur.copy(
                    players = cur.players.map { p ->
                        if (p.id == currentUserId) {
                            p.copy(
                                venting = true,
                                currentVentId = nearVent.id,
                                x = nearVent.x.toDouble(),
                                y = nearVent.y.toDouble(),
                            )
                        } else p
                    }
                )
            }
            showToast("In Vent — tap HOP to travel to ${ShipMap.nextVentInGroup(nearVent.id).roomName}")
        } else {
            val nextVent = ShipMap.nextVentInGroup(me.currentVentId ?: 0)
            SoundEffects.playVent()
            flashVent(nextVent.x, nextVent.y)
            _roomBundle.update { cur ->
                cur.copy(
                    players = cur.players.map { p ->
                        if (p.id == currentUserId) {
                            p.copy(
                                venting = false,
                                currentVentId = nextVent.id,
                                x = nextVent.x.toDouble(),
                                y = nextVent.y.toDouble(),
                                petX = nextVent.x - p.dir * 28f,
                                petY = nextVent.y + 12f,
                            )
                        } else p
                    }
                )
            }
            showToast("Vented to ${nextVent.roomName}")
        }
    }

    private fun flashVent(x: Float, y: Float) {
        viewModelScope.launch {
            _ventFlashPos.value = x to y
            delay(450L)
            _ventFlashPos.value = null
        }
    }

    fun triggerSabotage(kind: String) {
        val bundle = _roomBundle.value
        if (bundle.room.roomPhase != RoomPhase.PLAYING) return
        val me = bundle.players.firstOrNull { it.id == currentUserId } ?: return
        if (!me.alive || me.playerRole != PlayerRole.IMPOSTOR) return
        SoundEffects.playMeeting()
        val label = ShipMap.sabotageTargets.firstOrNull { it.kind == kind }?.label ?: kind.uppercase()
        _roomBundle.update { cur ->
            cur.copy(
                room = cur.room.copy(sabotage = kind),
                logs = (cur.logs + nextLog("ALERT: $label sabotaged!")).takeLast(35),
            )
        }
        showToast("Sabotage triggered: $label!")
    }

    private fun triggerMeeting(caller: RoomPlayer, reason: String, isBody: Boolean) {
        if (_roomBundle.value.room.roomPhase != RoomPhase.PLAYING) return
        _activeTaskStation.value = null
        _monitorOverlay.value = MonitorOverlayType.NONE
        _visualTaskEffects.value = emptyMap()
        joyInputX = 0f
        joyInputY = 0f
        SoundEffects.playMeeting()

        _roomBundle.update { cur ->
            val updatedPlayers = cur.players.map { p ->
                p.copy(
                    venting = false,
                    voteTarget = "",
                    meetingUsed = if (!isBody && p.id == caller.id) true else p.meetingUsed,
                )
            }
            cur.copy(
                room = cur.room.copy(
                    roomPhase = RoomPhase.MEETING,
                    meetingCallerUid = caller.id,
                    meetingReason = "${caller.name}: $reason",
                    voteSecondsLeft = 59,
                ),
                players = updatedPlayers,
                bodies = emptyList(),
                logs = (cur.logs + nextLog("${caller.name} called a meeting ($reason).")).takeLast(35),
            )
        }

        showBanner(
            title = if (isBody) "DEAD BODY REPORTED" else "EMERGENCY MEETING",
            subtitle = "${caller.name} called a meeting!",
            style = BannerStyle.MEETING_ALERT,
            isBodyReport = isBody,
            durationMs = 2000L,
        )

        startMeetingTimerAndBotChatter()
    }

    private fun startMeetingTimerAndBotChatter() {
        voteTimerJob?.cancel()
        voteTimerJob = viewModelScope.launch {
            val suspect = _roomBundle.value.players.filter { it.alive }.randomOrNull()?.name ?: "someone"
            val chatterLines = listOf(
                "Where was everyone?",
                "I was doing tasks near Electrical.",
                "Saw $suspect acting suspicious near Admin!",
                "Check MedBay scan or Weapons if anyone needs clearing.",
                "Let's skip if we aren't sure.",
            )
            var left = 59
            while (left > 0 && isActive) {
                delay(1000L)
                if (_roomBundle.value.room.roomPhase != RoomPhase.MEETING) return@launch
                left--
                _roomBundle.update { cur ->
                    cur.copy(room = cur.room.copy(voteSecondsLeft = left))
                }
                if (left == 55 || left == 48 || left == 41 || left == 30) {
                    val aliveBots = _roomBundle.value.players.filter { it.bot && it.alive }
                    aliveBots.randomOrNull()?.let { speaker ->
                        sendMeetingChat(speaker.name, chatterLines.random())
                    }
                }
            }
            if (_roomBundle.value.room.roomPhase == RoomPhase.MEETING) {
                resolveVotes()
            }
        }
    }

    fun sendMeetingChat(senderName: String, message: String) {
        val clean = message.trim().take(100)
        if (clean.isEmpty()) return
        _roomBundle.update { cur ->
            cur.copy(logs = (cur.logs + nextLog("$senderName: $clean")).takeLast(40))
        }
    }

    fun submitVote(targetId: String) {
        val bundle = _roomBundle.value
        if (bundle.room.roomPhase != RoomPhase.MEETING) return
        val me = bundle.players.firstOrNull { it.id == currentUserId } ?: return
        if (!me.alive || me.voteTarget.isNotEmpty()) return

        SoundEffects.playClick()
        _roomBundle.update { cur ->
            cur.copy(
                players = cur.players.map { p ->
                    if (p.id == currentUserId) p.copy(voteTarget = targetId) else p
                }
            )
        }

        viewModelScope.launch {
            delay(850L)
            if (_roomBundle.value.room.roomPhase != RoomPhase.MEETING) return@launch
            _roomBundle.update { cur ->
                val alive = cur.players.filter { it.alive }
                val updated = cur.players.map { p ->
                    if (!p.bot || !p.alive || p.voteTarget.isNotEmpty()) p
                    else {
                        val choice = if (Random.nextFloat() < 0.35f) {
                            "skip"
                        } else {
                            alive.randomOrNull()?.id ?: "skip"
                        }
                        p.copy(voteTarget = choice)
                    }
                }
                cur.copy(players = updated)
            }
            delay(450L)
            if (_roomBundle.value.room.roomPhase == RoomPhase.MEETING) {
                resolveVotes()
            }
        }
    }

    fun finishMeeting() {
        resolveVotes()
    }

    private fun resolveVotes() {
        voteTimerJob?.cancel()
        voteTimerJob = null
        var ejectionMessage = "No one was ejected. (Skipped)"
        var ejectedColor: String? = null
        var ejectedHat = HatType.NONE

        _roomBundle.update { cur ->
            if (cur.room.roomPhase != RoomPhase.MEETING) return@update cur
            val alivePlayers = cur.players.filter { it.alive }
            val counts = mutableMapOf<String, Int>()
            alivePlayers.forEach { p ->
                val v = p.voteTarget
                if (v.isNotEmpty()) {
                    counts[v] = (counts[v] ?: 0) + 1
                }
            }
            val sorted = counts.entries.sortedByDescending { it.value }
            var ejectedId: String? = null
            if (sorted.isNotEmpty() && sorted[0].key != "skip") {
                val isTie = sorted.size > 1 && sorted[0].value == sorted[1].value
                if (!isTie) {
                    val candidate = alivePlayers.firstOrNull { it.id == sorted[0].key }
                    if (candidate != null) {
                        ejectedId = candidate.id
                        ejectedColor = candidate.colorHex
                        ejectedHat = candidate.hat
                        ejectionMessage = if (candidate.playerRole == PlayerRole.IMPOSTOR) {
                            "${candidate.name} was An Impostor."
                        } else {
                            "${candidate.name} was not An Impostor."
                        }
                    }
                } else {
                    ejectionMessage = "No one was ejected. (Tie)"
                }
            }

            val resetPlayers = cur.players.map { p ->
                val a = Random.nextFloat() * (2f * PI.toFloat())
                val rx = 1140.0 + cos(a) * 85.0
                val ry = 295.0 + sin(a) * 65.0
                p.copy(
                    alive = if (p.id == ejectedId) false else p.alive,
                    venting = false,
                    voteTarget = "",
                    x = rx,
                    y = ry,
                    petX = (rx - p.dir * 28.0).toFloat(),
                    petY = (ry + 12.0).toFloat(),
                )
            }

            val postImps = resetPlayers.count { it.alive && it.playerRole == PlayerRole.IMPOSTOR }
            val postCrew = resetPlayers.count { it.alive && it.playerRole == PlayerRole.CREW }
            val (nextPhase, nextWinner) = when {
                postImps == 0 -> RoomPhase.ENDED to MatchWinner.CREW
                postImps >= postCrew -> RoomPhase.ENDED to MatchWinner.IMPOSTOR
                else -> RoomPhase.PLAYING to MatchWinner.NONE
            }

            cur.copy(
                room = cur.room.copy(
                    roomPhase = nextPhase,
                    matchWinner = nextWinner,
                    meetingCallerUid = "",
                    meetingReason = "",
                ),
                players = resetPlayers,
                logs = (cur.logs + nextLog(ejectionMessage)).takeLast(35),
            )
        }

        _killCooldownSec.value = 12f
        SoundEffects.playEject()
        ejectionJob?.cancel()
        _ejectionSequence.value = EjectionSequenceState(
            message = ejectionMessage,
            ejectedColorHex = ejectedColor,
            ejectedHat = ejectedHat,
        )
        ejectionJob = viewModelScope.launch {
            delay(2800L)
            _ejectionSequence.value = null
            checkWinBannerAndStats()
        }
    }

    private fun startSimulationLoop() {
        simJob?.cancel()
        simJob = viewModelScope.launch {
            var lastNs = System.nanoTime()
            while (isActive) {
                delay(33L)
                val now = System.nanoTime()
                val dt = min(0.05f, (now - lastNs) / 1_000_000_000f)
                lastNs = now

                val bundle = _roomBundle.value
                if (bundle.room.roomPhase != RoomPhase.PLAYING) continue
                if (_ejectionSequence.value != null) continue

                if (_killCooldownSec.value > 0f) {
                    _killCooldownSec.value = (_killCooldownSec.value - dt).coerceAtLeast(0f)
                }

                var pendingBotTask: Pair<String, String>? = null
                var pendingBotKillVictim: RoomPlayer? = null
                var pendingBotKiller: RoomPlayer? = null
                var pendingBotReport: Pair<RoomPlayer, ReportedBody>? = null
                val activeVisuals = mutableMapOf<String, String>()
                _visualTaskEffects.value[currentUserId]?.let { activeVisuals[currentUserId] = it }

                val updatedPlayers = bundle.players.map { p ->
                    if (!p.bot) {
                        if (p.venting) return@map p
                        var mx = joyInputX
                        var my = joyInputY
                        val len = hypot(mx.toDouble(), my.toDouble()).toFloat()
                        if (len > 0.05f) {
                            if (len > 1f) {
                                mx /= len
                                my /= len
                            }
                            val speed = 225f * dt
                            val candX = (p.posX + mx * speed).coerceIn(40f, ShipMap.WORLD_WIDTH - 40f)
                            val candY = (p.posY + my * speed).coerceIn(40f, ShipMap.WORLD_HEIGHT - 40f)
                            val nx = if (!p.alive || ShipMap.canStand(candX, p.posY)) candX else p.posX
                            val ny = if (!p.alive || ShipMap.canStand(nx, candY)) candY else p.posY
                            val nextDir = if (abs(mx) > 0.1f) {
                                if (mx >= 0f) 1 else -1
                            } else p.dir
                            val nextPhase = p.walkPhase + dt * 14f
                            stepAudioAcc += dt
                            if (stepAudioAcc > 0.28f) {
                                stepAudioAcc = 0f
                                if (p.alive) SoundEffects.playStep()
                            }
                            val targetPetX = nx - nextDir * 28f
                            val targetPetY = ny + 12f
                            val follow = min(1f, dt * 7f)
                            p.copy(
                                x = nx.toDouble(),
                                y = ny.toDouble(),
                                dir = nextDir,
                                walkPhase = nextPhase,
                                petX = p.petX + (targetPetX - p.petX) * follow,
                                petY = p.petY + (targetPetY - p.petY) * follow,
                            )
                        } else {
                            val targetPetX = p.posX - p.dir * 28f
                            val targetPetY = p.posY + 12f
                            val follow = min(1f, dt * 7f)
                            p.copy(
                                walkPhase = 0f,
                                petX = p.petX + (targetPetX - p.petX) * follow,
                                petY = p.petY + (targetPetY - p.petY) * follow,
                            )
                        }
                    } else {
                        if (!p.alive) return@map p
                        val ai = botAiStates.getOrPut(p.id) { BotAiState() }

                        if (pendingBotReport == null && p.playerRole == PlayerRole.CREW && Random.nextFloat() < 0.03f) {
                            val body = bundle.bodies.firstOrNull {
                                ShipMap.distance(p.posX, p.posY, it.x.toFloat(), it.y.toFloat()) < 85f
                            }
                            if (body != null) {
                                pendingBotReport = p to body
                            }
                        }

                        var nx = p.posX
                        var ny = p.posY
                        var nextDir = p.dir
                        var nextWalk = p.walkPhase

                        val tx = ai.targetX
                        val ty = ai.targetY
                        if (tx == null || ty == null || hypot((tx - nx).toDouble(), (ty - ny).toDouble()) < 28.0) {
                            if (ai.waitSec > 0f) {
                                ai.waitSec -= dt
                                nextWalk = 0f
                                // Show visual MedBay scan or Weapons lasers when a crewmate bot pauses at those stations!
                                if (p.playerRole == PlayerRole.CREW) {
                                    val roomHere = ShipMap.getRoomAt(nx, ny)
                                    if (roomHere == "MedBay") activeVisuals[p.id] = "SCAN"
                                    else if (roomHere == "Weapons") activeVisuals[p.id] = "ASTEROIDS"
                                }
                            } else {
                                val st = ShipMap.stations.random()
                                ai.targetX = st.x + (Random.nextFloat() - 0.5f) * 30f
                                ai.targetY = st.y + (Random.nextFloat() - 0.5f) * 30f
                                ai.waitSec = 1.6f + Random.nextFloat() * 2.5f
                                if (p.playerRole == PlayerRole.CREW && pendingBotTask == null && Random.nextFloat() < 0.30f) {
                                    if (bundle.room.tasksDone < bundle.room.totalTasks - 1L) {
                                        pendingBotTask = p.id to st.id
                                    }
                                }
                            }
                        } else {
                            val dx = tx - nx
                            val dy = ty - ny
                            val d = hypot(dx.toDouble(), dy.toDouble()).toFloat()
                            val sp = 140f * dt
                            val candX = nx + (dx / d) * sp
                            val candY = ny + (dy / d) * sp
                            var moved = false
                            if (ShipMap.canStand(candX, ny)) {
                                nx = candX
                                moved = true
                            }
                            if (ShipMap.canStand(nx, candY)) {
                                ny = candY
                                moved = true
                            }
                            if (!moved) {
                                ai.targetX = null
                                ai.targetY = null
                            }
                            nextDir = if (dx >= 0f) 1 else -1
                            nextWalk += dt * 11f
                        }

                        if (p.playerRole == PlayerRole.IMPOSTOR && _killCooldownSec.value <= 0f && pendingBotKillVictim == null) {
                            val victim = bundle.players.firstOrNull { q ->
                                q.id != p.id && q.alive && q.playerRole == PlayerRole.CREW &&
                                    ShipMap.distance(nx, ny, q.posX, q.posY) < 55f
                            }
                            if (victim != null && Random.nextFloat() < 0.04f) {
                                pendingBotKillVictim = victim
                                pendingBotKiller = p
                            }
                        }

                        val targetPetX = nx - nextDir * 26f
                        val targetPetY = ny + 12f
                        val follow = min(1f, dt * 6f)
                        p.copy(
                            x = nx.toDouble(),
                            y = ny.toDouble(),
                            dir = nextDir,
                            walkPhase = nextWalk,
                            petX = p.petX + (targetPetX - p.petX) * follow,
                            petY = p.petY + (targetPetY - p.petY) * follow,
                        )
                    }
                }

                _visualTaskEffects.value = activeVisuals
                _roomBundle.update { cur ->
                    if (cur.room.roomPhase != RoomPhase.PLAYING) cur
                    else cur.copy(players = updatedPlayers)
                }

                pendingBotTask?.let { (bId, stId) ->
                    completeTaskForPlayer(bId, stId)
                }
                pendingBotKillVictim?.let { victim ->
                    _killCooldownSec.value = 18f
                    if (victim.id == currentUserId && pendingBotKiller != null) {
                        triggerKillCutscene(pendingBotKiller!!, victim)
                        SoundEffects.playKill()
                    }
                    _roomBundle.update { cur ->
                        val postPlayers = cur.players.map { pl ->
                            if (pl.id == victim.id) pl.copy(alive = false)
                            else if (pl.id == pendingBotKiller?.id) pl.copy(x = victim.x, y = victim.y)
                            else pl
                        }
                        val body = ReportedBody(
                            id = "body_${victim.id}_${System.currentTimeMillis()}",
                            victimId = victim.id,
                            victimName = victim.name,
                            colorHex = victim.colorHex,
                            x = victim.x,
                            y = victim.y,
                        )
                        val aliveCrew = postPlayers.count { it.alive && it.playerRole == PlayerRole.CREW }
                        val aliveImp = postPlayers.count { it.alive && it.playerRole == PlayerRole.IMPOSTOR }
                        val impWins = aliveImp >= aliveCrew
                        cur.copy(
                            room = cur.room.copy(
                                roomPhase = if (impWins) RoomPhase.ENDED else cur.room.roomPhase,
                                matchWinner = if (impWins) MatchWinner.IMPOSTOR else cur.room.matchWinner,
                            ),
                            players = postPlayers,
                            bodies = cur.bodies + body,
                            logs = (cur.logs + nextLog("A crewmate vanished on deck.")).takeLast(35),
                        )
                    }
                    checkWinBannerAndStats()
                }
                pendingBotReport?.let { (reporter, body) ->
                    triggerMeeting(reporter, "Dead body reported: ${body.victimName}", isBody = true)
                }
            }
        }
    }

    private fun checkWinBannerAndStats() {
        val bundle = _roomBundle.value
        if (_ejectionSequence.value != null) return
        if (bundle.room.roomPhase == RoomPhase.ENDED && !recordedEndForMatch) {
            recordedEndForMatch = true
            val me = bundle.players.firstOrNull { it.id == currentUserId } ?: return
            val won = when (bundle.room.matchWinner) {
                MatchWinner.CREW, MatchWinner.TASKS -> me.playerRole == PlayerRole.CREW
                MatchWinner.IMPOSTOR -> me.playerRole == PlayerRole.IMPOSTOR
                MatchWinner.NONE -> false
            }
            when (bundle.room.matchWinner) {
                MatchWinner.TASKS -> showBanner("VICTORY", "All tasks completed!", BannerStyle.VICTORY, durationMs = 2600L)
                MatchWinner.CREW -> showBanner("VICTORY", "All Impostors ejected!", BannerStyle.VICTORY, durationMs = 2600L)
                MatchWinner.IMPOSTOR -> showBanner("DEFEAT", "Crewmates outnumbered!", BannerStyle.DEFEAT, durationMs = 2600L)
                MatchWinner.NONE -> Unit
            }
            viewModelScope.launch {
                profileStore.recordMatchResult(won)
            }
        }
    }

    private fun showBanner(
        title: String,
        subtitle: String,
        style: BannerStyle,
        isImpostorRole: Boolean = false,
        isBodyReport: Boolean = false,
        durationMs: Long = 2200L,
    ) {
        bannerJob?.cancel()
        _eventBanner.value = EventBannerState(
            title = title,
            subtitle = subtitle,
            style = style,
            isImpostorRole = isImpostorRole,
            isBodyReport = isBodyReport,
        )
        bannerJob = viewModelScope.launch {
            delay(durationMs)
            _eventBanner.value = null
        }
    }

    private fun nextLog(message: String): MissionLog {
        logCounter++
        return MissionLog(id = "log_$logCounter", message = message)
    }

    override fun onCleared() {
        super.onCleared()
        simJob?.cancel()
        voteTimerJob?.cancel()
        bannerJob?.cancel()
        cutsceneJob?.cancel()
        ejectionJob?.cancel()
    }
}
