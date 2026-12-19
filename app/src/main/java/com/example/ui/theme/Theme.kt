package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BailianMonochromeColorScheme = lightColorScheme(
    primary = Obsidian,
    onPrimary = Color.White,
    primaryContainer = GlassTintMuted,
    onPrimaryContainer = Obsidian,
    secondary = Graphite,
    onSecondary = Color.White,
    secondaryContainer = Color(0x222E333B),
    onSecondaryContainer = Charcoal,
    tertiary = CoolSlate,
    onTertiary = Color.White,
    background = CanvasBase,
    onBackground = InkPrimary,
    surface = GlassTintFrosted,
    onSurface = InkPrimary,
    surfaceVariant = GlassTintSheer,
    onSurfaceVariant = InkSecondary,
    inverseSurface = Obsidian,
    inverseOnSurface = InkOnDark,
    inversePrimary = SilverMist,
    outline = GlassStrokeDark,
    outlineVariant = HairlineLight,
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorCrimsonSoft,
    onErrorContainer = ErrorCrimson
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun BailianTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BailianMonochromeColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
