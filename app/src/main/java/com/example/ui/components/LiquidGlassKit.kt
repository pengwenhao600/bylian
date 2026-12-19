package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle
import com.example.ui.theme.InkOnDark
import com.example.ui.theme.InkPrimary

/**
 * Shared Kyant0 AndroidLiquidGlass LayerBackdrop provided at app root so every translucent
 * card, capsule button, sheet, and bottom navigation bar refracts live background pixels.
 */
val LocalAppBackdrop = compositionLocalOf<LayerBackdrop?> { null }

/**
 * Apple-inspired continuous-curvature R-corner shape backed by io.github.kyant0:shapes.
 */
fun appleRoundedShape(radius: Dp): Shape = RoundedRectangle(radius)

val AppleCapsuleShape: Shape = Capsule()

enum class GlassTone {
    /** Crisp luminous white frosted glass for cards & primary surfaces */
    Frost,
    /** Ultra-sheer translucent crystal glass for subtle layered cards & pills */
    Clear,
    /** Smoked obsidian glass for high-contrast active chips & primary actions (still translucent!) */
    Obsidian,
    /** Cool graphite glass for secondary dark accents */
    Graphite
}

/**
 * Core modifier wrapping Kyant0/AndroidLiquidGlass (`drawBackdrop`) with consistent
 * cool monochrome refraction, vibrancy, blur, specular highlight, and soft shadow.
 */
@Composable
fun Modifier.liquidGlass(
    shape: Shape,
    tone: GlassTone = GlassTone.Frost,
    blurRadius: Dp = 18.dp,
    refractionHeight: Dp = 14.dp,
    refractionAmount: Dp = 26.dp,
    depthEffect: Boolean = true,
    showShadow: Boolean = true,
    showHighlight: Boolean = true,
    tintOverride: Color? = null,
    backdropOverride: Backdrop? = null
): Modifier {
    val backdrop = backdropOverride ?: LocalAppBackdrop.current

    val tint = tintOverride ?: when (tone) {
        GlassTone.Frost -> Color(0x6CFFFFFF)
        GlassTone.Clear -> Color(0x36FFFFFF)
        GlassTone.Obsidian -> Color(0xC2101318)
        GlassTone.Graphite -> Color(0x78232830)
    }

    val topRim = when (tone) {
        GlassTone.Frost -> Color(0xD8FFFFFF)
        GlassTone.Clear -> Color(0xB8FFFFFF)
        GlassTone.Obsidian -> Color(0x4AFFFFFF)
        GlassTone.Graphite -> Color(0x68FFFFFF)
    }
    val bottomRim = when (tone) {
        GlassTone.Frost -> Color(0x340E1014)
        GlassTone.Clear -> Color(0x220E1014)
        GlassTone.Obsidian -> Color(0x50000000)
        GlassTone.Graphite -> Color(0x38000000)
    }

    val highlightSpec = if (showHighlight) {
        {
            Highlight(
                width = 1.dp,
                blurRadius = 1.dp,
                alpha = if (tone == GlassTone.Obsidian) 0.35f else 0.72f
            )
        }
    } else null

    val shadowSpec = if (showShadow) {
        {
            Shadow(
                radius = 18.dp,
                offset = androidx.compose.ui.unit.DpOffset(0.dp, 8.dp),
                color = Color.Black,
                alpha = if (tone == GlassTone.Obsidian) 0.24f else 0.11f
            )
        }
    } else null

    val innerShadowSpec = if (tone == GlassTone.Frost || tone == GlassTone.Clear) {
        {
            InnerShadow(
                radius = 12.dp,
                offset = androidx.compose.ui.unit.DpOffset(0.dp, 2.dp),
                color = Color.White,
                alpha = 0.45f
            )
        }
    } else null

    val base = if (backdrop != null) {
        this.drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                vibrancy()
                if (blurRadius > 0.dp) {
                    blur(blurRadius.toPx())
                }
                if (refractionHeight > 0.dp && refractionAmount > 0.dp) {
                    lens(
                        refractionHeight = refractionHeight.toPx(),
                        refractionAmount = refractionAmount.toPx(),
                        depthEffect = depthEffect
                    )
                }
            },
            highlight = highlightSpec,
            shadow = shadowSpec,
            innerShadow = innerShadowSpec,
            onDrawSurface = {
                drawRect(tint)
                // Subtle diagonal specular glaze for unmistakable crystal depth
                drawRect(
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (tone == GlassTone.Obsidian) 0.12f else 0.26f),
                            Color.Transparent,
                            Color.Black.copy(alpha = if (tone == GlassTone.Obsidian) 0.12f else 0.03f)
                        )
                    )
                )
            }
        )
    } else {
        this.clip(shape)
    }

    // Fine Apple hairline rim matching the glass tone
    return base.drawWithContent {
        drawContent()
        val outline = shape.createOutline(size, layoutDirection, this)
        drawOutline(
            outline = outline,
            brush = Brush.verticalGradient(
                colors = listOf(topRim, topRim.copy(alpha = topRim.alpha * 0.28f), bottomRim)
            ),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

/**
 * Translucent LiquidGlass card container with Apple continuous R-corners.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    tone: GlassTone = GlassTone.Frost,
    blurRadius: Dp = 20.dp,
    refractionHeight: Dp = 12.dp,
    refractionAmount: Dp = 22.dp,
    showShadow: Boolean = true,
    useBackdrop: Boolean = true,
    tintOverride: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = remember(cornerRadius) { appleRoundedShape(cornerRadius) }
    val contentColor = if (tone == GlassTone.Obsidian || tone == GlassTone.Graphite) InkOnDark else InkPrimary
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.975f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "glass_card_press"
    )

    val flatFill = tintOverride ?: when (tone) {
        GlassTone.Frost -> Color(0xF5FFFFFF)
        GlassTone.Clear -> Color(0xEAFFFFFF)
        GlassTone.Obsidian -> Color(0xFF14171C)
        GlassTone.Graphite -> Color(0xFF282D35)
    }
    val flatBorder = when (tone) {
        GlassTone.Obsidian, GlassTone.Graphite -> Color(0x26FFFFFF)
        else -> Color(0x160E1014)
    }

    val surfaceModifier = if (useBackdrop) {
        Modifier.liquidGlass(
            shape = shape,
            tone = tone,
            blurRadius = blurRadius,
            refractionHeight = refractionHeight,
            refractionAmount = refractionAmount,
            showShadow = showShadow,
            tintOverride = tintOverride
        )
    } else {
        Modifier
            .clip(shape)
            .background(flatFill, shape)
            .border(0.8.dp, flatBorder, shape)
    }

    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Box(
            modifier = modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .then(surfaceModifier)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick
                        )
                    } else Modifier
                ),
            content = content
        )
    }
}

/**
 * Translucent Apple-style LiquidGlass capsule or rounded button with damped press physics.
 * Enforces >= 48.dp touch target for accessibility.
 */
@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = AppleCapsuleShape,
    tone: GlassTone = GlassTone.Clear,
    horizontalPadding: Dp = 20.dp,
    verticalPadding: Dp = 12.dp,
    minHeight: Dp = 48.dp,
    blurRadius: Dp = 16.dp,
    showShadow: Boolean = true,
    useBackdrop: Boolean = true,
    tintOverride: Color? = null,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            !enabled -> 1f
            pressed -> 0.94f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 520f),
        label = "glass_btn_scale"
    )
    val contentAlpha = if (enabled) 1f else 0.42f
    val fgColor = if (tone == GlassTone.Obsidian || tone == GlassTone.Graphite) {
        InkOnDark.copy(alpha = contentAlpha)
    } else {
        InkPrimary.copy(alpha = contentAlpha)
    }

    val flatFill = tintOverride ?: when (tone) {
        GlassTone.Frost -> Color(0xF5FFFFFF)
        GlassTone.Clear -> Color(0x160E1014)
        GlassTone.Obsidian -> Color(0xFF14171C)
        GlassTone.Graphite -> Color(0xFF282D35)
    }
    val flatBorder = when (tone) {
        GlassTone.Obsidian, GlassTone.Graphite -> Color.Transparent
        else -> Color(0x180E1014)
    }
    val surfaceModifier = if (useBackdrop) {
        Modifier.liquidGlass(
            shape = shape,
            tone = tone,
            blurRadius = blurRadius,
            refractionHeight = 10.dp,
            refractionAmount = 18.dp,
            showShadow = showShadow,
            tintOverride = tintOverride
        )
    } else {
        Modifier
            .clip(shape)
            .background(flatFill, shape)
            .border(0.8.dp, flatBorder, shape)
    }

    CompositionLocalProvider(LocalContentColor provides fgColor) {
        Row(
            modifier = modifier
                .minimumInteractiveComponentSize()
                .defaultMinSize(minHeight = minHeight)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    alpha = if (enabled) 1f else 0.68f
                }
                .then(surfaceModifier)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick
                )
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            content = content
        )
    }
}

/**
 * Translucent circular LiquidGlass icon button with guaranteed 48.dp touch target.
 */
@Composable
fun GlassCircleButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    tone: GlassTone = GlassTone.Clear,
    showShadow: Boolean = true,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 520f),
        label = "glass_circle_press"
    )
    val fgColor = if (tone == GlassTone.Obsidian || tone == GlassTone.Graphite) InkOnDark else InkPrimary

    CompositionLocalProvider(LocalContentColor provides fgColor) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .minimumInteractiveComponentSize()
                .sizeIn(minWidth = size, minHeight = size)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    alpha = if (enabled) 1f else 0.45f
                }
                .liquidGlass(
                    shape = AppleCapsuleShape,
                    tone = tone,
                    blurRadius = 16.dp,
                    refractionHeight = 10.dp,
                    refractionAmount = 20.dp,
                    showShadow = showShadow
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick
                )
                .semantics { this.contentDescription = contentDescription },
            content = content
        )
    }
}
