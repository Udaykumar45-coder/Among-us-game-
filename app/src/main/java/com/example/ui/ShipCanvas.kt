package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.data.HatType
import com.example.data.PetType
import com.example.data.PlayerRole
import com.example.data.ReportedBody
import com.example.data.RoomPhase
import com.example.data.RoomPlayer
import com.example.data.ShipMap
import com.example.ui.theme.CrewEmerald
import com.example.ui.theme.ImpostorCrimson
import com.example.ui.theme.SpaceVoid
import com.example.ui.theme.parseHexColor
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

@Composable
fun ShipCanvas(
    players: List<RoomPlayer>,
    bodies: List<ReportedBody>,
    currentUserId: String,
    phase: RoomPhase,
    sabotage: String,
    visualTaskEffects: Map<String, String> = emptyMap(),
    ventFlashPos: Pair<Float, Float>? = null,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val infiniteTransition = rememberInfiniteTransition(label = "skeldPulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulsePhase",
    )

    val me = players.firstOrNull { it.id == currentUserId }
    var camX by remember { mutableFloatStateOf(me?.posX ?: 1140f) }
    var camY by remember { mutableFloatStateOf(me?.posY ?: 295f) }

    LaunchedEffect(me?.posX, me?.posY) {
        if (me != null) {
            camX += (me.posX - camX) * 0.35f
            camY += (me.posY - camY) * 0.35f
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(SpaceVoid),
    ) {
        val baseDim = min(size.width, size.height)
        val zoom = (baseDim / 480f).coerceIn(0.78f, 1.40f)
        val viewW = size.width / zoom
        val viewH = size.height / zoom

        drawRect(color = Color(0xFF030509), size = size)

        withTransform({
            scale(scaleX = zoom, scaleY = zoom, pivot = Offset.Zero)
            translate(left = viewW / 2f - camX, top = viewH / 2f - camY)
        }) {
            drawSkeldMapProps(me, pulse, ventFlashPos, textMeasurer)
            bodies.forEach { drawDeadBody(it) }
            drawVisualTaskWorldAnimations(visualTaskEffects, pulse)

            // Depth-sort players vertically so lower characters overlap naturally
            players.sortedBy { it.posY }.forEach { p ->
                drawCrewmate(
                    player = p,
                    viewerIsImpostor = me?.playerRole == PlayerRole.IMPOSTOR,
                    pulsePhase = pulse,
                    isScanning = visualTaskEffects[p.id] == "SCAN",
                    textMeasurer = textMeasurer,
                )
            }

            // 2D Raycasted Visibility Shadow Cone (matches crisp shadow cone in screenshots)
            if (me != null && me.alive && phase == RoomPhase.PLAYING) {
                val visionDist = if (sabotage.equals("lights", ignoreCase = true) && me.playerRole != PlayerRole.IMPOSTOR) {
                    148f
                } else {
                    375f
                }
                val poly = ShipMap.castVisionPolygon(me.posX, me.posY, visionDist, rays = 140)
                if (poly.isNotEmpty()) {
                    val shadowPath = Path().apply {
                        fillType = PathFillType.EvenOdd
                        addRect(
                            Rect(
                                left = camX - viewW,
                                top = camY - viewH,
                                right = camX + viewW,
                                bottom = camY + viewH,
                            )
                        )
                        moveTo(poly[0].x, poly[0].y)
                        for (i in 1 until poly.size) {
                            lineTo(poly[i].x, poly[i].y)
                        }
                        close()
                    }
                    drawPath(path = shadowPath, color = Color(0xBD04060A))
                }
            }
        }

        if (sabotage.equals("reactor", ignoreCase = true) || sabotage.equals("o2", ignoreCase = true)) {
            val alpha = 0.14f + sin(pulse * 2f) * 0.10f
            drawRect(color = Color(0xFFDC1414).copy(alpha = alpha.coerceIn(0.02f, 0.30f)), size = size)
        }
    }
}

private fun DrawScope.drawVisualTaskWorldAnimations(
    visualTaskEffects: Map<String, String>,
    pulsePhase: Float,
) {
    if (visualTaskEffects.values.any { it == "ASTEROIDS" }) {
        val beamProgress = (pulsePhase / (2f * PI.toFloat()))
        val muzzleTop = Offset(1808f, 225f)
        val muzzleBot = Offset(1808f, 325f)
        val target = Offset(1960f + beamProgress * 180f, 275f - sin(pulsePhase * 3f) * 40f)
        drawCircle(color = CrewEmerald.copy(alpha = 0.7f), radius = 10f, center = muzzleTop)
        drawCircle(color = CrewEmerald.copy(alpha = 0.7f), radius = 10f, center = muzzleBot)
        drawLine(color = Color(0xFF8CFF66), start = muzzleTop, end = target, strokeWidth = 4.5f, cap = StrokeCap.Round)
        drawLine(color = Color(0xFF8CFF66), start = muzzleBot, end = target, strokeWidth = 4.5f, cap = StrokeCap.Round)
    }

    if (visualTaskEffects.values.any { it == "SCAN" }) {
        drawCircle(
            color = CrewEmerald.copy(alpha = 0.35f + sin(pulsePhase * 3f) * 0.15f),
            radius = 32f,
            center = Offset(755f, 475f),
        )
    }
}

private fun DrawScope.drawDeadBody(b: ReportedBody) {
    val bx = b.x.toFloat()
    val by = b.y.toFloat()
    val suit = parseHexColor(b.colorHex)
    val outline = Color(0xFF0A0D12)

    // Crimson blood pool beneath fallen body
    drawOval(color = Color(0x999B1111), topLeft = Offset(bx - 20f, by - 4f), size = Size(40f, 24f))
    // Fallen lower half torso
    drawOval(color = suit, topLeft = Offset(bx - 16f, by - 4f), size = Size(32f, 20f))
    drawOval(color = outline, topLeft = Offset(bx - 16f, by - 4f), size = Size(32f, 20f), style = Stroke(width = 3.2f))
    // Sliced crimson meat cross-section
    drawOval(color = Color(0xFFC62828), topLeft = Offset(bx - 11f, by - 2f), size = Size(20f, 11f))
    // Classic protruding white bone + twin bone knobs
    drawRoundRect(
        color = Color(0xFFF7F7F7),
        topLeft = Offset(bx - 3.5f, by - 14f),
        size = Size(7f, 16f),
        cornerRadius = CornerRadius(3.5f, 3.5f),
    )
    drawCircle(color = Color(0xFFF7F7F7), radius = 4f, center = Offset(bx - 3f, by - 13f))
    drawCircle(color = Color(0xFFF7F7F7), radius = 4f, center = Offset(bx + 3f, by - 13f))
    drawRoundRect(
        color = outline,
        topLeft = Offset(bx - 3.5f, by - 14f),
        size = Size(7f, 16f),
        cornerRadius = CornerRadius(3.5f, 3.5f),
        style = Stroke(width = 2.2f),
    )
}

private fun DrawScope.drawCrewmate(
    player: RoomPlayer,
    viewerIsImpostor: Boolean,
    pulsePhase: Float,
    isScanning: Boolean,
    textMeasurer: TextMeasurer,
) {
    if (player.venting) return
    val alpha = if (player.alive) 1f else 0.44f
    val suit = parseHexColor(player.colorHex).copy(alpha = alpha)
    val outline = Color(0xFF0C1016).copy(alpha = alpha)

    // Pet following behind player
    if (player.pet != PetType.NONE && player.alive) {
        when (player.pet) {
            PetType.ALIEN -> {
                drawOval(color = Color(0xFF3FE04B), topLeft = Offset(player.petX - 8f, player.petY - 10f), size = Size(16f, 20f))
                drawOval(color = Color(0xFF0D260F), topLeft = Offset(player.petX - 8f, player.petY - 10f), size = Size(16f, 20f), style = Stroke(width = 2.5f))
                drawCircle(color = Color.White, radius = 3.5f, center = Offset(player.petX, player.petY - 3f))
                drawCircle(color = Color.Black, radius = 1.5f, center = Offset(player.petX, player.petY - 3f))
            }
            PetType.MINI -> {
                drawRoundRect(color = suit, topLeft = Offset(player.petX - 7f, player.petY - 9f), size = Size(14f, 17f), cornerRadius = CornerRadius(6f, 6f))
                drawRoundRect(color = Color.Black, topLeft = Offset(player.petX - 7f, player.petY - 9f), size = Size(14f, 17f), cornerRadius = CornerRadius(6f, 6f), style = Stroke(width = 2.5f))
                drawOval(color = Color(0xFF9BE8F5), topLeft = Offset(player.petX - 2f, player.petY - 6f), size = Size(10f, 6f))
            }
            PetType.NONE -> Unit
        }
    }

    val ghostBob = if (!player.alive) sin(pulsePhase * 2f) * 5f else 0f
    val bounce = if (player.walkPhase > 0f && player.alive) abs(sin(player.walkPhase)) * 3.8f else 0f
    val px = player.posX
    val py = player.posY - bounce - ghostBob

    drawOval(
        color = Color.Black.copy(alpha = 0.35f * alpha),
        topLeft = Offset(px - 16f, player.posY + 15f),
        size = Size(32f, 12f),
    )

    withTransform({
        translate(left = px, top = py)
        scale(scaleX = player.dir.toFloat(), scaleY = 1f, pivot = Offset.Zero)
    }) {
        // Backpack
        drawRoundRect(color = suit, topLeft = Offset(-20f, -8f), size = Size(10f, 22f), cornerRadius = CornerRadius(5f, 5f))
        drawRoundRect(color = outline, topLeft = Offset(-20f, -8f), size = Size(10f, 22f), cornerRadius = CornerRadius(5f, 5f), style = Stroke(width = 3.5f))

        if (player.alive) {
            val stride = if (player.walkPhase > 0f) sin(player.walkPhase) * 6.5f else 0f
            drawRoundRect(color = suit, topLeft = Offset(-12f + stride, 10f), size = Size(9f, 12f), cornerRadius = CornerRadius(4f, 4f))
            drawRoundRect(color = outline, topLeft = Offset(-12f + stride, 10f), size = Size(9f, 12f), cornerRadius = CornerRadius(4f, 4f), style = Stroke(3.5f))
            drawRoundRect(color = suit, topLeft = Offset(2f - stride, 10f), size = Size(9f, 12f), cornerRadius = CornerRadius(4f, 4f))
            drawRoundRect(color = outline, topLeft = Offset(2f - stride, 10f), size = Size(9f, 12f), cornerRadius = CornerRadius(4f, 4f), style = Stroke(3.5f))
        } else {
            val tail = Path().apply {
                moveTo(-13f, 8f)
                lineTo(-10f, 20f)
                lineTo(-2f, 14f)
                lineTo(6f, 21f)
                lineTo(13f, 8f)
                close()
            }
            drawPath(tail, suit)
        }

        // Body
        drawRoundRect(color = suit, topLeft = Offset(-14f, -18f), size = Size(28f, 32f), cornerRadius = CornerRadius(13f, 13f))
        drawRoundRect(color = outline, topLeft = Offset(-14f, -18f), size = Size(28f, 32f), cornerRadius = CornerRadius(13f, 13f), style = Stroke(3.5f))

        // Visor + glint
        drawOval(color = Color(0xFF89E3F5).copy(alpha = alpha), topLeft = Offset(-5f, -13.5f), size = Size(22f, 15f))
        drawOval(color = outline, topLeft = Offset(-5f, -13.5f), size = Size(22f, 15f), style = Stroke(3f))
        drawOval(color = Color.White.copy(alpha = 0.72f * alpha), topLeft = Offset(4.5f, -10.5f), size = Size(9f, 4f))

        // Hats
        when (player.hat) {
            HatType.EARS -> {
                val leftEar = Path().apply {
                    moveTo(-10f, -16f)
                    lineTo(-14f, -29f)
                    lineTo(-2f, -18f)
                    close()
                }
                val rightEar = Path().apply {
                    moveTo(2f, -18f)
                    lineTo(10f, -29f)
                    lineTo(12f, -16f)
                    close()
                }
                drawPath(leftEar, Color(0xFF4E342E).copy(alpha = alpha))
                drawPath(leftEar, outline, style = Stroke(2.5f))
                drawPath(rightEar, Color(0xFF4E342E).copy(alpha = alpha))
                drawPath(rightEar, outline, style = Stroke(2.5f))
            }
            HatType.CROWN -> {
                val crown = Path().apply {
                    moveTo(-10f, -17f)
                    lineTo(-12f, -28f)
                    lineTo(-4f, -22f)
                    lineTo(0f, -30f)
                    lineTo(5f, -22f)
                    lineTo(12f, -28f)
                    lineTo(10f, -17f)
                    close()
                }
                drawPath(crown, Color(0xFFFFD54F).copy(alpha = alpha))
                drawPath(crown, outline, style = Stroke(2.5f))
            }
            HatType.LEAF -> {
                drawLine(Color(0xFF2E7D32).copy(alpha = alpha), Offset(0f, -18f), Offset(0f, -27f), strokeWidth = 3f)
                drawOval(color = Color(0xFF66BB6A).copy(alpha = alpha), topLeft = Offset(-1f, -31f), size = Size(14f, 8f))
            }
            HatType.CAP -> {
                drawRoundRect(color = Color(0xFF1E88E5).copy(alpha = alpha), topLeft = Offset(-12f, -24f), size = Size(24f, 9f), cornerRadius = CornerRadius(4f, 4f))
                drawRoundRect(color = outline, topLeft = Offset(-12f, -24f), size = Size(24f, 9f), cornerRadius = CornerRadius(4f, 4f), style = Stroke(2.5f))
                drawRect(color = Color(0xFF1E88E5).copy(alpha = alpha), topLeft = Offset(6f, -19f), size = Size(12f, 4f))
            }
            HatType.NONE -> Unit
        }
    }

    if (isScanning && player.alive) {
        val sweepY = py + sin(pulsePhase * 4f) * 20f
        drawOval(color = Color(0xFF4BFF84), topLeft = Offset(px - 22f, sweepY - 5f), size = Size(44f, 10f), style = Stroke(width = 3f))
        drawOval(color = Color(0x404BFF84), topLeft = Offset(px - 20f, sweepY - 4f), size = Size(40f, 8f))
    }

    val nameColor = if (viewerIsImpostor && player.playerRole == PlayerRole.IMPOSTOR) {
        ImpostorCrimson
    } else {
        Color.White
    }
    val nameLayout = textMeasurer.measure(
        text = player.name,
        style = TextStyle(color = nameColor, fontSize = 12.sp, fontWeight = FontWeight.Bold),
    )
    drawText(
        textLayoutResult = nameLayout,
        topLeft = Offset(px - nameLayout.size.width / 2f, py - 46f),
    )
}
