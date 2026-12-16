package com.example.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.data.ObstacleType
import com.example.data.RoomPlayer
import com.example.data.ShipMap
import com.example.data.SkeldRoom
import com.example.ui.theme.AlertGold
import com.example.ui.theme.ImpostorCrimson
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun polygonToPath(pts: List<Offset>): Path = Path().apply {
    if (pts.isEmpty()) return@apply
    moveTo(pts[0].x, pts[0].y)
    for (i in 1 until pts.size) {
        lineTo(pts[i].x, pts[i].y)
    }
    close()
}

internal fun DrawScope.drawSkeldMapProps(
    me: RoomPlayer?,
    pulsePhase: Float,
    ventFlashPos: Pair<Float, Float>?,
    textMeasurer: TextMeasurer,
) {
    // 0. Outer Ship Hull Silhouette (matches the steel-slate hull visible around rooms in screenshots)
    val hullPad = 52f
    ShipMap.rooms.forEach { r ->
        val expanded = r.polygon.map { p ->
            val cx = r.x + r.w / 2f
            val cy = r.y + r.h / 2f
            val dx = p.x - cx
            val dy = p.y - cy
            val len = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(1f)
            Offset(p.x + (dx / len) * hullPad, p.y + (dy / len) * hullPad)
        }
        val hp = polygonToPath(expanded)
        drawPath(hp, Color(0xFF3E4A52))
        drawPath(hp, Color(0xFF171E24), style = Stroke(width = 6f))
    }
    ShipMap.halls.forEach { h ->
        drawRect(
            color = Color(0xFF3E4A52),
            topLeft = Offset(h.x - 36f, h.y - 36f),
            size = Size(h.w + 72f, h.h + 72f),
        )
    }

    // 1. Hallway ribbed metal floors & walls
    ShipMap.halls.forEach { h ->
        drawRect(
            color = Color(0xFF536370),
            topLeft = Offset(h.x, h.y),
            size = Size(h.w, h.h),
        )
        drawRect(
            color = Color(0xFF0E1318),
            topLeft = Offset(h.x, h.y),
            size = Size(h.w, h.h),
            style = Stroke(width = 10f),
        )
    }

    // 2. Polygonal Rooms with clipped custom floors matching reference screenshots
    ShipMap.rooms.forEach { r ->
        val roomPath = polygonToPath(r.polygon)
        clipPath(roomPath) {
            drawRect(
                color = r.floorColor,
                topLeft = Offset(r.x, r.y),
                size = Size(r.w, r.h),
            )
            when (r.name) {
                "Cafeteria" -> drawCafeteriaDiagonalTiles(r)
                "Storage" -> drawStorageYellowGrid(r)
                "Admin" -> drawAdminMauveFloor(r)
                else -> drawSquareRoomTiles(r)
            }
            // Top bulkhead accent stripe matching reference rooms
            drawRect(
                color = Color(0xFF28343E),
                topLeft = Offset(r.x, r.y),
                size = Size(r.w, 26f),
            )
            drawLine(
                color = Color(0xFF141B22),
                start = Offset(r.x, r.y + 26f),
                end = Offset(r.x + r.w, r.y + 26f),
                strokeWidth = 3f,
            )
        }
        drawPath(roomPath, Color(0xFF0E1318), style = Stroke(width = 11f))
        drawRoomDetailDecor(r, pulsePhase, textMeasurer)
    }

    // 3. Carve Hallway Ribbed Steel Plates & Painted Wall Labels
    ShipMap.halls.forEach { h ->
        drawRect(
            color = Color(0xFF72818E),
            topLeft = Offset(h.x + 2f, h.y + 2f),
            size = Size((h.w - 4f).coerceAtLeast(0f), (h.h - 4f).coerceAtLeast(0f)),
        )
        val isHorizontal = h.w >= h.h
        if (isHorizontal) {
            // Top blue bulkhead wall band inside horizontal corridor
            drawRect(color = Color(0xFF4B6675), topLeft = Offset(h.x + 2f, h.y + 2f), size = Size(h.w - 4f, 18f))
            drawLine(Color(0xFF263640), Offset(h.x, h.y + 20f), Offset(h.x + h.w, h.y + 20f), 2.5f)
            var gx = h.x + 24f
            while (gx < h.x + h.w - 8f) {
                drawLine(Color(0xFF566470), Offset(gx, h.y + 22f), Offset(gx, h.y + h.h - 4f), 2.5f)
                drawLine(Color(0xFF8C9BA8), Offset(gx + 3f, h.y + 24f), Offset(gx + 3f, h.y + h.h - 6f), 1.5f)
                gx += 42f
            }
        } else {
            var gy = h.y + 24f
            while (gy < h.y + h.h - 8f) {
                drawLine(Color(0xFF566470), Offset(h.x + 4f, gy), Offset(h.x + h.w - 4f, gy), 2.5f)
                drawLine(Color(0xFF8C9BA8), Offset(h.x + 6f, gy + 3f), Offset(h.x + h.w - 6f, gy + 3f), 1.5f)
                gy += 42f
            }
        }
        // Wall stencil label (ENGINE, NAVIGATION, ELECTRICAL, STORAGE)
        h.label?.let { txt ->
            drawLine(
                color = h.labelColor.copy(alpha = 0.75f),
                start = Offset(h.x + 12f, h.y + 14f),
                end = Offset(h.x + h.w - 12f, h.y + 14f),
                strokeWidth = 2f,
            )
            val lbl = textMeasurer.measure(
                text = txt,
                style = TextStyle(color = h.labelColor, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp),
            )
            drawText(
                textLayoutResult = lbl,
                topLeft = Offset(h.x + h.w / 2f - lbl.size.width / 2f, h.y + 4f),
            )
        }
    }

    // 4. Electrical Snaking Wire Bundles & Top Breaker Cabinets
    drawElectricalDecor()

    // 5. Security Cameras Console & Hallway Blinking Cameras
    drawRoundRect(
        color = Color(0xFF1D3549),
        topLeft = Offset(ShipMap.SECURITY_CAMS_CONSOLE.x - 24f, ShipMap.SECURITY_CAMS_CONSOLE.y - 18f),
        size = Size(48f, 36f),
        cornerRadius = CornerRadius(6f, 6f),
    )
    drawRect(
        color = Color(0xFF5DE3E8),
        topLeft = Offset(ShipMap.SECURITY_CAMS_CONSOLE.x - 18f, ShipMap.SECURITY_CAMS_CONSOLE.y - 12f),
        size = Size(36f, 20f),
    )
    val camBlink = sin(pulsePhase * 3f) > 0f
    ShipMap.securityCams.forEach { cam ->
        drawCircle(color = Color(0xFF202A34), radius = 7f, center = Offset(cam.centerX, cam.centerY - 35f))
        drawCircle(
            color = if (camBlink) ImpostorCrimson else Color(0xFF5A1616),
            radius = 3.5f,
            center = Offset(cam.centerX, cam.centerY - 35f),
        )
    }

    // 6. Obstacles (Cafeteria Benches+Emergency, Engines, Crates, Admin Table, Reactor)
    ShipMap.obstacles.forEach { o ->
        when (o.type) {
            ObstacleType.TABLE -> drawCafeteriaRoundTable(Offset(o.x + o.w / 2f, o.y + o.h / 2f), o.w * 0.56f, isCenter = false, textMeasurer)
            ObstacleType.CAF_CENTER -> drawCafeteriaRoundTable(Offset(o.x + o.w / 2f, o.y + o.h / 2f), 46f, isCenter = true, textMeasurer)
            ObstacleType.ENGINE -> drawEngineCoreProp(o.x, o.y, o.w, o.h)
            ObstacleType.CRATES -> drawStorageCratesProp(o.x, o.y, o.w, o.h)
            ObstacleType.ADMIN_TABLE -> drawAdminTableProp(o.x, o.y, o.w, o.h)
            ObstacleType.REACTOR -> drawReactorCoreProp(o.x, o.y, o.w, o.h, pulsePhase)
        }
    }

    // 7. Red-outlined Vent Hatches (matching screenshots!)
    ShipMap.vents.forEach { v ->
        val isFlashing = ventFlashPos != null && ShipMap.distance(v.x, v.y, ventFlashPos.first, ventFlashPos.second) < 25f
        drawRoundRect(
            color = if (isFlashing) Color(0xFFD6E2EC) else Color(0xFF83909C),
            topLeft = Offset(v.x - 18f, v.y - 13f),
            size = Size(36f, 26f),
            cornerRadius = CornerRadius(6f, 6f),
        )
        drawRoundRect(
            color = if (isFlashing) AlertGold else Color(0xFFC92A2A),
            topLeft = Offset(v.x - 18f, v.y - 13f),
            size = Size(36f, 26f),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = 3.2f),
        )
        drawRoundRect(
            color = Color(0xFF1F262D),
            topLeft = Offset(v.x - 14f, v.y - 9f),
            size = Size(28f, 18f),
            cornerRadius = CornerRadius(3f, 3f),
            style = Stroke(width = 2f),
        )
        for (slot in -6..6 step 4) {
            drawLine(
                color = Color(0xFF283038),
                start = Offset(v.x - 11f, v.y + slot),
                end = Offset(v.x + 11f, v.y + slot),
                strokeWidth = 2.2f,
            )
        }
    }

    // 8. Highlighted Task Stations for Crewmates
    val assigned = me?.tasks ?: emptyList()
    val done = me?.doneTasks ?: emptyList()
    val pulseAlpha = 0.55f + sin(pulsePhase * 2f) * 0.35f
    ShipMap.stations.filter { it.id in assigned && it.id !in done }.forEach { t ->
        drawCircle(
            color = AlertGold.copy(alpha = pulseAlpha.coerceIn(0.2f, 0.95f)),
            radius = 19f,
            center = Offset(t.x, t.y),
            style = Stroke(width = 3.2f),
        )
        val exc = textMeasurer.measure(
            text = "!",
            style = TextStyle(color = AlertGold, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold),
        )
        drawText(
            textLayoutResult = exc,
            topLeft = Offset(t.x - exc.size.width / 2f, t.y - exc.size.height / 2f),
        )
    }
}

private fun DrawScope.drawCafeteriaDiagonalTiles(r: SkeldRoom) {
    val step = 36f
    val maxSpan = r.w + r.h
    var d = -r.h
    var idx = 0
    while (d < maxSpan) {
        if (idx % 2 == 0) {
            // Diagonal strip approximation via thick rotated lines for crisp diamond pattern
            drawLine(
                color = r.tileColor.copy(alpha = 0.55f),
                start = Offset(r.x + d, r.y),
                end = Offset(r.x + d + r.h, r.y + r.h),
                strokeWidth = step * 0.68f,
            )
        }
        drawLine(
            color = r.tileColor.copy(alpha = 0.45f),
            start = Offset(r.x + d, r.y + r.h),
            end = Offset(r.x + d + r.h, r.y),
            strokeWidth = 2f,
        )
        d += step
        idx++
    }
}

private fun DrawScope.drawStorageYellowGrid(r: SkeldRoom) {
    val step = 52f
    var tx = r.x + step
    while (tx < r.x + r.w) {
        drawLine(r.tileColor, Offset(tx, r.y), Offset(tx, r.y + r.h), strokeWidth = 3f)
        tx += step
    }
    var ty = r.y + step
    while (ty < r.y + r.h) {
        drawLine(r.tileColor, Offset(r.x, ty), Offset(r.x + r.w, ty), strokeWidth = 3f)
        ty += step
    }
}

private fun DrawScope.drawAdminMauveFloor(r: SkeldRoom) {
    drawSquareRoomTiles(r)
    // Octagonal inlaid mat under the Admin Map Table
    val cx = 1452f
    val cy = 762f
    val matPath = polygonToPath(
        listOf(
            Offset(cx - 88f, cy - 62f),
            Offset(cx + 88f, cy - 62f),
            Offset(cx + 108f, cy - 42f),
            Offset(cx + 108f, cy + 42f),
            Offset(cx + 88f, cy + 62f),
            Offset(cx - 88f, cy + 62f),
            Offset(cx - 108f, cy + 42f),
            Offset(cx - 108f, cy - 42f),
        )
    )
    drawPath(matPath, Color(0xFF7D4B5A))
    drawPath(matPath, Color(0xFF4D2B36), style = Stroke(width = 3f))
}

private fun DrawScope.drawSquareRoomTiles(r: SkeldRoom) {
    val step = 44f
    var tx = r.x + step
    while (tx < r.x + r.w) {
        drawLine(r.tileColor, Offset(tx, r.y), Offset(tx, r.y + r.h), strokeWidth = 2f)
        tx += step
    }
    var ty = r.y + step
    while (ty < r.y + r.h) {
        drawLine(r.tileColor, Offset(r.x, ty), Offset(r.x + r.w, ty), strokeWidth = 2f)
        ty += step
    }
}

private fun DrawScope.drawRoomDetailDecor(r: SkeldRoom, pulsePhase: Float, textMeasurer: TextMeasurer) {
    when (r.name) {
        "Cafeteria" -> {
            // Maroon wall trim on top-right edge + WiFi icon
            drawLine(Color(0xFF9E3A4D), Offset(1285f, 134f), Offset(1346f, 195f), strokeWidth = 10f)
            drawWifiBox(Offset(1312f, 152f))
        }
        "Weapons" -> {
            // Maroon pipes & red safety railing
            drawRoundRect(Color(0xFF6B2336), Offset(1590f, 185f), Size(32f, 75f), CornerRadius(12f, 12f))
            drawRoundRect(Color(0xFF1C1014), Offset(1590f, 185f), Size(32f, 75f), CornerRadius(12f, 12f), style = Stroke(3f))
            drawLine(Color(0xFFB52B2B), Offset(1590f, 340f), Offset(1648f, 340f), strokeWidth = 4f)
            drawLine(Color(0xFFB52B2B), Offset(1648f, 340f), Offset(1648f, 375f), strokeWidth = 4f)
            // Circular Weapons Gunner Dais + Swivel Chair + Green Holographic Reticle
            val c = Offset(1715f, 270f)
            drawCircle(Color(0xFF6D7A84), radius = 38f, center = c)
            drawCircle(Color(0xFF1A2229), radius = 38f, center = c, style = Stroke(3.5f))
            drawCircle(Color(0xFF8C9AA6), radius = 26f, center = c, style = Stroke(2f))
            // Red corner cushions on dais
            for (ang in listOf(35f, 145f, 215f, 325f)) {
                val rad = ang * (PI / 180.0)
                drawCircle(
                    color = Color(0xFFB82A34),
                    radius = 7f,
                    center = Offset(c.x + cos(rad).toFloat() * 34f, c.y + sin(rad).toFloat() * 34f),
                )
            }
            // Blue swivel seat
            drawRoundRect(Color(0xFF284366), Offset(c.x - 14f, c.y - 16f), Size(28f, 30f), CornerRadius(8f, 8f))
            drawRoundRect(Color(0xFF0E1824), Offset(c.x - 14f, c.y - 16f), Size(28f, 30f), CornerRadius(8f, 8f), style = Stroke(2.5f))
            // Translucent holographic green crosshair HUD
            drawRect(Color(0x554BFF84), Offset(c.x + 8f, c.y - 36f), Size(36f, 28f))
            drawRect(Color(0xFF66FF99), Offset(c.x + 8f, c.y - 36f), Size(36f, 28f), style = Stroke(1.8f))
            drawCircle(Color(0xFF66FF99), radius = 5f, center = Offset(c.x + 26f, c.y - 22f), style = Stroke(1.5f))
        }
        "Admin" -> {
            // 3 Top glowing green monitors + WiFi + O2 keypad corner
            drawWifiBox(Offset(1332f, 666f))
            for (i in 0..2) {
                val mx = 1368f + i * 52f
                drawRect(Color(0xFF2C3942), Offset(mx, 660f), Size(42f, 30f))
                drawRect(Color(0xFF10161C), Offset(mx, 660f), Size(42f, 30f), style = Stroke(2.5f))
                drawRect(Color(0xFF4BE08A), Offset(mx + 5f, 665f), Size(32f, 16f))
            }
            // Top-right O2 badge
            val o2Lbl = textMeasurer.measure("O2", TextStyle(color = Color(0xFFB5C7D4), fontSize = 9.sp, fontWeight = FontWeight.Black))
            drawRect(Color(0xFF34414B), Offset(1532f, 660f), Size(32f, 36f))
            drawText(o2Lbl, topLeft = Offset(1538f, 664f))
        }
        "O2" -> {
            // Glass plant tank on top wall + 3 O2 canisters
            drawRect(Color(0xFF263830), Offset(1522f, 470f), Size(92f, 30f))
            drawRect(Color(0xFF5DC4A6).copy(alpha = 0.45f), Offset(1526f, 474f), Size(84f, 22f))
            drawCircle(Color(0xFF3FA34D), radius = 9f, center = Offset(1552f, 485f))
            drawCircle(Color(0xFF4FC95E), radius = 8f, center = Offset(1572f, 485f))
            drawCircle(Color(0xFF398C44), radius = 9f, center = Offset(1590f, 485f))
        }
        "Navigation" -> {
            // Starry front viewport glass + 2 pilot seats + glowing blue helm console
            val glass = Path().apply {
                moveTo(2125f, 456f)
                lineTo(2214f, 535f)
                lineTo(2214f, 635f)
                lineTo(2125f, 714f)
                lineTo(2106f, 704f)
                lineTo(2192f, 630f)
                lineTo(2192f, 540f)
                lineTo(2106f, 466f)
                close()
            }
            drawPath(glass, Color(0xFF15344E))
            drawPath(glass, Color(0xFF54C8F2), style = Stroke(3f))
            // Pilot seats
            drawRoundRect(Color(0xFF29313B), Offset(2065f, 480f), Size(32f, 28f), CornerRadius(6f, 6f))
            drawRoundRect(Color(0xFF29313B), Offset(2065f, 662f), Size(32f, 28f), CornerRadius(6f, 6f))
            // Right Nav Desk
            drawRoundRect(Color(0xFF3C4C5C), Offset(2148f, 548f), Size(38f, 74f), CornerRadius(8f, 8f))
            drawRect(Color(0xFF4EE2FF), Offset(2156f, 558f), Size(20f, 54f))
        }
        "Storage" -> {
            // Extra blue & red fuel barrels in Storage corners matching screenshot
            drawFuelBarrel(Offset(965f, 1185f))
            drawFuelBarrel(Offset(965f, 880f))
            drawFuelBarrel(Offset(1195f, 1085f))
        }
        "MedBay" -> {
            // Glowing emerald Bio-Scan pad & 4 green medical pods along top wall
            val scanCenter = Offset(755f, 475f)
            drawCircle(Color(0xFF1C3538), radius = 30f, center = scanCenter)
            drawCircle(Color(0xFF49E88A).copy(alpha = 0.55f + sin(pulsePhase * 2f) * 0.25f), radius = 24f, center = scanCenter, style = Stroke(3.5f))
            for (i in 0..3) {
                drawRoundRect(Color(0xFF2D4C52), Offset(665f + i * 48f, 382f), Size(32f, 24f), CornerRadius(6f, 6f))
                drawCircle(Color(0xFF4BE08A).copy(alpha = 0.6f), radius = 6f, center = Offset(681f + i * 48f, 394f))
            }
        }
        else -> {
            val lbl = textMeasurer.measure(
                text = r.name.uppercase(),
                style = TextStyle(color = Color.White.copy(alpha = 0.22f), fontSize = 14.sp, fontWeight = FontWeight.Bold),
            )
            drawText(lbl, topLeft = Offset(r.x + r.w / 2f - lbl.size.width / 2f, r.y + 8f))
        }
    }
}

private fun DrawScope.drawWifiBox(topLeft: Offset) {
    drawRect(Color(0xFF263038), topLeft, Size(24f, 22f))
    drawRect(Color(0xFF0E1318), topLeft, Size(24f, 22f), style = Stroke(2f))
    drawCircle(Color(0xFFE53935), radius = 3.5f, center = Offset(topLeft.x + 12f, topLeft.y + 13f))
}

private fun DrawScope.drawFuelBarrel(center: Offset) {
    drawCircle(Color(0xFF3E6C8E), radius = 15f, center = center)
    drawCircle(Color(0xFF16222B), radius = 15f, center = center, style = Stroke(3f))
    drawRect(Color(0xFFC93030), Offset(center.x - 10f, center.y - 3f), Size(20f, 6f))
}

private fun DrawScope.drawElectricalDecor() {
    // Top Breaker Cabinets (Yellow Lightning Cabinet + Grey Fuse Panels)
    drawRect(Color(0xFF60717D), Offset(625f, 698f), Size(54f, 44f))
    drawRect(Color(0xFFE5DC57), Offset(633f, 706f), Size(38f, 28f))
    // Triangle warning bolt
    val tri = Path().apply {
        moveTo(652f, 710f)
        lineTo(663f, 729f)
        lineTo(641f, 729f)
        close()
    }
    drawPath(tri, Color(0xFF212121), style = Stroke(2.2f))

    drawRect(Color(0xFF4D5862), Offset(695f, 698f), Size(56f, 42f))
    drawRect(Color(0xFF2A323A), Offset(762f, 698f), Size(74f, 42f))

    // Thick snaking wire bundles across the Electrical floor (matches Screenshot 204135!)
    val wireSpecs = listOf(
        Triple(Color(0xFFD62828), Offset(745f, 740f), Offset(622f, 825f)),
        Triple(Color(0xFFE0B422), Offset(785f, 740f), Offset(622f, 892f)),
        Triple(Color(0xFF1F6FEB), Offset(805f, 740f), Offset(848f, 855f)),
        Triple(Color(0xFF1B1F24), Offset(765f, 740f), Offset(775f, 925f)),
    )
    wireSpecs.forEach { (col, p0, p1) ->
        val path = Path().apply {
            moveTo(p0.x, p0.y)
            cubicTo(p0.x - 20f, p0.y + 70f, p1.x + 55f, p1.y - 40f, p1.x, p1.y)
        }
        drawPath(path = path, color = Color(0xFF11151A), style = Stroke(width = 7f, cap = StrokeCap.Round))
        drawPath(path = path, color = col, style = Stroke(width = 4f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawCafeteriaRoundTable(
    center: Offset,
    radius: Float,
    isCenter: Boolean,
    textMeasurer: TextMeasurer,
) {
    // 4 curved outer bench arcs (matches Screenshot 204048!)
    val benchStroke = 13f
    val benchRadius = radius + 12f
    val arcAngles = listOf(-32f to 64f, 58f to 64f, 148f to 64f, 238f to 64f)
    arcAngles.forEach { (start, sweep) ->
        drawArc(
            color = Color(0xFF162330),
            startAngle = start,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = Offset(center.x - benchRadius, center.y - benchRadius),
            size = Size(benchRadius * 2f, benchRadius * 2f),
            style = Stroke(width = benchStroke + 5f, cap = StrokeCap.Butt),
        )
        drawArc(
            color = Color(0xFF3E77A6),
            startAngle = start,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = Offset(center.x - benchRadius, center.y - benchRadius),
            size = Size(benchRadius * 2f, benchRadius * 2f),
            style = Stroke(width = benchStroke, cap = StrokeCap.Butt),
        )
    }

    // Blue circular tabletop
    drawCircle(color = Color(0xFF336794), radius = radius, center = center)
    drawCircle(color = Color(0xFF4783B5), radius = radius - 5f, center = center, style = Stroke(2f))
    drawCircle(color = Color(0xFF15222E), radius = radius, center = center, style = Stroke(4f))

    if (isCenter) {
        // Hazard yellow-black Emergency button square
        drawRect(
            color = Color(0xFFD69B24),
            topLeft = Offset(center.x - 16f, center.y - 16f),
            size = Size(32f, 32f),
        )
        drawRect(
            color = Color(0xFF1D1D1D),
            topLeft = Offset(center.x - 16f, center.y - 16f),
            size = Size(32f, 32f),
            style = Stroke(3f),
        )
        drawRoundRect(
            color = Color(0xFFC94A60),
            topLeft = Offset(center.x - 10f, center.y - 10f),
            size = Size(20f, 20f),
            cornerRadius = CornerRadius(4f, 4f),
        )
        drawCircle(
            color = Color(0xFFEC9AA8),
            radius = 6f,
            center = center,
        )
        val lbl = textMeasurer.measure(
            text = "EMERGENCY",
            style = TextStyle(color = Color.White.copy(alpha = 0.85f), fontSize = 6.5.sp, fontWeight = FontWeight.Black),
        )
        drawText(lbl, topLeft = Offset(center.x - lbl.size.width / 2f, center.y + 18f))
    } else {
        // Trays & pizza slices on outer tables
        drawRect(Color(0xFFD6D0C0), Offset(center.x - 16f, center.y - 10f), Size(14f, 10f))
        drawRect(Color(0xFF2B2B2B), Offset(center.x - 16f, center.y - 10f), Size(14f, 10f), style = Stroke(1.5f))
        val pizza = Path().apply {
            moveTo(center.x + 6f, center.y + 2f)
            lineTo(center.x + 17f, center.y + 12f)
            lineTo(center.x + 2f, center.y + 14f)
            close()
        }
        drawPath(pizza, Color(0xFFE5A93B))
        drawPath(pizza, Color(0xFF8C4A1C), style = Stroke(1.5f))
    }
}

private fun DrawScope.drawEngineCoreProp(x: Float, y: Float, w: Float, h: Float) {
    // Huge coral-pink / bronze Engine Core + glowing cyan plasma nozzle + yellow safety rail
    drawRoundRect(
        color = Color(0xFF9C5B56),
        topLeft = Offset(x, y),
        size = Size(w, h),
        cornerRadius = CornerRadius(26f, 26f),
    )
    drawRoundRect(
        color = Color(0xFF7D433F),
        topLeft = Offset(x + 8f, y + 10f),
        size = Size(w - 28f, h - 20f),
        cornerRadius = CornerRadius(18f, 18f),
    )
    drawRoundRect(
        color = Color(0xFF1F1616),
        topLeft = Offset(x, y),
        size = Size(w, h),
        cornerRadius = CornerRadius(26f, 26f),
        style = Stroke(width = 4.5f),
    )
    // Cyan plasma intake grille & glowing nozzle slits
    drawRect(color = Color(0xFF3E4B56), topLeft = Offset(x + 30f, y + h / 2f - 26f), size = Size(42f, 52f))
    drawRect(color = Color(0xFF4BE2FF), topLeft = Offset(x + 26f, y + h / 2f - 22f), size = Size(6f, 44f))
    drawRect(color = Color(0xFF4BE2FF), topLeft = Offset(x + 70f, y + h / 2f - 22f), size = Size(6f, 44f))
    drawOval(
        color = Color(0xFF53E5FF),
        topLeft = Offset(x + w - 28f, y + h / 2f - 48f),
        size = Size(24f, 96f),
    )
    // Yellow safety railing along right and bottom of Engine
    drawRoundRect(
        color = Color(0xFFD9A726),
        topLeft = Offset(x - 6f, y + h - 12f),
        size = Size(w + 18f, 14f),
        cornerRadius = CornerRadius(4f, 4f),
        style = Stroke(width = 3.5f),
    )
    drawLine(
        color = Color(0xFFD9A726),
        start = Offset(x + w + 10f, y + 12f),
        end = Offset(x + w + 10f, y + h),
        strokeWidth = 4f,
    )
}

private fun DrawScope.drawStorageCratesProp(x: Float, y: Float, w: Float, h: Float) {
    // 3D stacked green cargo crates (matches Screenshot 204145!)
    drawRect(color = Color(0xFF537C68), topLeft = Offset(x, y + 20f), size = Size(w, h - 20f))
    drawRect(color = Color(0xFF1C2922), topLeft = Offset(x, y + 20f), size = Size(w, h - 20f), style = Stroke(4f))
    // Upper stacked cube
    drawRect(color = Color(0xFF345446), topLeft = Offset(x + 14f, y), size = Size(48f, 48f))
    drawRect(color = Color(0xFF15201B), topLeft = Offset(x + 14f, y), size = Size(48f, 48f), style = Stroke(3.5f))
    // Lower front cube
    drawRect(color = Color(0xFF426A58), topLeft = Offset(x + 36f, y + h - 42f), size = Size(44f, 42f))
    drawRect(color = Color(0xFF15201B), topLeft = Offset(x + 36f, y + h - 42f), size = Size(44f, 42f), style = Stroke(3.5f))
}

private fun DrawScope.drawAdminTableProp(x: Float, y: Float, w: Float, h: Float) {
    drawRoundRect(color = Color(0xFF5D6C6B), topLeft = Offset(x, y), size = Size(w, h), cornerRadius = CornerRadius(6f, 6f))
    drawRoundRect(color = Color(0xFF192020), topLeft = Offset(x, y), size = Size(w, h), cornerRadius = CornerRadius(6f, 6f), style = Stroke(4f))
    drawRect(color = Color(0xFF1EBD65), topLeft = Offset(x + 16f, y + 11f), size = Size(w - 42f, h - 22f))
    // Subtle green grid inside Admin table screen
    var gx = x + 28f
    while (gx < x + w - 28f) {
        drawLine(Color(0xFF11753D), Offset(gx, y + 11f), Offset(gx, y + h - 11f), 1.5f)
        gx += 14f
    }
    // Card Swipe Reader on right side of Admin table
    drawRect(color = Color(0xFFBAC4C2), topLeft = Offset(x + w - 18f, y + 14f), size = Size(14f, h - 28f))
    drawRect(color = Color(0xFF1D2426), topLeft = Offset(x + w - 18f, y + 14f), size = Size(14f, h - 28f), style = Stroke(2f))
}

private fun DrawScope.drawReactorCoreProp(x: Float, y: Float, w: Float, h: Float, pulsePhase: Float) {
    drawRoundRect(
        color = Color(0xFF3E4E7E),
        topLeft = Offset(x, y),
        size = Size(w, h),
        cornerRadius = CornerRadius(16f, 16f),
    )
    drawRoundRect(
        color = Color(0xFF1B2038),
        topLeft = Offset(x, y),
        size = Size(w, h),
        cornerRadius = CornerRadius(16f, 16f),
        style = Stroke(width = 4f),
    )
    drawCircle(
        color = Color(0xFF6BE2FF).copy(alpha = 0.72f + sin(pulsePhase * 2f) * 0.25f),
        radius = 28f,
        center = Offset(x + w / 2f, y + h / 2f),
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.65f),
        radius = 12f,
        center = Offset(x + w / 2f, y + h / 2f),
    )
}
