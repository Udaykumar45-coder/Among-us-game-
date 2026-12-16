package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.GameRoom
import com.example.data.MatchWinner
import com.example.data.MissionLog
import com.example.data.PlayerRole
import com.example.data.RoomPlayer
import com.example.data.ShipMap
import com.example.ui.theme.AlertGold
import com.example.ui.theme.CrewEmerald
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanDim
import com.example.ui.theme.ImpostorCrimson
import com.example.ui.theme.SpacePanel
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.parseHexColor
import kotlin.math.roundToInt

@Composable
fun SecurityCamerasDialog(
    players: List<RoomPlayer>,
    onDismiss: () -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cctvRec")
    val recAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(tween(700, easing = LinearEasing), RepeatMode.Reverse),
        label = "recBlink",
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = SpacePanel,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .widthIn(max = 640.dp)
                .border(2.dp, ElectricCyan.copy(alpha = 0.7f), RoundedCornerShape(18.dp)),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(ImpostorCrimson.copy(alpha = recAlpha)),
                        )
                        Text("SECURITY CAMERAS — LIVE FEED", style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close cameras", tint = TextPrimary)
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(210.dp),
                ) {
                    items(ShipMap.securityCams, key = { it.id }) { feed ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF091219))
                                .border(1.5.dp, Color(0xFF33526E), RoundedCornerShape(10.dp))
                                .padding(6.dp),
                        ) {
                            Text(feed.label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AlertGold)
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(106.dp),
                            ) {
                                var y = 8f
                                while (y < size.height) {
                                    drawLine(Color.White.copy(alpha = 0.04f), Offset(0f, y), Offset(size.width, y), 1f)
                                    y += 8f
                                }
                                val left = feed.centerX - feed.viewW / 2f
                                val top = feed.centerY - feed.viewH / 2f
                                val sx = size.width / feed.viewW
                                val sy = size.height / feed.viewH

                                ShipMap.halls.forEach { h ->
                                    drawRect(
                                        color = Color(0xFF31424E),
                                        topLeft = Offset((h.x - left) * sx, (h.y - top) * sy),
                                        size = Size(h.w * sx, h.h * sy),
                                    )
                                }
                                players.filter { it.alive && !it.venting }.forEach { p ->
                                    val px = (p.posX - left) * sx
                                    val py = (p.posY - top) * sy
                                    if (px in 0f..size.width && py in 0f..size.height) {
                                        drawCircle(parseHexColor(p.colorHex), radius = 10f, center = Offset(px, py))
                                        drawCircle(Color.Black, radius = 10f, center = Offset(px, py), style = Stroke(2f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminTableDialog(
    players: List<RoomPlayer>,
    onDismiss: () -> Unit,
) {
    val textMeasurer = rememberTextMeasurer()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = SpacePanel,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .widthIn(max = 600.dp)
                .border(2.dp, Color(0xFF1EBD65), RoundedCornerShape(18.dp)),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("ADMIN TABLE — LIVE CREW RADAR", style = MaterialTheme.typography.titleMedium, color = Color(0xFF49E88A))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close admin map", tint = TextPrimary)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF04140B))
                        .border(2.dp, Color(0xFF1EBD65), RoundedCornerShape(12.dp)),
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val sx = size.width / ShipMap.WORLD_WIDTH
                        val sy = size.height / ShipMap.WORLD_HEIGHT
                        ShipMap.rooms.forEach { r ->
                            val scaledPoly = r.polygon.map { Offset(it.x * sx, it.y * sy) }
                            val path = polygonToPath(scaledPoly)
                            drawPath(path, Color(0x301EBD65))
                            drawPath(path, Color(0xFF1EBD65), style = Stroke(2f))
                            val count = players.count {
                                it.alive && !it.venting &&
                                    it.posX >= r.x && it.posX <= r.x + r.w &&
                                    it.posY >= r.y && it.posY <= r.y + r.h
                            }
                            if (count > 0) {
                                val badge = textMeasurer.measure(
                                    text = "$count",
                                    style = TextStyle(color = AlertGold, fontSize = 13.sp, fontWeight = FontWeight.Black),
                                )
                                drawCircle(
                                    color = Color(0xFF1EBD65),
                                    radius = 12f,
                                    center = Offset((r.x + r.w / 2f) * sx, (r.y + r.h / 2f) * sy),
                                )
                                drawText(
                                    badge,
                                    topLeft = Offset(
                                        (r.x + r.w / 2f) * sx - badge.size.width / 2f,
                                        (r.y + r.h / 2f) * sy - badge.size.height / 2f,
                                    ),
                                )
                            }
                        }
                    }
                }
                Text(
                    text = "Shows live head counts inside each Skeld room (hallways hidden).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                )
            }
        }
    }
}

/**
 * Translucent full-screen polygonal Skeld Blueprint Map & Sabotage overlay
 * matching Screenshot_20261216_204213_f650c5f3.jpg directly over the live world.
 */
@Composable
fun SkeldMapDialog(
    players: List<RoomPlayer>,
    currentUserId: String,
    sabotageMode: Boolean,
    onTriggerSabotage: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val me = players.firstOrNull { it.id == currentUserId }
    val assigned = me?.tasks ?: emptyList()
    val done = me?.doneTasks ?: emptyList()
    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x28000000))
            .safeDrawingPadding()
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxHeight(0.86f)
                .fillMaxWidth(0.84f)
                .widthIn(max = 760.dp)
                .aspectRatio(ShipMap.WORLD_WIDTH / ShipMap.WORLD_HEIGHT, matchHeightConstraintsFirst = true),
        ) {
            val mapW = maxWidth
            val mapH = maxHeight

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(sabotageMode) {
                        if (!sabotageMode) return@pointerInput
                        detectTapGestures { tap ->
                            val mx = (tap.x / size.width) * ShipMap.WORLD_WIDTH
                            val my = (tap.y / size.height) * ShipMap.WORLD_HEIGHT
                            val hit = ShipMap.sabotageTargets.firstOrNull { st ->
                                ShipMap.distance(st.x, st.y, mx, my) < 170f
                            }
                            if (hit != null) {
                                onTriggerSabotage(hit.kind)
                                onDismiss()
                            }
                        }
                    },
            ) {
                val sx = size.width / ShipMap.WORLD_WIDTH
                val sy = size.height / ShipMap.WORLD_HEIGHT

                // Translucent Hallways (light pink/red in Sabotage mode, light blue in Map mode)
                val hallCol = if (sabotageMode) Color(0x9EF5B4B4) else Color(0x9E87B8D8)
                ShipMap.halls.forEach { h ->
                    drawRect(hallCol, Offset(h.x * sx, h.y * sy), Size(h.w * sx, h.h * sy))
                    drawRect(Color.White.copy(alpha = 0.7f), Offset(h.x * sx, h.y * sy), Size(h.w * sx, h.h * sy), style = Stroke(1.6f))
                }

                // Polygonal Skeld Rooms with crisp white outlines
                val roomCol = if (sabotageMode) Color(0xD8D41414) else Color(0xD81B6399)
                ShipMap.rooms.forEach { r ->
                    val scaledPoly = r.polygon.map { Offset(it.x * sx, it.y * sy) }
                    val path = polygonToPath(scaledPoly)
                    drawPath(path, roomCol)
                    drawPath(path, Color.White, style = Stroke(2.4f))

                    val lbl = textMeasurer.measure(
                        text = r.name,
                        style = TextStyle(color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                    )
                    drawText(
                        lbl,
                        topLeft = Offset((r.x + r.w / 2f) * sx - lbl.size.width / 2f, (r.y + r.h / 2f) * sy - lbl.size.height / 2f),
                    )
                }

                // Remaining Task Gold Beacons
                if (!sabotageMode) {
                    ShipMap.stations.filter { it.id in assigned && it.id !in done }.forEach { t ->
                        drawCircle(AlertGold, radius = 9f, center = Offset(t.x * sx, t.y * sy))
                        drawCircle(Color(0xFF3E2A00), radius = 9f, center = Offset(t.x * sx, t.y * sy), style = Stroke(1.5f))
                        val exc = textMeasurer.measure("!", TextStyle(color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Black))
                        drawText(exc, topLeft = Offset(t.x * sx - exc.size.width / 2f, t.y * sy - exc.size.height / 2f))
                    }
                }

                // Live Player Marker on Map
                if (me != null) {
                    val pin = Offset(me.posX * sx, me.posY * sy)
                    drawCircle(parseHexColor(me.colorHex), radius = 10f, center = pin)
                    drawCircle(Color.White, radius = 10f, center = pin, style = Stroke(3f))
                }
            }

            // Clickable Circular Metallic Sabotage Action Buttons (48.dp+ touch targets)
            if (sabotageMode) {
                ShipMap.sabotageTargets.forEach { st ->
                    val fx = st.x / ShipMap.WORLD_WIDTH
                    val fy = st.y / ShipMap.WORLD_HEIGHT
                    Box(
                        modifier = Modifier
                            .offset(x = mapW * fx - 24.dp, y = mapH * fy - 24.dp)
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE0E5EB))
                            .border(2.5.dp, Color(0xFF1F2730), CircleShape)
                            .clickable {
                                SoundEffects.playClick()
                                onTriggerSabotage(st.kind)
                                onDismiss()
                            }
                            .testTag("sabotage_${st.kind}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = st.symbol,
                            fontSize = if (st.kind == "o2") 13.sp else 17.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF222A32),
                        )
                    }
                }
            }

            // Top-Left Circular White Close Button matching Screenshot 204213
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = 8.dp, y = (-8).dp)
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .shadow(6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color(0xFFF1F5F9))
                    .border(2.5.dp, Color(0xFF334155), CircleShape)
                    .clickable(onClick = onDismiss)
                    .testTag("close_map_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close map", tint = Color(0xFF1E293B), modifier = Modifier.size(24.dp))
            }
        }
    }
}

/**
 * Metallic Tablet Voting Overlay matching Screenshot_20261216_204219_1c4e1d35.jpg
 */
@Composable
fun MeetingVotingDialog(
    room: GameRoom,
    players: List<RoomPlayer>,
    logs: List<MissionLog>,
    currentUserId: String,
    onVote: (String) -> Unit,
    onSendChat: (String, String) -> Unit,
    onFinishMeeting: () -> Unit,
) {
    val me = players.firstOrNull { it.id == currentUserId }
    val alivePlayers = players.filter { it.alive }
    val myVote = me?.voteTarget ?: ""
    val votesSubmitted = alivePlayers.count { it.voteTarget.isNotEmpty() }
    var chatInput by remember { mutableStateOf("") }
    var showChatView by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            // Metallic Light Steel Tablet Outer Bezel
            Row(
                modifier = Modifier
                    .widthIn(max = 650.dp)
                    .fillMaxWidth()
                    .shadow(18.dp, RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFB7C2CE), Color(0xFF9BA7B4)),
                        )
                    )
                    .border(3.dp, Color(0xFF54606D), RoundedCornerShape(22.dp))
                    .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Inner Icy-Blue Screen
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFFC7DEF1), Color(0xFFB2D0EA), Color(0xFFC4DCF0)),
                            )
                        )
                        .border(2.5.dp, Color(0xFF56687A), RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Top Header + Speech Bubble Chat Toggle
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Who Is The Impostor?",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(horizontal = 48.dp),
                            )
                            Surface(
                                color = if (showChatView) Color(0xFFFFF3C4) else Color.White,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .minimumInteractiveComponentSize()
                                    .border(2.dp, Color(0xFF1F2937), RoundedCornerShape(12.dp))
                                    .clickable {
                                        SoundEffects.playClick()
                                        showChatView = !showChatView
                                    }
                                    .testTag("toggle_meeting_chat_button"),
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ChatBubbleOutline,
                                        contentDescription = "Toggle chat",
                                        tint = Color(0xFF1E293B),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }

                        if (!showChatView) {
                            // 2-Column White Rounded Player Vote Cards
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(182.dp),
                            ) {
                                items(players, key = { it.id }) { p ->
                                    val isMe = p.id == currentUserId
                                    val isCaller = p.id == room.meetingCallerUid
                                    val selected = myVote == p.id
                                    val canVoteThis = (me?.alive == true) && p.alive && myVote.isEmpty()

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .shadow(if (p.alive) 3.dp else 0.dp, RoundedCornerShape(8.dp))
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                when {
                                                    selected -> Color(0xFFE6F4EA)
                                                    !p.alive -> Color(0xFFC8D3DC)
                                                    else -> Color.White
                                                }
                                            )
                                            .border(
                                                width = if (selected) 2.5.dp else 1.dp,
                                                color = if (selected) CrewEmerald else Color(0xFF8CA4BA),
                                                shape = RoundedCornerShape(8.dp),
                                            )
                                            .clickable(enabled = canVoteThis) { onVote(p.id) }
                                            .padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        // Mini Drawn Crewmate Head/Torso Icon (+ Red X when Dead!)
                                        MiniVoteCrewmateIcon(
                                            color = parseHexColor(p.colorHex),
                                            alive = p.alive,
                                            modifier = Modifier.size(30.dp),
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isMe) "You" else p.name,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = when {
                                                    isMe -> Color(0xFFD32F2F)
                                                    p.alive -> Color(0xFF1E293B)
                                                    else -> Color(0xFF475569)
                                                },
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            if (selected) {
                                                Text("VOTED ✓", fontSize = 9.sp, fontWeight = FontWeight.Black, color = CrewEmerald)
                                            } else if (p.alive && p.voteTarget.isNotEmpty()) {
                                                Text("I VOTED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0284C7))
                                            }
                                        }
                                        if (isCaller) {
                                            Icon(
                                                imageVector = Icons.Default.Campaign,
                                                contentDescription = "Meeting caller",
                                                tint = Color(0xFF64748B),
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // Discussion Chat View
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(182.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.88f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .border(1.5.dp, Color(0xFF7D9AB5), RoundedCornerShape(10.dp)),
                                ) {
                                    LazyColumn(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        items(logs.takeLast(14), key = { it.id }) { log ->
                                            Text(
                                                text = log.message,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF1E293B),
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    OutlinedTextField(
                                        value = chatInput,
                                        onValueChange = { if (it.length <= 100) chatInput = it },
                                        placeholder = { Text("Type message...", fontSize = 12.sp, color = Color(0xFF64748B)) },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF1E293B),
                                            unfocusedBorderColor = Color(0xFF64748B),
                                            focusedContainerColor = Color.White,
                                            unfocusedContainerColor = Color.White,
                                            focusedTextColor = Color(0xFF0F172A),
                                            unfocusedTextColor = Color(0xFF0F172A),
                                        ),
                                        modifier = Modifier.weight(1f),
                                    )
                                    IconButton(
                                        onClick = {
                                            if (chatInput.isNotBlank() && me != null) {
                                                onSendChat(me.name, chatInput)
                                                chatInput = ""
                                            }
                                        },
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send chat", tint = Color(0xFF0F172A))
                                    }
                                }
                            }
                        }

                        // Bottom Tablet Footer: SKIP VOTE + RESOLVE + "Vote Ends in: 59s"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color(0xFFB3C0CC), Color(0xFF7B8896)),
                                            )
                                        )
                                        .border(2.dp, Color(0xFF1E293B), RoundedCornerShape(6.dp))
                                        .clickable(enabled = me?.alive == true && myVote.isEmpty()) { onVote("skip") }
                                        .padding(horizontal = 14.dp)
                                        .testTag("skip_vote_button"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (myVote == "skip") "SKIPPED ✓" else "SKIP VOTE",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF0F172A),
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF2B608C))
                                        .border(1.5.dp, Color(0xFF0F172A), RoundedCornerShape(6.dp))
                                        .clickable(onClick = onFinishMeeting)
                                        .padding(horizontal = 12.dp)
                                        .testTag("resolve_meeting_button"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "RESOLVE ($votesSubmitted/${alivePlayers.size})",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                }
                            }

                            Text(
                                text = "Vote Ends in: ${room.voteSecondsLeft}s",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B),
                            )
                        }
                    }
                }

                // Right Tablet Bezel with Circular Home Button & Running Figure Emblem
                Column(
                    modifier = Modifier
                        .width(44.dp)
                        .height(280.dp)
                        .padding(start = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Spacer(Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color.White, Color(0xFFD5DDE5), Color(0xFF9AA7B2)),
                                )
                            )
                            .border(2.dp, Color(0xFF5D6A77), CircleShape),
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.DirectionsRun,
                        contentDescription = null,
                        tint = Color(0xFF475569),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniVoteCrewmateIcon(
    color: Color,
    alive: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val outline = Color(0xFF0F172A)
        val drawCol = if (alive) color else color.copy(alpha = 0.65f)

        // Backpack
        drawRoundRect(
            color = drawCol,
            topLeft = Offset(cx - w * 0.42f, cy - h * 0.16f),
            size = Size(w * 0.22f, h * 0.46f),
            cornerRadius = CornerRadius(4f, 4f),
        )
        drawRoundRect(
            color = outline,
            topLeft = Offset(cx - w * 0.42f, cy - h * 0.16f),
            size = Size(w * 0.22f, h * 0.46f),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(2.2f),
        )

        // Bean torso
        drawRoundRect(
            color = drawCol,
            topLeft = Offset(cx - w * 0.28f, cy - h * 0.34f),
            size = Size(w * 0.60f, h * 0.68f),
            cornerRadius = CornerRadius(10f, 10f),
        )
        drawRoundRect(
            color = outline,
            topLeft = Offset(cx - w * 0.28f, cy - h * 0.34f),
            size = Size(w * 0.60f, h * 0.68f),
            cornerRadius = CornerRadius(10f, 10f),
            style = Stroke(2.4f),
        )

        // Visor
        drawOval(
            color = Color(0xFF8BE5F6),
            topLeft = Offset(cx - w * 0.04f, cy - h * 0.22f),
            size = Size(w * 0.40f, h * 0.28f),
        )
        drawOval(
            color = outline,
            topLeft = Offset(cx - w * 0.04f, cy - h * 0.22f),
            size = Size(w * 0.40f, h * 0.28f),
            style = Stroke(2f),
        )

        if (!alive) {
            drawLine(
                color = Color(0xFFD32F2F),
                start = Offset(w * 0.10f, h * 0.14f),
                end = Offset(w * 0.90f, h * 0.86f),
                strokeWidth = 4.2f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color(0xFFD32F2F),
                start = Offset(w * 0.90f, h * 0.14f),
                end = Offset(w * 0.10f, h * 0.86f),
                strokeWidth = 4.2f,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
fun MatchEndDialog(
    room: GameRoom,
    players: List<RoomPlayer>,
    onReturnToLobby: () -> Unit,
) {
    val winner = room.matchWinner
    val impostors = players.filter { it.playerRole == PlayerRole.IMPOSTOR }.joinToString(", ") { it.name }
    val headlineColor = if (winner == MatchWinner.IMPOSTOR) ImpostorCrimson else CrewEmerald

    Dialog(onDismissRequest = {}) {
        Surface(
            color = SpacePanel,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .border(2.dp, headlineColor, RoundedCornerShape(22.dp)),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = if (winner == MatchWinner.IMPOSTOR) "DEFEAT" else "VICTORY",
                    style = MaterialTheme.typography.headlineMedium,
                    color = headlineColor,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = when (winner) {
                        MatchWinner.TASKS -> "Crewmates completed all tasks!"
                        MatchWinner.CREW -> "All Impostors ejected!"
                        MatchWinner.IMPOSTOR -> "Impostor outnumbered the crew!"
                        MatchWinner.NONE -> "Match ended."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                )
                if (impostors.isNotEmpty()) {
                    Text(
                        text = "Impostor: $impostors",
                        style = MaterialTheme.typography.labelLarge,
                        color = ImpostorCrimson,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onReturnToLobby,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyanDim,
                        contentColor = TextPrimary,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .border(1.dp, ElectricCyan, RoundedCornerShape(14.dp))
                        .testTag("play_again_button"),
                ) {
                    Text("RETURN TO LOBBY", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
