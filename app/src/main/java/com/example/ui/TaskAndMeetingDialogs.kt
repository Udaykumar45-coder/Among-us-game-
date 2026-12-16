package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.TaskMiniGameType
import com.example.data.TaskStation
import com.example.ui.theme.AlertGold
import com.example.ui.theme.CrewEmerald
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ImpostorCrimson
import com.example.ui.theme.SpaceBorderBright
import com.example.ui.theme.SpaceDeep
import com.example.ui.theme.SpacePanel
import com.example.ui.theme.SpaceVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun TaskMiniGameDialog(
    station: TaskStation,
    playerName: String = "Crewmate",
    playerColorHex: String = "#F37021",
    onComplete: () -> Unit,
    onDismiss: () -> Unit,
) {
    var solved by remember(station.id) { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = SpacePanel,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .widthIn(max = 520.dp)
                .border(2.dp, SpaceBorderBright, RoundedCornerShape(20.dp)),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = station.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = ElectricCyan,
                        )
                        Text(
                            text = station.roomName,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close task", tint = TextPrimary)
                    }
                }

                when (station.type) {
                    TaskMiniGameType.WIRES -> FixWiringMiniGame(
                        onSolved = {
                            solved = true
                            onComplete()
                        },
                    )
                    TaskMiniGameType.CARD -> SwipeCardMiniGame(
                        onSolved = {
                            solved = true
                            onComplete()
                        },
                    )
                    TaskMiniGameType.ASTEROIDS -> ClearAsteroidsMiniGame(
                        onSolved = {
                            solved = true
                            onComplete()
                        },
                    )
                    TaskMiniGameType.SCAN -> MedBayScanMiniGame(
                        playerName = playerName,
                        playerColorHex = playerColorHex,
                        onSolved = {
                            solved = true
                            onComplete()
                        },
                    )
                    TaskMiniGameType.O2 -> CleanO2FilterMiniGame(
                        onSolved = {
                            solved = true
                            onComplete()
                        },
                    )
                    TaskMiniGameType.ENGINE -> AlignEngineMiniGame(
                        onSolved = {
                            solved = true
                            onComplete()
                        },
                    )
                    TaskMiniGameType.FUEL -> FuelEnginesMiniGame(
                        onSolved = {
                            solved = true
                            onComplete()
                        },
                    )
                    TaskMiniGameType.CHART -> ChartCourseMiniGame(
                        onSolved = {
                            solved = true
                            onComplete()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun FixWiringMiniGame(onSolved: () -> Unit) {
    val leftColors = remember { listOf(Color(0xFFE53935), Color(0xFF1E88E5), Color(0xFFFDD835), Color(0xFFEC407A)) }
    val rightColors = remember { leftColors.shuffled() }
    var selectedLeftIdx by remember { mutableIntStateOf(-1) }
    var dragLeftIdx by remember { mutableIntStateOf(-1) }
    var dragPos by remember { mutableStateOf<Offset?>(null) }
    val matchedPairs = remember { mutableStateListOf<Pair<Int, Int>>() }
    var hint by remember { mutableStateOf("Drag or tap a left wire to its matching color on the right.") }

    LaunchedEffect(matchedPairs.size) {
        if (matchedPairs.size == 4) {
            delay(280L)
            onSolved()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(178.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0A121D))
                .border(2.dp, Color(0xFF334E6B), RoundedCornerShape(12.dp))
                .padding(14.dp)
                .pointerInput(matchedPairs.size) {
                    detectDragGestures(
                        onDragStart = { start ->
                            val rowH = size.height / 4f
                            val lIdx = (start.y / rowH).toInt().coerceIn(0, 3)
                            if (start.x < size.width * 0.35f && matchedPairs.none { it.first == lIdx }) {
                                dragLeftIdx = lIdx
                                dragPos = start
                                SoundEffects.playClick()
                            } else {
                                dragLeftIdx = -1
                            }
                        },
                        onDrag = { change, _ ->
                            if (dragLeftIdx >= 0) {
                                change.consume()
                                dragPos = change.position
                            }
                        },
                        onDragEnd = {
                            val end = dragPos
                            if (dragLeftIdx >= 0 && end != null && end.x > size.width * 0.60f) {
                                val rowH = size.height / 4f
                                val rIdx = (end.y / rowH).toInt().coerceIn(0, 3)
                                if (matchedPairs.none { it.second == rIdx } && leftColors[dragLeftIdx] == rightColors[rIdx]) {
                                    matchedPairs.add(dragLeftIdx to rIdx)
                                    SoundEffects.playClick()
                                } else {
                                    hint = "Match the same wire color!"
                                }
                            }
                            dragLeftIdx = -1
                            dragPos = null
                        },
                        onDragCancel = {
                            dragLeftIdx = -1
                            dragPos = null
                        },
                    )
                },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val rowHeight = size.height / 4f
                matchedPairs.forEach { (lIdx, rIdx) ->
                    val y1 = rowHeight * (lIdx + 0.5f)
                    val y2 = rowHeight * (rIdx + 0.5f)
                    drawLine(
                        color = leftColors[lIdx],
                        start = Offset(24f, y1),
                        end = Offset(size.width - 24f, y2),
                        strokeWidth = 12f,
                        cap = StrokeCap.Round,
                    )
                }
                if (dragLeftIdx >= 0 && dragPos != null) {
                    val y1 = rowHeight * (dragLeftIdx + 0.5f)
                    drawLine(
                        color = leftColors[dragLeftIdx],
                        start = Offset(24f, y1),
                        end = dragPos!!,
                        strokeWidth = 12f,
                        cap = StrokeCap.Round,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceAround,
                ) {
                    leftColors.forEachIndexed { idx, col ->
                        val isDone = matchedPairs.any { it.first == idx }
                        val isActive = selectedLeftIdx == idx || dragLeftIdx == idx
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(width = 48.dp, height = 38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(col)
                                .border(
                                    width = if (isActive) 3.dp else 2.dp,
                                    color = if (isActive) Color.White else Color.White.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(8.dp),
                                )
                                .clickable(enabled = !isDone) {
                                    SoundEffects.playClick()
                                    selectedLeftIdx = idx
                                },
                        )
                    }
                }
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceAround,
                ) {
                    rightColors.forEachIndexed { rIdx, col ->
                        val isDone = matchedPairs.any { it.second == rIdx }
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(width = 48.dp, height = 38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(col)
                                .border(2.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                .clickable(enabled = !isDone && selectedLeftIdx >= 0) {
                                    SoundEffects.playClick()
                                    if (leftColors[selectedLeftIdx] == col) {
                                        matchedPairs.add(selectedLeftIdx to rIdx)
                                        selectedLeftIdx = -1
                                    } else {
                                        hint = "Match the same wire color!"
                                    }
                                },
                        )
                    }
                }
            }
        }
        Text(text = hint, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
    }
}

@Composable
private fun SwipeCardMiniGame(onSolved: () -> Unit) {
    var cardInserted by remember { mutableStateOf(false) }
    var cardOffsetX by remember { mutableFloatStateOf(0f) }
    var statusText by remember { mutableStateOf("Tap your ID Card in the wallet to insert it.") }
    var statusColor by remember { mutableStateOf(AlertGold) }
    var accepted by remember { mutableStateOf(false) }
    var dragStartMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(accepted) {
        if (accepted) {
            delay(480L)
            onSolved()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Card Reader Top Housing
        Surface(
            color = Color(0xFF1D2835),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, Color(0xFF475C73), RoundedCornerShape(14.dp)),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = statusText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(if (statusColor == ImpostorCrimson) ImpostorCrimson else Color(0xFF3E1919)),
                        )
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(if (accepted) CrewEmerald else Color(0xFF183B1F)),
                        )
                    }
                }

                // Swipe Track
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0A1118))
                        .border(1.5.dp, Color(0xFF33495E), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    val density = LocalDensity.current
                    val maxDragPx = with(density) { (maxWidth - 110.dp).toPx().coerceAtLeast(80f) }

                    if (cardInserted) {
                        Box(
                            modifier = Modifier
                                .offset { IntOffset(cardOffsetX.roundToInt(), 0) }
                                .padding(start = 6.dp)
                                .size(width = 102.dp, height = 56.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFEFF5FA))
                                .border(2.dp, Color(0xFF28557A), RoundedCornerShape(8.dp))
                                .pointerInput(accepted, maxDragPx) {
                                    if (accepted) return@pointerInput
                                    detectDragGestures(
                                        onDragStart = {
                                            dragStartMs = System.currentTimeMillis()
                                            statusText = "SWIPING..."
                                            statusColor = ElectricCyan
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            cardOffsetX = (cardOffsetX + dragAmount.x).coerceIn(0f, maxDragPx)
                                        },
                                        onDragEnd = {
                                            val elapsed = System.currentTimeMillis() - dragStartMs
                                            val ratio = cardOffsetX / maxDragPx
                                            if (ratio < 0.80f) {
                                                SoundEffects.playCardBad()
                                                statusText = "BAD READ. SWIPE ALL THE WAY."
                                                statusColor = ImpostorCrimson
                                                cardOffsetX = 0f
                                            } else if (elapsed < 260L) {
                                                SoundEffects.playCardBad()
                                                statusText = "TOO FAST. TRY AGAIN."
                                                statusColor = ImpostorCrimson
                                                cardOffsetX = 0f
                                            } else if (elapsed > 1400L) {
                                                SoundEffects.playCardBad()
                                                statusText = "TOO SLOW. TRY AGAIN."
                                                statusColor = ImpostorCrimson
                                                cardOffsetX = 0f
                                            } else {
                                                SoundEffects.playCardGood()
                                                statusText = "ACCEPTED. THANK YOU."
                                                statusColor = CrewEmerald
                                                accepted = true
                                            }
                                        },
                                    )
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Default.CreditCard, contentDescription = null, tint = Color(0xFF1D4ED8), modifier = Modifier.size(18.dp))
                                Text("SKELD ID", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFF0F172A))
                            }
                        }
                    } else {
                        Text(
                            text = "INSERT CARD BELOW →",
                            fontSize = 11.sp,
                            color = TextMuted,
                            modifier = Modifier.padding(start = 14.dp),
                        )
                    }
                }
            }
        }

        // Wallet at bottom
        if (!cardInserted) {
            Button(
                onClick = {
                    SoundEffects.playClick()
                    cardInserted = true
                    statusText = "Swipe card steadily from left to right →"
                    statusColor = ElectricCyan
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF5D3A24),
                    contentColor = Color(0xFFFFE5B4),
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .border(2.dp, Color(0xFF8C5A3B), RoundedCornerShape(14.dp))
                    .testTag("insert_card_button"),
            ) {
                Icon(Icons.Default.CreditCard, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("PULL ID CARD FROM WALLET", fontWeight = FontWeight.Bold)
            }
        }
    }
}

private data class AsteroidTarget(
    val id: Int,
    var xRatio: Float,
    var yRatio: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float,
    var alive: Boolean = true,
)

@Composable
private fun ClearAsteroidsMiniGame(onSolved: () -> Unit) {
    val targetTotal = 8
    var destroyedCount by remember { mutableIntStateOf(0) }
    val asteroids = remember {
        mutableStateListOf(
            AsteroidTarget(0, 0.85f, 0.25f, -0.22f, 0.08f, 24f),
            AsteroidTarget(1, 0.92f, 0.65f, -0.26f, -0.06f, 26f),
            AsteroidTarget(2, 0.72f, 0.45f, -0.18f, 0.10f, 22f),
            AsteroidTarget(3, 0.96f, 0.82f, -0.24f, -0.12f, 25f),
        )
    }
    var lastShot by remember { mutableStateOf<Offset?>(null) }
    var tick by remember { mutableIntStateOf(0) }

    LaunchedEffect(destroyedCount) {
        if (destroyedCount >= targetTotal) {
            delay(280L)
            onSolved()
        }
    }

    LaunchedEffect(Unit) {
        while (isActive && destroyedCount < targetTotal) {
            delay(33L)
            tick++
            for (i in asteroids.indices) {
                val a = asteroids[i]
                if (!a.alive) continue
                var nx = a.xRatio + a.vx * 0.033f
                var ny = a.yRatio + a.vy * 0.033f
                if (nx < -0.05f || ny < 0.05f || ny > 0.95f) {
                    nx = 0.98f
                    ny = 0.18f + Random.nextFloat() * 0.64f
                }
                asteroids[i] = a.copy(xRatio = nx, yRatio = ny)
            }
            if (tick % 12 == 0) {
                lastShot = null
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Tap asteroids to fire Weapons lasers!", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
            Text("Destroyed: $destroyedCount/$targetTotal", fontWeight = FontWeight.ExtraBold, color = CrewEmerald)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(178.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF04140B))
                .border(2.dp, Color(0xFF2E6B40), RoundedCornerShape(12.dp)),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(destroyedCount) {
                        detectTapGestures { tap ->
                            if (destroyedCount >= targetTotal) return@detectTapGestures
                            SoundEffects.playLaser()
                            lastShot = tap
                            val hitIdx = asteroids.indexOfFirst { a ->
                                a.alive && hypot(
                                    (tap.x - a.xRatio * size.width).toDouble(),
                                    (tap.y - a.yRatio * size.height).toDouble(),
                                ) <= a.radius + 26f
                            }
                            if (hitIdx >= 0) {
                                destroyedCount++
                                asteroids[hitIdx] = AsteroidTarget(
                                    id = asteroids[hitIdx].id + 10,
                                    xRatio = 0.98f,
                                    yRatio = 0.16f + Random.nextFloat() * 0.68f,
                                    vx = -(0.18f + Random.nextFloat() * 0.15f),
                                    vy = (Random.nextFloat() - 0.5f) * 0.18f,
                                    radius = 22f + Random.nextFloat() * 8f,
                                )
                            }
                        }
                    },
            ) {
                // CRT Crosshair grid
                drawLine(Color(0x334BFF84), Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), strokeWidth = 1.5f)
                drawLine(Color(0x334BFF84), Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), strokeWidth = 1.5f)

                // Asteroids
                asteroids.forEach { a ->
                    if (!a.alive) return@forEach
                    val c = Offset(a.xRatio * size.width, a.yRatio * size.height)
                    val rock = Path().apply {
                        for (k in 0 until 7) {
                            val ang = (k / 7.0) * PI * 2.0
                            val rad = a.radius * (if (k % 2 == 0) 1f else 0.78f)
                            val px = c.x + cos(ang).toFloat() * rad
                            val py = c.y + sin(ang).toFloat() * rad
                            if (k == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    drawPath(rock, Color(0xFF5D534A))
                    drawPath(rock, Color(0xFF9C8F82), style = Stroke(width = 2.5f))
                }

                // Twin Lasers when fired
                lastShot?.let { target ->
                    drawLine(Color(0xFF66FF88), Offset(0f, size.height), target, strokeWidth = 4f, cap = StrokeCap.Round)
                    drawLine(Color(0xFF66FF88), Offset(size.width, size.height), target, strokeWidth = 4f, cap = StrokeCap.Round)
                    drawCircle(Color(0xAA66FF88), radius = 16f, center = target, style = Stroke(3f))
                }
            }
        }
    }
}

@Composable
private fun MedBayScanMiniGame(
    playerName: String,
    playerColorHex: String,
    onSolved: () -> Unit,
) {
    var scanning by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(scanning) {
        if (scanning) {
            SoundEffects.playScan()
            while (progress < 1f) {
                delay(80L)
                progress = (progress + 0.028f).coerceAtMost(1f)
            }
            SoundEffects.playScan()
            delay(220L)
            onSolved()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF041712))
                .border(2.dp, Color(0xFF2B8C5E), RoundedCornerShape(12.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left: Animated Holographic Scanner Silhouette
            Box(
                modifier = Modifier
                    .width(100.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF08241C)),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    // Crewmate outline
                    drawRoundRect(
                        color = Color(0xFF4BFF84),
                        topLeft = Offset(cx - 22f, cy - 28f),
                        size = Size(44f, 52f),
                        cornerRadius = CornerRadius(20f, 20f),
                        style = Stroke(width = 2.5f),
                    )
                    drawOval(
                        color = Color(0xFF4BFF84),
                        topLeft = Offset(cx - 6f, cy - 18f),
                        size = Size(28f, 16f),
                        style = Stroke(width = 2f),
                    )
                    // Sweeping scan laser beam
                    if (scanning) {
                        val beamY = size.height * (0.15f + 0.7f * abs(sin(progress * PI.toFloat() * 3f)))
                        drawLine(
                            color = Color(0xFF7BFFAA),
                            start = Offset(6f, beamY),
                            end = Offset(size.width - 6f, beamY),
                            strokeWidth = 4f,
                        )
                    }
                }
            }

            // Right: Biometric Telemetry
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text("MEDBAY BIO-SCANNER", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFF66FF99))
                Text("ID: $playerName", fontSize = 12.sp, color = TextPrimary)
                Text("HT: 3' 6\"   WT: 92 lb", fontSize = 11.sp, color = TextMuted)
                Text("COLOR: $playerColorHex", fontSize = 11.sp, color = TextMuted)
                Text("BLOOD TYPE: O-", fontSize = 11.sp, color = TextMuted)
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    color = CrewEmerald,
                    trackColor = SpaceDeep,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp)),
                )
            }
        }

        Button(
            onClick = { scanning = true },
            enabled = !scanning,
            colors = ButtonDefaults.buttonColors(containerColor = CrewEmerald, contentColor = SpaceVoid),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("start_scan_button"),
        ) {
            Text(if (scanning) "SCANNING... ${(progress * 100).toInt()}%" else "STEP ON SCANNER", fontWeight = FontWeight.Black)
        }
    }
}

private data class O2Leaf(
    val id: Int,
    var xRatio: Float,
    var yRatio: Float,
    var cleared: Boolean = false,
)

@Composable
private fun CleanO2FilterMiniGame(onSolved: () -> Unit) {
    val leaves = remember {
        mutableStateListOf(
            O2Leaf(0, 0.45f, 0.22f),
            O2Leaf(1, 0.65f, 0.50f),
            O2Leaf(2, 0.80f, 0.28f),
            O2Leaf(3, 0.52f, 0.78f),
            O2Leaf(4, 0.74f, 0.70f),
            O2Leaf(5, 0.86f, 0.46f),
        )
    }
    val remaining = leaves.count { !it.cleared }

    LaunchedEffect(remaining) {
        if (remaining == 0) {
            delay(250L)
            onSolved()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Drag or tap leaves into the left O2 chute ($remaining left):",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
        )
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF14212B))
                .border(2.dp, Color(0xFF3A576E), RoundedCornerShape(12.dp)),
        ) {
            val density = LocalDensity.current
            val wPx = with(density) { maxWidth.toPx() }
            val hPx = with(density) { maxHeight.toPx() }

            // Left Vacuum Chute
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(72.dp)
                    .background(Color(0xFF0A1016))
                    .border(2.dp, ElectricCyan.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center,
            ) {
                Text("CHUTE\n←", fontSize = 11.sp, fontWeight = FontWeight.Black, color = ElectricCyan, textAlign = TextAlign.Center)
            }

            // Floating leaves
            leaves.forEachIndexed { idx, leaf ->
                if (!leaf.cleared) {
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (leaf.xRatio * (wPx - 100f)).roundToInt(),
                                    (leaf.yRatio * (hPx - 100f)).roundToInt(),
                                )
                            }
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF8C5320))
                            .border(2.dp, Color(0xFFD99A4E), RoundedCornerShape(14.dp))
                            .pointerInput(leaf.id) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val cur = leaves[idx]
                                    val nx = (cur.xRatio + dragAmount.x / wPx).coerceIn(0f, 0.92f)
                                    val ny = (cur.yRatio + dragAmount.y / hPx).coerceIn(0.05f, 0.88f)
                                    if (nx < 0.22f) {
                                        SoundEffects.playClick()
                                        leaves[idx] = cur.copy(xRatio = nx, yRatio = ny, cleared = true)
                                    } else {
                                        leaves[idx] = cur.copy(xRatio = nx, yRatio = ny)
                                    }
                                }
                            }
                            .clickable {
                                SoundEffects.playClick()
                                leaves[idx] = leaf.copy(cleared = true)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("🍂", fontSize = 20.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AlignEngineMiniGame(onSolved: () -> Unit) {
    var angleDeg by remember { mutableFloatStateOf(-24f) }
    val aligned = abs(angleDeg) <= 4f

    LaunchedEffect(aligned) {
        if (aligned) {
            SoundEffects.playClick()
            delay(280L)
            onSolved()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = if (aligned) "Engine Output Aligned ✓" else "Slide until the engine aligns with the green line (0°):",
            style = MaterialTheme.typography.bodyMedium,
            color = if (aligned) CrewEmerald else TextMuted,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0A141E))
                .border(2.dp, Color(0xFF334E6B), RoundedCornerShape(12.dp)),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cy = size.height / 2f
                drawLine(
                    color = CrewEmerald,
                    start = Offset(16f, cy),
                    end = Offset(size.width - 16f, cy),
                    strokeWidth = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
                )
                rotate(degrees = angleDeg, pivot = Offset(size.width / 2f, cy)) {
                    drawRoundRect(
                        color = Color(0xFF8D4843),
                        topLeft = Offset(size.width / 2f - 58f, cy - 26f),
                        size = Size(116f, 52f),
                        cornerRadius = CornerRadius(12f, 12f),
                    )
                    drawLine(
                        color = AlertGold,
                        start = Offset(size.width / 2f - 62f, cy),
                        end = Offset(size.width / 2f + 62f, cy),
                        strokeWidth = 4f,
                    )
                }
            }
        }
        Slider(
            value = angleDeg,
            onValueChange = { angleDeg = it },
            valueRange = -30f..30f,
            colors = SliderDefaults.colors(
                thumbColor = if (aligned) CrewEmerald else ElectricCyan,
                activeTrackColor = if (aligned) CrewEmerald else ElectricCyan,
            ),
        )
        Text(
            text = "Alignment: ${angleDeg.roundToInt()}° (Target: 0°)",
            fontWeight = FontWeight.Bold,
            color = if (aligned) CrewEmerald else ElectricCyan,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun FuelEnginesMiniGame(onSolved: () -> Unit) {
    var fuelPct by remember { mutableIntStateOf(0) }
    var fueling by remember { mutableStateOf(false) }

    LaunchedEffect(fueling) {
        if (fueling) {
            while (fuelPct < 100 && isActive) {
                delay(70L)
                fuelPct = (fuelPct + 5).coerceAtMost(100)
            }
            if (fuelPct >= 100) {
                delay(200L)
                onSolved()
            }
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .width(120.dp)
                .height(145.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1A222B))
                .border(3.dp, Color(0xFFB71C1C), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(fuelPct / 100f)
                    .background(Color(0xFFE5A93B)),
            )
            Text(
                text = "$fuelPct%",
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                color = Color.White,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        Button(
            onClick = { fueling = true },
            enabled = !fueling && fuelPct < 100,
            colors = ButtonDefaults.buttonColors(containerColor = CrewEmerald, contentColor = SpaceVoid),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("fuel_hold_button"),
        ) {
            Text(if (fuelPct >= 100) "TANK FULL ✓" else if (fueling) "PUMPING FUEL..." else "FILL FUEL CANISTER")
        }
    }
}

@Composable
private fun ChartCourseMiniGame(onSolved: () -> Unit) {
    val waypoints = remember {
        listOf(
            Offset(0.14f, 0.72f),
            Offset(0.38f, 0.30f),
            Offset(0.64f, 0.65f),
            Offset(0.88f, 0.25f),
        )
    }
    var currentIdx by remember { mutableIntStateOf(0) }
    var shipPos by remember { mutableStateOf(waypoints[0]) }

    LaunchedEffect(currentIdx) {
        if (currentIdx >= waypoints.size - 1) {
            delay(250L)
            onSolved()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Drag the spaceship along the dotted star waypoints (${currentIdx + 1}/${waypoints.size}):",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF06101C))
                .border(2.dp, Color(0xFF2B4C70), RoundedCornerShape(12.dp)),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(currentIdx) {
                        detectDragGestures { change, dragAmount ->
                            if (currentIdx >= waypoints.size - 1) return@detectDragGestures
                            change.consume()
                            val nx = (shipPos.x + dragAmount.x / size.width).coerceIn(0.06f, 0.94f)
                            val ny = (shipPos.y + dragAmount.y / size.height).coerceIn(0.10f, 0.90f)
                            shipPos = Offset(nx, ny)
                            val nextTarget = waypoints[currentIdx + 1]
                            if (hypot((nx - nextTarget.x).toDouble(), (ny - nextTarget.y).toDouble()) < 0.09) {
                                SoundEffects.playClick()
                                currentIdx++
                            }
                        }
                    },
            ) {
                for (i in 0 until waypoints.size - 1) {
                    val a = Offset(waypoints[i].x * size.width, waypoints[i].y * size.height)
                    val b = Offset(waypoints[i + 1].x * size.width, waypoints[i + 1].y * size.height)
                    drawLine(
                        color = if (i < currentIdx) CrewEmerald else ElectricCyan.copy(alpha = 0.5f),
                        start = a,
                        end = b,
                        strokeWidth = 4f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
                    )
                }
                waypoints.forEachIndexed { idx, wp ->
                    val c = Offset(wp.x * size.width, wp.y * size.height)
                    drawCircle(
                        color = if (idx <= currentIdx) CrewEmerald else AlertGold,
                        radius = 12f,
                        center = c,
                    )
                }
                // Mini Skeld ship marker
                val sc = Offset(shipPos.x * size.width, shipPos.y * size.height)
                val ship = Path().apply {
                    moveTo(sc.x + 18f, sc.y)
                    lineTo(sc.x - 14f, sc.y - 12f)
                    lineTo(sc.x - 8f, sc.y)
                    lineTo(sc.x - 14f, sc.y + 12f)
                    close()
                }
                drawPath(ship, Color.White)
                drawPath(ship, ElectricCyan, style = Stroke(2.5f))
            }
        }
    }
}
