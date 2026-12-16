package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SpaceColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = SpaceVoid,
    primaryContainer = ElectricCyanDim,
    onPrimaryContainer = TextPrimary,
    secondary = AlertGold,
    onSecondary = SpaceVoid,
    secondaryContainer = AlertGoldDark,
    onSecondaryContainer = TextPrimary,
    tertiary = CrewEmerald,
    onTertiary = SpaceVoid,
    error = ImpostorCrimson,
    onError = TextPrimary,
    errorContainer = ImpostorCrimsonDark,
    onErrorContainer = TextPrimary,
    background = SpaceVoid,
    onBackground = TextPrimary,
    surface = SpacePanel,
    onSurface = TextPrimary,
    surfaceVariant = SpacePanelElevated,
    onSurfaceVariant = TextMuted,
    outline = SpaceBorderBright,
    outlineVariant = SpaceBorder,
)

private val SpaceShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
)

@Composable
fun SpaceMatesTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SpaceColorScheme,
        typography = Typography,
        shapes = SpaceShapes,
        content = content,
    )
}
