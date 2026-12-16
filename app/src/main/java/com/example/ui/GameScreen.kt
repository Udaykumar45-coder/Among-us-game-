package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.BannerStyle
import com.example.data.EjectionSequenceState
import com.example.data.EventBannerState
import com.example.data.GameRoom
import com.example.data.KillCutsceneState
import com.example.data.MissionLog
import com.example.data.MonitorOverlayType
import com.example.data.PlayerRole
import com.example.data.ReportedBody
import com.example.data.RoomPhase
import com.example.data.RoomPlayer
import com.example.data.ShipMap
import com.example.data.TaskStation
import com.example.ui.theme.AlertGold
import com.example.ui.theme.AlertGoldDark
import com.example.ui.theme.CrewEmerald
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ImpostorCrimson
import com.example.ui.theme.ImpostorCrimsonDark
import com.example.ui.theme.ImpostorCrimsonSoft
import com.example.ui.theme.SpaceBorderBright
import com.example.ui.theme.SpaceDeep
import com.example.ui.theme.SpacePanel
import com.example.ui.theme.SpacePanelElevated
import com.example.ui.theme.SpaceVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.parseHexColor
import kotlinx.coroutines.delay
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.roundToInt

private enum class SkeldBadgeKind {
    USE, REPORT, VENT, KILL, SABOTAGE
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameScreen(
    room: GameRoom,
    players: List<RoomPlayer>,
    bodies: List<ReportedBody>,
    logs: List<MissionLog>,
    currentUserId: String,
    activeTaskStation: TaskStation?,
    monitorOverlay: MonitorOverlayType,
    killCooldownSec: Float,
    eventBanner: EventBannerState?,
    killCutscene: KillCutsceneState?,
    ejectionSequence: EjectionSequenceState?,
    visualTaskEffects: Map<String, String>,
    ventFlashPos: Pair<Float, Float>?,
    isMuted: Boolean,
    onJoystickMove: (Float, Float) -> Unit,
    onUseAction: () -> Unit,
    onCloseTask: (Boolean) -> Unit,
    onCloseMonitor: () -> Unit,
    onReportBody: () -> Unit,
    onKill: () -> Unit,
    onToggleVent: () -> Unit,
    onTriggerSabotage: (String) -> Unit,
    onVote: (String) -> Unit,
    onSendChat: (String, String) -> Unit,
    onFinishMeeting: () -> Unit,
    onToggleMute: () -> Unit,
    onLeaveRoom: () -> Unit,
) {
    val me = players.firstOrNull { it.id == currentUserId }
    val isImpostor = me?.playerRole == PlayerRole.IMPOSTOR
    val posX = me?.posX ?: 1140f
    val posY = me?.posY ?: 295f
    val roomName = ShipMap.getRoomAt(posX, posY)

    val nearBody = me?.alive == true && bodies.any {
        ShipMap.distance(posX, posY, it.x.toFloat(), it.y.toFloat()) < ShipMap.REPORT_RANGE
    }
    val nearTarget = me?.alive == true && isImpostor && players.any {
        it.id != currentUserId && it.alive && it.playerRole != PlayerRole.IMPOSTOR && !it.venting &&
            ShipMap.distance(posX, posY, it.posX, it.posY) <= ShipMap.KILL_RANGE
    }
    val nearEmerg = me?.alive == true && !me.meetingUsed &&
        ShipMap.distance(posX, posY, ShipMap.EMERGENCY_BTN.x, ShipMap.EMERGENCY_BTN.y) < ShipMap.EMERGENCY_RANGE
    val nearSecurity = ShipMap.distance(posX, posY, ShipMap.SECURITY_CAMS_CONSOLE.x, ShipMap.SECURITY_CAMS_CONSOLE.y) < ShipMap.MONITOR_RANGE
    val nearAdmin = ShipMap.distance(posX, posY, ShipMap.ADMIN_MAP_CONSOLE.x, ShipMap.ADMIN_MAP_CONSOLE.y) < ShipMap.MONITOR_RANGE
    val (_, nearStationDist) = ShipMap.nearestStation(posX, posY)
    val nearTask = nearStationDist < ShipMap.TASK_RANGE
    val canUse = me != null && room.roomPhase == RoomPhase.PLAYING &&
        (nearEmerg || nearSecurity || nearAdmin || (nearTask && (me.playerRole == PlayerRole.CREW || room.sabotage.isNotEmpty())))
    val nearVent = ShipMap.nearestVent(posX, posY).second < ShipMap.VENT_RANGE

    var showMapDialog by remember { mutableStateOf(false) }
    var mapSabotageMode by remember { mutableStateOf(false) }
    var showSettingsMenu by remember { mutableStateOf(false) }
    var tasksExpanded by remember { mutableStateOf(false) }

    if (showMapDialog) {
        BackHandler { showMapDialog = false }
    } else if (showSettingsMenu) {
        BackHandler { showSettingsMenu = false }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceVoid),
    ) {
        val compactWidth = maxWidth < 520.dp

        ShipCanvas(
            players = players,
            bodies = bodies,
            currentUserId = currentUserId,
            phase = room.roomPhase,
            sabotage = room.sabotage,
            visualTaskEffects = visualTaskEffects,
            ventFlashPos = ventFlashPos,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            // Top HUD Row (Left: TOTAL TASKS COMPLETED bar + TASKS tab; Right: Map & Gear)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.widthIn(max = if (compactWidth) 250.dp else 360.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val pct = if (room.totalTasks > 0L) {
                        ((room.tasksDone.toFloat() / room.totalTasks.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
                    } else 0

                    // Screenshot-matched TOTAL TASKS COMPLETED Bar + TASKS Tab
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xD81B252E), RoundedCornerShape(4.dp))
                                .border(1.5.dp, Color(0xFFD0D9E2), RoundedCornerShape(4.dp))
                                .padding(2.dp),
                        ) {
                            LinearProgressIndicator(
                                progress = { pct / 100f },
                                color = CrewEmerald,
                                trackColor = Color(0xFF284D2C),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(18.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp)
                                    .align(Alignment.Center),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "TOTAL TASKS COMPLETED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "$pct%",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                )
                            }
                        }

                        val taskBtnLabel = if (isImpostor) {
                            "TASKS"
                        } else {
                            val totalMine = me?.tasks?.size ?: 0
                            val doneMine = me?.doneTasks?.size ?: 0
                            "TASKS $doneMine/$totalMine"
                        }
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(24.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xCC181C20))
                                .border(1.dp, Color(0xFF6B7785), RoundedCornerShape(4.dp))
                                .clickable { tasksExpanded = !tasksExpanded }
                                .padding(horizontal = 8.dp)
                                .testTag("toggle_tasks_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = taskBtnLabel,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        HudPill(
                            text = if (isImpostor) {
                                if (me?.alive == false) "Impostor (Ghost)" else "Impostor"
                            } else {
                                if (me?.alive == false) "Crewmate (Ghost)" else "Crewmate"
                            },
                            borderColor = if (isImpostor) ImpostorCrimson else ElectricCyan,
                            bgColor = if (isImpostor) ImpostorCrimsonDark else SpacePanel,
                            textColor = if (isImpostor) ImpostorCrimsonSoft else ElectricCyan,
                        )
                        HudPill(
                            text = roomName,
                            borderColor = AlertGoldDark,
                            bgColor = SpacePanel,
                            textColor = AlertGold,
                        )
                    }

                    AnimatedVisibility(visible = tasksExpanded) {
                        Surface(
                            color = Color(0xBF111820),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.border(1.dp, Color(0xFF475766), RoundedCornerShape(8.dp)),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                if (isImpostor) {
                                    Text(
                                        text = "Sabotage & eliminate Crewmates!",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ImpostorCrimsonSoft,
                                    )
                                } else {
                                    val myTasks = me?.tasks ?: emptyList()
                                    val doneTasks = me?.doneTasks ?: emptyList()
                                    myTasks.forEach { tId ->
                                        val title = ShipMap.stations.firstOrNull { it.id == tId }?.title ?: tId
                                        val isDone = tId in doneTasks
                                        Text(
                                            text = (if (isDone) "✓ " else "• ") + title,
                                            fontSize = 11.sp,
                                            color = if (isDone) Color(0xFF6DE07D) else Color(0xFFE2EEFA),
                                            textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Top-Right Action Icons (Map + Mute + Dark Circular Gear Settings Icon)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = Color(0xD91A2430),
                        shape = CircleShape,
                        modifier = Modifier.border(2.dp, Color(0xFFE2E8F0), CircleShape),
                    ) {
                        IconButton(
                            onClick = {
                                mapSabotageMode = false
                                showMapDialog = true
                            },
                            modifier = Modifier.testTag("open_map_button"),
                        ) {
                            Icon(Icons.Default.Map, contentDescription = "Open Skeld Map", tint = Color.White)
                        }
                    }
                    Surface(
                        color = Color(0xD91A2430),
                        shape = CircleShape,
                        modifier = Modifier.border(2.dp, Color(0xFFE2E8F0), CircleShape),
                    ) {
                        IconButton(onClick = onToggleMute, modifier = Modifier.testTag("mute_button")) {
                            Icon(
                                imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = if (isMuted) "Unmute sound" else "Mute sound",
                                tint = Color.White,
                            )
                        }
                    }
                    Surface(
                        color = Color(0xD91E242B),
                        shape = CircleShape,
                        modifier = Modifier.border(2.5.dp, Color(0xFFF1F5F9), CircleShape),
                    ) {
                        IconButton(
                            onClick = { showSettingsMenu = true },
                            modifier = Modifier.testTag("settings_button"),
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = "Match settings", tint = Color.White)
                        }
                    }
                }
            }

            if (room.sabotage.isNotEmpty()) {
                val sabText = when (room.sabotage.lowercase()) {
                    "lights" -> "LIGHTS SABOTAGED · REPAIR IN ELECTRICAL"
                    "o2" -> "O2 DEPLETING · CLEAR FILTER IN O2"
                    else -> "REACTOR CRITICAL · STABILIZE ENGINE/REACTOR"
                }
                Surface(
                    color = ImpostorCrimsonDark.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 64.dp)
                        .border(1.dp, ImpostorCrimson, RoundedCornerShape(999.dp)),
                ) {
                    Text(
                        text = sabText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AlertGold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    )
                }
            }

            // Bottom-Left Gold Concentric Joystick
            VirtualJoystick(
                enabled = me != null && !me.venting && room.roomPhase == RoomPhase.PLAYING && ejectionSequence == null,
                onMove = onJoystickMove,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 4.dp),
            )

            // Bottom-Right Stylized Skeld Action Badges (REPORT, KILL w/ timer, SABOTAGE, VENT, USE)
            FlowRow(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .widthIn(max = if (compactWidth) 250.dp else 380.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val (useLabel, useIcon) = when {
                    nearEmerg -> "MEET" to Icons.Default.Campaign
                    nearSecurity -> "CAMS" to Icons.Default.Videocam
                    nearAdmin && !nearTask -> "ADMIN" to Icons.Default.Radar
                    else -> "USE" to Icons.Default.Build
                }
                SkeldActionBadge(
                    label = useLabel,
                    badgeKind = SkeldBadgeKind.USE,
                    icon = useIcon,
                    enabled = canUse,
                    ready = canUse,
                    onClick = onUseAction,
                    tag = "use_task_button",
                )
                SkeldActionBadge(
                    label = "REPORT",
                    badgeKind = SkeldBadgeKind.REPORT,
                    icon = Icons.Default.Campaign,
                    enabled = nearBody,
                    ready = nearBody,
                    onClick = onReportBody,
                    tag = "report_button",
                )
                if (isImpostor) {
                    SkeldActionBadge(
                        label = if (me?.venting == true) "HOP" else "VENT",
                        badgeKind = SkeldBadgeKind.VENT,
                        icon = Icons.Default.GridView,
                        enabled = me?.alive == true && (nearVent || me.venting),
                        ready = nearVent || (me?.venting == true),
                        onClick = onToggleVent,
                        tag = "vent_button",
                    )
                    SkeldActionBadge(
                        label = "KILL",
                        badgeKind = SkeldBadgeKind.KILL,
                        icon = Icons.Default.Dangerous,
                        enabled = nearTarget && killCooldownSec <= 0f,
                        ready = nearTarget && killCooldownSec <= 0f,
                        badgeText = if (killCooldownSec > 0f) "${ceil(killCooldownSec).toInt()}" else null,
                        onClick = onKill,
                        tag = "kill_button",
                    )
                    SkeldActionBadge(
                        label = "SABOTAGE",
                        badgeKind = SkeldBadgeKind.SABOTAGE,
                        icon = Icons.Default.Warning,
                        enabled = me?.alive == true,
                        ready = false,
                        onClick = {
                            mapSabotageMode = true
                            showMapDialog = true
                        },
                        tag = "sabotage_button",
                    )
                }
            }
        }

        // Animated Kill Cutscene Overlay
        AnimatedVisibility(
            visible = killCutscene != null,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(200)),
            modifier = Modifier.fillMaxSize(),
        ) {
            killCutscene?.let { KillCutsceneOverlay(it) }
        }

        // Animated Ejection Space Overlay
        AnimatedVisibility(
            visible = ejectionSequence != null,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(250)),
            modifier = Modifier.fillMaxSize(),
        ) {
            ejectionSequence?.let { EjectionSpaceOverlay(it) }
        }

        // Dramatic Role Reveal / Meeting Banner
        AnimatedVisibility(
            visible = eventBanner != null && ejectionSequence == null && killCutscene == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            eventBanner?.let { banner ->
                DramaticBannerOverlay(banner = banner, players = players)
            }
        }

        if (activeTaskStation != null && me != null) {
            TaskMiniGameDialog(
                station = activeTaskStation,
                playerName = me.name,
                playerColorHex = me.colorHex,
                onComplete = { onCloseTask(true) },
                onDismiss = { onCloseTask(false) },
            )
        }

        when (monitorOverlay) {
            MonitorOverlayType.SECURITY_CAMS -> SecurityCamerasDialog(
                players = players,
                onDismiss = onCloseMonitor,
            )
            MonitorOverlayType.ADMIN_TABLE -> AdminTableDialog(
                players = players,
                onDismiss = onCloseMonitor,
            )
            MonitorOverlayType.NONE -> Unit
        }

        if (showMapDialog) {
            SkeldMapDialog(
                players = players,
                currentUserId = currentUserId,
                sabotageMode = mapSabotageMode,
                onTriggerSabotage = onTriggerSabotage,
                onDismiss = { showMapDialog = false },
            )
        }

        if (showSettingsMenu) {
            Dialog(onDismissRequest = { showSettingsMenu = false }) {
                Surface(
                    color = SpacePanel,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .widthIn(max = 360.dp)
                        .fillMaxWidth()
                        .border(2.dp, SpaceBorderBright, RoundedCornerShape(18.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("SKELD MATCH MENU", fontSize = 15.sp, fontWeight = FontWeight.Black, color = ElectricCyan)
                            IconButton(onClick = { showSettingsMenu = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Close menu", tint = TextPrimary)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                showSettingsMenu = false
                                onToggleMute()
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                        ) {
                            Text(if (isMuted) "SOUND EFFECTS: OFF" else "SOUND EFFECTS: ON", color = TextPrimary)
                        }
                        OutlinedButton(
                            onClick = {
                                showSettingsMenu = false
                                mapSabotageMode = false
                                showMapDialog = true
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                        ) {
                            Text("OPEN SHIP BLUEPRINT", color = ElectricCyan)
                        }
                        Button(
                            onClick = {
                                showSettingsMenu = false
                                onLeaveRoom()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ImpostorCrimsonDark, contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .border(1.dp, ImpostorCrimson, RoundedCornerShape(12.dp))
                                .testTag("exit_match_button"),
                        ) {
                            Text("LEAVE MATCH TO LOBBY", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (room.roomPhase == RoomPhase.MEETING && eventBanner == null) {
            MeetingVotingDialog(
                room = room,
                players = players,
                logs = logs,
                currentUserId = currentUserId,
                onVote = onVote,
                onSendChat = onSendChat,
                onFinishMeeting = onFinishMeeting,
            )
        }

        if (room.roomPhase == RoomPhase.ENDED && eventBanner == null && ejectionSequence == null) {
            MatchEndDialog(
                room = room,
                players = players,
                onReturnToLobby = onLeaveRoom,
            )
        }
    }
}

@Composable
private fun DramaticBannerOverlay(
    banner: EventBannerState,
    players: List<RoomPlayer>,
) {
    val scaleAnim = remember { Animatable(0.75f) }
    LaunchedEffect(banner.title) {
        scaleAnim.snapTo(0.75f)
        scaleAnim.animateTo(1f, animationSpec = spring(dampingRatio = 0.62f, stiffness = 360f))
    }
    val titleColor = when (banner.style) {
        BannerStyle.ROLE_REVEAL -> if (banner.isImpostorRole) ImpostorCrimson else ElectricCyan
        BannerStyle.MEETING_ALERT -> if (banner.isBodyReport) ImpostorCrimson else AlertGold
        BannerStyle.VICTORY -> CrewEmerald
        BannerStyle.DEFEAT -> ImpostorCrimson
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(titleColor.copy(alpha = 0.22f), Color.Black.copy(alpha = 0.90f)),
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scaleAnim.value)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = banner.title,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp,
                color = titleColor,
                textAlign = TextAlign.Center,
            )
            Text(
                text = banner.subtitle,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFD6E9FF),
                textAlign = TextAlign.Center,
            )
            if (banner.style == BannerStyle.ROLE_REVEAL) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    val lineup = if (banner.isImpostorRole) {
                        players.filter { it.playerRole == PlayerRole.IMPOSTOR }
                    } else {
                        players.take(7)
                    }
                    lineup.forEach { p ->
                        CrewmatePreviewAvatar(
                            color = parseHexColor(p.colorHex),
                            hat = p.hat,
                            pet = p.pet,
                            modifier = Modifier.size(44.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KillCutsceneOverlay(cutscene: KillCutsceneState) {
    val slashProgress = remember { Animatable(0f) }
    LaunchedEffect(cutscene) {
        slashProgress.snapTo(0f)
        slashProgress.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE8160407)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cy = size.height / 2f
            drawRect(
                color = Color(0x45FF1E1E),
                topLeft = Offset(0f, cy - 110f),
                size = Size(size.width, 220f),
            )
            drawLine(
                color = Color.White,
                start = Offset(0f, cy - 60f),
                end = Offset(size.width * slashProgress.value, cy + 60f * slashProgress.value),
                strokeWidth = 10f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = ImpostorCrimson,
                start = Offset(0f, cy - 46f),
                end = Offset(size.width * slashProgress.value, cy + 74f * slashProgress.value),
                strokeWidth = 14f,
                cap = StrokeCap.Round,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            CrewmatePreviewAvatar(
                color = parseHexColor(cutscene.killerColorHex),
                hat = cutscene.killerHat,
                pet = com.example.data.PetType.NONE,
                modifier = Modifier.size(88.dp),
            )
            Text(
                text = "✕",
                fontSize = 44.sp,
                fontWeight = FontWeight.Black,
                color = ImpostorCrimson,
            )
            CrewmatePreviewAvatar(
                color = parseHexColor(cutscene.victimColorHex),
                hat = com.example.data.HatType.NONE,
                pet = com.example.data.PetType.NONE,
                modifier = Modifier
                    .size(80.dp)
                    .alpha(0.65f),
            )
        }
    }
}

@Composable
private fun EjectionSpaceOverlay(ejection: EjectionSequenceState) {
    val floatAnim = remember { Animatable(0f) }
    var visibleChars by remember(ejection.message) { mutableIntStateOf(0) }

    LaunchedEffect(ejection.message) {
        floatAnim.snapTo(0f)
        floatAnim.animateTo(1f, tween(2500, easing = LinearEasing))
    }
    LaunchedEffect(ejection.message) {
        visibleChars = 0
        while (visibleChars < ejection.message.length) {
            delay(48L)
            visibleChars++
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF03060B)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            for (i in 0 until 85) {
                val sx = (((i * 197 + (floatAnim.value * 140f).toInt()) % 1000) / 1000f) * size.width
                val sy = (((i * 89) % 1000) / 1000f) * size.height
                drawCircle(
                    color = Color.White.copy(alpha = if (i % 3 == 0) 0.9f else 0.45f),
                    radius = if (i % 5 == 0) 2.6f else 1.5f,
                    center = Offset(sx, sy),
                )
            }

            ejection.ejectedColorHex?.let { hex ->
                val px = size.width * (0.10f + 0.80f * floatAnim.value)
                val py = size.height * 0.43f
                val spinDeg = floatAnim.value * 540f
                val suit = parseHexColor(hex)
                rotate(degrees = spinDeg, pivot = Offset(px, py)) {
                    drawRoundRect(
                        color = suit,
                        topLeft = Offset(px - 22f, py - 26f),
                        size = Size(44f, 52f),
                        cornerRadius = CornerRadius(18f, 18f),
                    )
                    drawRoundRect(
                        color = Color.Black,
                        topLeft = Offset(px - 22f, py - 26f),
                        size = Size(44f, 52f),
                        cornerRadius = CornerRadius(18f, 18f),
                        style = Stroke(width = 4f),
                    )
                    drawOval(
                        color = Color(0xFF89E3F5),
                        topLeft = Offset(px - 6f, py - 18f),
                        size = Size(28f, 18f),
                    )
                }
            }
        }

        Text(
            text = ejection.message.take(visibleChars),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 86.dp, start = 24.dp, end = 24.dp),
        )
    }
}

@Composable
private fun HudPill(
    text: String,
    borderColor: Color,
    bgColor: Color,
    textColor: Color,
) {
    Surface(
        color = bgColor.copy(alpha = 0.86f),
        shape = RoundedCornerShape(999.dp),
        modifier = Modifier.border(1.dp, borderColor, RoundedCornerShape(999.dp)),
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun VirtualJoystick(
    enabled: Boolean,
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var knobX by remember { mutableFloatStateOf(0f) }
    var knobY by remember { mutableFloatStateOf(0f) }
    val maxRadius = 38f

    LaunchedEffect(knobX, knobY, enabled) {
        if (!enabled) {
            onMove(0f, 0f)
            return@LaunchedEffect
        }
        onMove(knobX / maxRadius, knobY / maxRadius)
    }

    Box(
        modifier = modifier
            .size(114.dp)
            .clip(CircleShape)
            .background(Color(0x5A1A160B))
            .border(3.dp, Color(0xB8E5AF28), CircleShape)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectDragGestures(
                    onDragEnd = {
                        knobX = 0f
                        knobY = 0f
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobX = 0f
                        knobY = 0f
                        onMove(0f, 0f)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val nx = knobX + dragAmount.x
                        val ny = knobY + dragAmount.y
                        val dist = hypot(nx.toDouble(), ny.toDouble()).toFloat()
                        if (dist > maxRadius) {
                            knobX = nx / dist * maxRadius
                            knobY = ny / dist * maxRadius
                        } else {
                            knobX = nx
                            knobY = ny
                        }
                    },
                )
            }
            .testTag("virtual_joystick"),
        contentAlignment = Alignment.Center,
    ) {
        // Concentric inner ring matching reference golden analog stick
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .border(1.5.dp, Color(0x55E5AF28), CircleShape),
        )
        Box(
            modifier = Modifier
                .offset { IntOffset(knobX.roundToInt(), knobY.roundToInt()) }
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = if (enabled) {
                            listOf(Color(0xFFEBD46B), Color(0xCC9E7716))
                        } else {
                            listOf(TextMuted.copy(alpha = 0.4f), SpaceBorderBright)
                        }
                    )
                )
                .border(2.dp, Color(0x99FFF3B0), CircleShape),
        )
    }
}

@Composable
private fun SkeldActionBadge(
    label: String,
    badgeKind: SkeldBadgeKind,
    icon: ImageVector,
    enabled: Boolean,
    ready: Boolean,
    badgeText: String? = null,
    onClick: () -> Unit,
    tag: String,
) {
    val scale by animateFloatAsState(if (ready) 1.06f else 1f, label = "badgePulse")
    val tintOpacity = if (enabled || badgeText != null) 1f else 0.36f

    Box(
        modifier = Modifier
            .scale(scale)
            .minimumInteractiveComponentSize()
            .size(68.dp)
            .alpha(tintOpacity)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center,
    ) {
        // Stylized custom Skeld icon artwork behind crisp action label
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (badgeKind) {
                SkeldBadgeKind.USE -> {
                    val tri = Path().apply {
                        moveTo(w * 0.14f, h * 0.14f)
                        lineTo(w * 0.86f, h * 0.14f)
                        lineTo(w * 0.50f, h * 0.88f)
                        close()
                    }
                    drawPath(tri, if (ready) Color(0xFF47B3D6) else Color(0xFF566876))
                    drawPath(tri, Color.White, style = Stroke(width = 4.5f))
                }
                SkeldBadgeKind.REPORT -> {
                    // White starburst background + crimson megaphone ring
                    drawCircle(Color.White, radius = w * 0.38f, center = Offset(w * 0.50f, h * 0.46f))
                    drawCircle(Color(0xFFD32F2F), radius = w * 0.33f, center = Offset(w * 0.50f, h * 0.46f), style = Stroke(4f))
                }
                SkeldBadgeKind.KILL -> {
                    drawCircle(Color(0xFF8F1414), radius = w * 0.38f, center = Offset(w * 0.50f, h * 0.46f))
                    drawCircle(Color(0xFFFF5252), radius = w * 0.38f, center = Offset(w * 0.50f, h * 0.46f), style = Stroke(3.5f))
                }
                SkeldBadgeKind.SABOTAGE -> {
                    // Hooded crimson Impostor badge matching screenshot bottom-right
                    val hood = Path().apply {
                        moveTo(w * 0.50f, h * 0.10f)
                        lineTo(w * 0.84f, h * 0.46f)
                        lineTo(w * 0.78f, h * 0.80f)
                        lineTo(w * 0.22f, h * 0.80f)
                        lineTo(w * 0.16f, h * 0.46f)
                        close()
                    }
                    drawPath(hood, Color(0xFFB71C1C))
                    drawPath(hood, Color.White, style = Stroke(width = 3.5f))
                }
                SkeldBadgeKind.VENT -> {
                    drawRoundRect(
                        color = Color(0xFF546778),
                        topLeft = Offset(w * 0.14f, h * 0.16f),
                        size = Size(w * 0.72f, h * 0.62f),
                        cornerRadius = CornerRadius(12f, 12f),
                    )
                    drawRoundRect(
                        color = if (ready) AlertGold else Color.White,
                        topLeft = Offset(w * 0.14f, h * 0.16f),
                        size = Size(w * 0.72f, h * 0.62f),
                        cornerRadius = CornerRadius(12f, 12f),
                        style = Stroke(width = 3.5f),
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                maxLines = 1,
            )
        }

        if (badgeText != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color(0xA6000000)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = badgeText,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                )
            }
        }
    }
}
