package com.example.data

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.sin

enum class TaskMiniGameType {
    WIRES, CARD, ASTEROIDS, SCAN, O2, ENGINE, FUEL, CHART
}

enum class ObstacleType {
    CAF_CENTER, TABLE, ENGINE, CRATES, ADMIN_TABLE, REACTOR
}

data class SkeldRoom(
    val name: String,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val floorColor: Color,
    val tileColor: Color,
    val polygon: List<Offset>,
)

data class SkeldHall(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val label: String? = null,
    val labelColor: Color = Color(0xFFD93838),
)

data class SkeldObstacle(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val type: ObstacleType,
)

data class VentNode(
    val id: Int,
    val group: Int,
    val roomName: String,
    val x: Float,
    val y: Float,
)

data class TaskStation(
    val id: String,
    val title: String,
    val roomName: String,
    val x: Float,
    val y: Float,
    val type: TaskMiniGameType,
)

data class SabotageTarget(
    val kind: String,
    val label: String,
    val symbol: String,
    val x: Float,
    val y: Float,
)

data class SecurityCamFeed(
    val id: String,
    val label: String,
    val centerX: Float,
    val centerY: Float,
    val viewW: Float = 360f,
    val viewH: Float = 240f,
)

data class BotPreset(
    val name: String,
    val colorHex: String,
    val hat: HatType,
    val pet: PetType,
)

private fun chamferedRect(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    tl: Float = 0f,
    tr: Float = 0f,
    br: Float = 0f,
    bl: Float = 0f,
): List<Offset> {
    val pts = mutableListOf<Offset>()
    if (tl > 0f) {
        pts.add(Offset(x, y + tl))
        pts.add(Offset(x + tl, y))
    } else {
        pts.add(Offset(x, y))
    }
    if (tr > 0f) {
        pts.add(Offset(x + w - tr, y))
        pts.add(Offset(x + w, y + tr))
    } else {
        pts.add(Offset(x + w, y))
    }
    if (br > 0f) {
        pts.add(Offset(x + w, y + h - br))
        pts.add(Offset(x + w - br, y + h))
    } else {
        pts.add(Offset(x + w, y + h))
    }
    if (bl > 0f) {
        pts.add(Offset(x + bl, y + h))
        pts.add(Offset(x, y + h - bl))
    } else {
        pts.add(Offset(x, y + h))
    }
    return pts
}

object ShipMap {
    const val WORLD_WIDTH = 2400f
    const val WORLD_HEIGHT = 1460f
    const val CELL = 10f
    const val GRID_W = 240
    const val GRID_H = 146

    const val TASK_RANGE = 80f
    const val EMERGENCY_RANGE = 85f
    const val KILL_RANGE = 95f
    const val REPORT_RANGE = 95f
    const val VENT_RANGE = 65f
    const val MONITOR_RANGE = 85f

    val EMERGENCY_BTN = Offset(1140f, 295f)
    val SECURITY_CAMS_CONSOLE = Offset(520f, 540f)
    val ADMIN_MAP_CONSOLE = Offset(1450f, 815f)

    val securityCams = listOf(
        SecurityCamFeed("cam_west", "WEST HALL", 355f, 625f),
        SecurityCamFeed("cam_med", "MEDBAY HALL", 735f, 310f),
        SecurityCamFeed("cam_admin", "CAF / ADMIN", 1135f, 650f),
        SecurityCamFeed("cam_nav", "NAV HALL", 1750f, 555f),
    )

    val rooms = listOf(
        SkeldRoom(
            name = "Cafeteria",
            x = 920f, y = 120f, w = 440f, h = 350f,
            floorColor = Color(0xFF9C9484),
            tileColor = Color(0xFF8B8373),
            polygon = chamferedRect(920f, 120f, 440f, 350f, tl = 76f, tr = 76f, br = 76f, bl = 76f),
        ),
        SkeldRoom(
            name = "Weapons",
            x = 1580f, y = 170f, w = 220f, h = 210f,
            floorColor = Color(0xFF9D917B),
            tileColor = Color(0xFF8A7F6B),
            polygon = chamferedRect(1580f, 170f, 220f, 210f, tr = 95f, bl = 26f),
        ),
        SkeldRoom(
            name = "O2",
            x = 1470f, y = 460f, w = 190f, h = 160f,
            floorColor = Color(0xFF4F5D46),
            tileColor = Color(0xFF414E39),
            polygon = chamferedRect(1470f, 460f, 190f, 160f, tl = 64f),
        ),
        SkeldRoom(
            name = "Navigation",
            x = 1980f, y = 450f, w = 240f, h = 270f,
            floorColor = Color(0xFF3E4853),
            tileColor = Color(0xFF323A43),
            polygon = listOf(
                Offset(1980f, 450f),
                Offset(2125f, 450f),
                Offset(2220f, 535f),
                Offset(2220f, 635f),
                Offset(2125f, 720f),
                Offset(1980f, 720f),
            ),
        ),
        SkeldRoom(
            name = "Shields",
            x = 1590f, y = 890f, w = 230f, h = 230f,
            floorColor = Color(0xFF625E4C),
            tileColor = Color(0xFF514E3E),
            polygon = chamferedRect(1590f, 890f, 230f, 230f, tl = 46f, br = 88f),
        ),
        SkeldRoom(
            name = "Communications",
            x = 1270f, y = 1120f, w = 230f, h = 170f,
            floorColor = Color(0xFF3A444A),
            tileColor = Color(0xFF2D353A),
            polygon = chamferedRect(1270f, 1120f, 230f, 170f, br = 44f, bl = 44f),
        ),
        SkeldRoom(
            name = "Storage",
            x = 940f, y = 840f, w = 310f, h = 400f,
            floorColor = Color(0xFF52565B),
            tileColor = Color(0xFF98812E),
            polygon = chamferedRect(940f, 840f, 310f, 400f, tl = 42f, bl = 95f),
        ),
        SkeldRoom(
            name = "Admin",
            x = 1320f, y = 650f, w = 260f, h = 200f,
            floorColor = Color(0xFF8C5868),
            tileColor = Color(0xFF764857),
            polygon = chamferedRect(1320f, 650f, 260f, 200f, br = 54f),
        ),
        SkeldRoom(
            name = "Electrical",
            x = 610f, y = 690f, w = 250f, h = 260f,
            floorColor = Color(0xFF5E5742),
            tileColor = Color(0xFF4D4735),
            polygon = chamferedRect(610f, 690f, 250f, 260f, br = 68f),
        ),
        SkeldRoom(
            name = "Lower Engine",
            x = 240f, y = 860f, w = 240f, h = 250f,
            floorColor = Color(0xFF6B6054),
            tileColor = Color(0xFF594F44),
            polygon = chamferedRect(240f, 860f, 240f, 250f, bl = 68f),
        ),
        SkeldRoom(
            name = "Reactor",
            x = 60f, y = 500f, w = 210f, h = 310f,
            floorColor = Color(0xFF46425C),
            tileColor = Color(0xFF39354C),
            polygon = chamferedRect(60f, 500f, 210f, 310f, tl = 58f, bl = 58f),
        ),
        SkeldRoom(
            name = "Upper Engine",
            x = 240f, y = 190f, w = 240f, h = 250f,
            floorColor = Color(0xFF6B6054),
            tileColor = Color(0xFF594F44),
            polygon = chamferedRect(240f, 190f, 240f, 250f, tl = 68f),
        ),
        SkeldRoom(
            name = "Security",
            x = 470f, y = 480f, w = 170f, h = 200f,
            floorColor = Color(0xFF3D4D4A),
            tileColor = Color(0xFF303E3B),
            polygon = chamferedRect(470f, 480f, 170f, 200f, tl = 26f, bl = 26f),
        ),
        SkeldRoom(
            name = "MedBay",
            x = 640f, y = 370f, w = 230f, h = 220f,
            floorColor = Color(0xFF456066),
            tileColor = Color(0xFF364D52),
            polygon = chamferedRect(640f, 370f, 230f, 220f, bl = 56f),
        ),
    )

    val halls = listOf(
        SkeldHall(480f, 250f, 440f, 90f),
        SkeldHall(695f, 340f, 80f, 40f),
        SkeldHall(310f, 440f, 85f, 420f),
        SkeldHall(270f, 610f, 200f, 80f, label = "ENGINE", labelColor = Color(0xFFD93838)),
        SkeldHall(1360f, 230f, 220f, 85f),
        SkeldHall(1660f, 380f, 85f, 510f),
        SkeldHall(1620f, 515f, 360f, 85f, label = "NAVIGATION", labelColor = Color(0xFF3FA9F5)),
        SkeldHall(1090f, 470f, 90f, 370f),
        SkeldHall(1180f, 710f, 140f, 85f),
        SkeldHall(480f, 975f, 460f, 85f, label = "ELECTRICAL", labelColor = Color(0xFFF5A623)),
        SkeldHall(690f, 950f, 85f, 60f),
        SkeldHall(1250f, 1030f, 340f, 80f, label = "STORAGE", labelColor = Color(0xFF4FD968)),
        SkeldHall(1350f, 1100f, 85f, 40f),
    )

    val obstacles = listOf(
        SkeldObstacle(1110f, 265f, 60f, 60f, ObstacleType.CAF_CENTER),
        SkeldObstacle(985f, 185f, 70f, 52f, ObstacleType.TABLE),
        SkeldObstacle(1225f, 185f, 70f, 52f, ObstacleType.TABLE),
        SkeldObstacle(985f, 350f, 70f, 52f, ObstacleType.TABLE),
        SkeldObstacle(1225f, 350f, 70f, 52f, ObstacleType.TABLE),
        SkeldObstacle(255f, 230f, 125f, 165f, ObstacleType.ENGINE),
        SkeldObstacle(255f, 900f, 125f, 165f, ObstacleType.ENGINE),
        SkeldObstacle(1035f, 970f, 110f, 110f, ObstacleType.CRATES),
        SkeldObstacle(1390f, 725f, 125f, 75f, ObstacleType.ADMIN_TABLE),
        SkeldObstacle(75f, 575f, 80f, 155f, ObstacleType.REACTOR),
    )

    val vents = listOf(
        VentNode(0, 0, "Cafeteria", 1315f, 160f),
        VentNode(1, 0, "Admin", 1365f, 815f),
        VentNode(2, 0, "O2", 1625f, 580f),
        VentNode(3, 1, "Upper Engine", 430f, 410f),
        VentNode(4, 1, "Lower Engine", 430f, 1065f),
        VentNode(5, 1, "Reactor", 115f, 530f),
        VentNode(6, 2, "Electrical", 645f, 730f),
        VentNode(7, 2, "MedBay", 675f, 415f),
        VentNode(8, 2, "Security", 505f, 635f),
    )

    val stations = listOf(
        TaskStation("wires_elec", "Fix Wiring (Electrical)", "Electrical", 745f, 720f, TaskMiniGameType.WIRES),
        TaskStation("wires_admin", "Fix Wiring (Admin)", "Admin", 1350f, 675f, TaskMiniGameType.WIRES),
        TaskStation("card_admin", "Swipe Card (Admin)", "Admin", 1455f, 705f, TaskMiniGameType.CARD),
        TaskStation("o2_filter", "Clean O2 Filter", "O2", 1565f, 495f, TaskMiniGameType.O2),
        TaskStation("engine_up", "Align Engine Output (Upper)", "Upper Engine", 395f, 255f, TaskMiniGameType.ENGINE),
        TaskStation("engine_low", "Align Engine Output (Lower)", "Lower Engine", 395f, 945f, TaskMiniGameType.ENGINE),
        TaskStation("nav_chart", "Chart Course (Navigation)", "Navigation", 2150f, 580f, TaskMiniGameType.CHART),
        TaskStation("med_scan", "Submit Scan (MedBay)", "MedBay", 755f, 475f, TaskMiniGameType.SCAN),
        TaskStation("fuel_stor", "Fuel Engines (Storage)", "Storage", 1015f, 1140f, TaskMiniGameType.FUEL),
        TaskStation("weapons_ast", "Clear Asteroids (Weapons)", "Weapons", 1715f, 265f, TaskMiniGameType.ASTEROIDS),
    )

    val sabotageTargets = listOf(
        SabotageTarget("reactor", "Reactor", "☢", 165f, 655f),
        SabotageTarget("lights", "Electrical", "⚡", 735f, 820f),
        SabotageTarget("o2", "O2", "O2", 1565f, 540f),
    )

    val botPresets = listOf(
        BotPreset("White", "#ECEFF1", HatType.CAP, PetType.MINI),
        BotPreset("Green", "#137A2D", HatType.LEAF, PetType.NONE),
        BotPreset("Red", "#D61A1A", HatType.NONE, PetType.MINI),
        BotPreset("Yellow", "#F4EE3A", HatType.CROWN, PetType.NONE),
        BotPreset("Lime", "#50EF39", HatType.NONE, PetType.ALIEN),
        BotPreset("Pink", "#EE54BB", HatType.EARS, PetType.NONE),
        BotPreset("Brown", "#71491E", HatType.NONE, PetType.NONE),
    )

    private fun pointInPolygon(px: Float, py: Float, poly: List<Offset>): Boolean {
        var inside = false
        var j = poly.size - 1
        for (i in poly.indices) {
            val xi = poly[i].x
            val yi = poly[i].y
            val xj = poly[j].x
            val yj = poly[j].y
            val intersect = ((yi > py) != (yj > py)) &&
                (px < (xj - xi) * (py - yi) / ((yj - yi).takeIf { it != 0f } ?: 0.0001f) + xi)
            if (intersect) inside = !inside
            j = i
        }
        return inside
    }

    private val grid = BooleanArray(GRID_W * GRID_H).apply {
        fun carveRect(rx: Float, ry: Float, rw: Float, rh: Float, walkable: Boolean) {
            val x0 = floor(rx / CELL).toInt().coerceAtLeast(0)
            val y0 = floor(ry / CELL).toInt().coerceAtLeast(0)
            val x1 = floor((rx + rw) / CELL).toInt().coerceAtMost(GRID_W - 1)
            val y1 = floor((ry + rh) / CELL).toInt().coerceAtMost(GRID_H - 1)
            for (gy in y0..y1) {
                for (gx in x0..x1) {
                    this[gy * GRID_W + gx] = walkable
                }
            }
        }

        rooms.forEach { r ->
            val x0 = floor(r.x / CELL).toInt().coerceAtLeast(0)
            val y0 = floor(r.y / CELL).toInt().coerceAtLeast(0)
            val x1 = floor((r.x + r.w) / CELL).toInt().coerceAtMost(GRID_W - 1)
            val y1 = floor((r.y + r.h) / CELL).toInt().coerceAtMost(GRID_H - 1)
            for (gy in y0..y1) {
                for (gx in x0..x1) {
                    val cx = gx * CELL + CELL * 0.5f
                    val cy = gy * CELL + CELL * 0.5f
                    if (pointInPolygon(cx, cy, r.polygon)) {
                        this[gy * GRID_W + gx] = true
                    }
                }
            }
        }
        halls.forEach { carveRect(it.x, it.y, it.w, it.h, true) }
        obstacles.forEach { carveRect(it.x, it.y, it.w, it.h, false) }
    }

    fun isWalkableCell(x: Float, y: Float): Boolean {
        val gx = floor(x / CELL).toInt()
        val gy = floor(y / CELL).toInt()
        if (gx < 0 || gy < 0 || gx >= GRID_W || gy >= GRID_H) return false
        return grid[gy * GRID_W + gx]
    }

    fun canStand(x: Float, y: Float, r: Float = 15f): Boolean {
        for (i in 0 until 8) {
            val a = (i * PI / 4.0)
            if (!isWalkableCell(x + cos(a).toFloat() * r, y + sin(a).toFloat() * r)) return false
        }
        return isWalkableCell(x, y)
    }

    fun getRoomAt(x: Float, y: Float): String {
        for (r in rooms) {
            if (x >= r.x && x <= r.x + r.w && y >= r.y && y <= r.y + r.h && pointInPolygon(x, y, r.polygon)) {
                return r.name
            }
        }
        return "Hallway"
    }

    fun castVisionPolygon(ox: Float, oy: Float, maxDist: Float, rays: Int = 110): List<Offset> {
        val pts = ArrayList<Offset>(rays)
        val twoPi = (PI * 2.0)
        for (i in 0 until rays) {
            val a = (i.toDouble() / rays) * twoPi
            val dx = cos(a).toFloat()
            val dy = sin(a).toFloat()
            var dist = maxDist
            var d = 12f
            while (d <= maxDist) {
                val rx = ox + dx * d
                val ry = oy + dy * d
                if (!isWalkableCell(rx, ry)) {
                    dist = d
                    break
                }
                d += 10f
            }
            pts.add(Offset(ox + dx * dist, oy + dy * dist))
        }
        return pts
    }

    fun distance(x1: Float, y1: Float, x2: Float, y2: Float): Float =
        hypot((x1 - x2).toDouble(), (y1 - y2).toDouble()).toFloat()

    fun nearestStation(x: Float, y: Float): Pair<TaskStation, Float> =
        stations.map { it to distance(x, y, it.x, it.y) }.minBy { it.second }

    fun nearestVent(x: Float, y: Float): Pair<VentNode, Float> =
        vents.map { it to distance(x, y, it.x, it.y) }.minBy { it.second }

    fun nextVentInGroup(currentId: Int): VentNode {
        val cur = vents.firstOrNull { it.id == currentId } ?: return vents.first()
        val group = vents.filter { it.group == cur.group }
        val idx = group.indexOf(cur)
        return group[(idx + 1) % group.size]
    }
}
