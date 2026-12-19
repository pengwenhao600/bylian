package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.abs

// Cool Monochrome Apple Liquid Glass Palette — strictly ZERO blue templates
val CanvasBase = Color(0xFFE7EAEE)
val CanvasMist = Color(0xFFDDE1E6)
val CanvasSlate = Color(0xFFCFD4DB)

val Obsidian = Color(0xFF0E1014)
val Charcoal = Color(0xFF1A1D22)
val Graphite = Color(0xFF2E333B)
val CoolSlate = Color(0xFF565D68)
val AshGrey = Color(0xFF838A95)
val SilverMist = Color(0xFFC8CDD5)
val HairlineLight = Color(0x380E1014)
val GlassStrokeBright = Color(0xCCFFFFFF)
val GlassStrokeSubtle = Color(0x66FFFFFF)
val GlassStrokeDark = Color(0x240E1014)

// Translucent glass tint layers (used inside Kyant0 drawBackdrop onDrawSurface)
val GlassTintLight = Color(0x62FFFFFF)
val GlassTintFrosted = Color(0x88F8F9FB)
val GlassTintSheer = Color(0x38FFFFFF)
val GlassTintObsidian = Color(0xB8111419)
val GlassTintGraphite = Color(0x961D2128)
val GlassTintMuted = Color(0x3014171D)

// High-contrast monochrome ink tokens
val InkPrimary = Color(0xFF0E1014)
val InkSecondary = Color(0xFF4C535E)
val InkTertiary = Color(0xFF7A818D)
val InkOnDark = Color(0xFFF6F7F9)

// Restrained semantic tones (desaturated editorial, zero blue)
val SuccessInk = Color(0xFF1F242B)
val SuccessSoft = Color(0x221F242B)
val ErrorCrimson = Color(0xFF9F2D30)
val ErrorCrimsonSoft = Color(0x1E9F2D30)
val MutedAmber = Color(0xFF5E5346)
val MutedAmberSoft = Color(0x225E5346)

// Neutral monochrome accent ladder for unit cards (replaces all legacy blue/teal hexes)
private val MonochromeAccentScale = listOf(
    Color(0xFF111419), // Obsidian
    Color(0xFF23272F), // Charcoal
    Color(0xFF333841), // Deep Graphite
    Color(0xFF414752), // Slate Iron
    Color(0xFF2B2F36), // Smoked Steel
    Color(0xFF1C2026)  // Carbon
)

/**
 * Intentionally maps any course JSON accentHex into the cool monochrome palette
 * so imported courses never introduce blue/neon templates.
 */
fun parseAccentColor(hex: String): Color {
    val clean = hex.trim().removePrefix("#")
    val seed = abs(clean.hashCode())
    return MonochromeAccentScale[seed % MonochromeAccentScale.size]
}
