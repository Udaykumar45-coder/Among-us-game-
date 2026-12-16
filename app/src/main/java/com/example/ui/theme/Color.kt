package com.example.ui.theme

import androidx.compose.ui.graphics.Color

val SpaceVoid = Color(0xFF04080F)
val SpaceDeep = Color(0xFF091423)
val SpacePanel = Color(0xFF0E1928)
val SpacePanelElevated = Color(0xFF162436)
val SpaceBorder = Color(0xFF29415E)
val SpaceBorderBright = Color(0xFF496684)

val ElectricCyan = Color(0xFF5DE3E8)
val ElectricCyanDim = Color(0xFF1B88A8)
val ImpostorCrimson = Color(0xFFFF5252)
val ImpostorCrimsonSoft = Color(0xFFFF8F98)
val ImpostorCrimsonDark = Color(0xFF3A1118)
val CrewEmerald = Color(0xFF49C958)
val AlertGold = Color(0xFFFFE58A)
val AlertGoldDark = Color(0xFF7D6B32)

val TextPrimary = Color(0xFFEFF7FF)
val TextMuted = Color(0xFF9AB6D4)

data class SuitColorOption(val name: String, val hex: String, val color: Color)

val SuitPalette = listOf(
    SuitColorOption("Orange", "#F37021", Color(0xFFF37021)),
    SuitColorOption("Red", "#D61A1A", Color(0xFFD61A1A)),
    SuitColorOption("Blue", "#1E88E5", Color(0xFF1E88E5)),
    SuitColorOption("Green", "#137A2D", Color(0xFF137A2D)),
    SuitColorOption("Lime", "#50EF39", Color(0xFF50EF39)),
    SuitColorOption("Yellow", "#F4EE3A", Color(0xFFF4EE3A)),
    SuitColorOption("Purple", "#8E24AA", Color(0xFF8E24AA)),
    SuitColorOption("Cyan", "#00ACC1", Color(0xFF00ACC1)),
    SuitColorOption("Pink", "#EE54BB", Color(0xFFEE54BB)),
    SuitColorOption("Brown", "#71491E", Color(0xFF71491E)),
    SuitColorOption("White", "#ECEFF1", Color(0xFFECEFF1)),
)

fun parseHexColor(hex: String): Color {
    val clean = hex.removePrefix("#")
    return try {
        val value = clean.toLong(16)
        when (clean.length) {
            6 -> Color(0xFF000000L or value)
            8 -> Color(value)
            else -> ElectricCyan
        }
    } catch (_: Exception) {
        ElectricCyan
    }
}
