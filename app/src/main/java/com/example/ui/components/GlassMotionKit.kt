package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign

/**
 * Finger-tracking 3D perspective tilt + mirror specular sheen reflection.
 * Observes pointers in [PointerEventPass.Initial] / [PointerEventPass.Main] WITHOUT consuming
 * drag gestures so parent horizontal arc carousels stay silky smooth.
 * Releases back to neutral with damped spring physics.
 */
@Composable
fun Modifier.tilt3DWithSheen(
    enabled: Boolean = true,
    maxTiltDegrees: Float = 11f,
    sheenAlpha: Float = 0.42f
): Modifier {
    if (!enabled) return this

    val scope = rememberCoroutineScope()
    var cardSize by remember { mutableStateOf(IntSize.Zero) }
    val tiltX = remember { Animatable(0f) } // rotationX (vertical pitch)
    val tiltY = remember { Animatable(0f) } // rotationY (horizontal yaw)
    val pressAmount = remember { Animatable(0f) }
    var touchNormX by remember { mutableFloatStateOf(0.5f) }
    var touchNormY by remember { mutableFloatStateOf(0.5f) }

    return this
        .onSizeChanged { cardSize = it }
        .pointerInput(enabled) {
            awaitEachGesture {
                val down = awaitFirstDown(
                    requireUnconsumed = false,
                    pass = PointerEventPass.Initial
                )
                if (cardSize.width > 0 && cardSize.height > 0) {
                    val nx = (down.position.x / cardSize.width).coerceIn(0f, 1f)
                    val ny = (down.position.y / cardSize.height).coerceIn(0f, 1f)
                    touchNormX = nx
                    touchNormY = ny
                    scope.launch {
                        pressAmount.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 480f))
                    }
                    scope.launch {
                        tiltY.animateTo(
                            (nx - 0.5f) * 2f * maxTiltDegrees,
                            spring(dampingRatio = 0.68f, stiffness = 420f)
                        )
                    }
                    scope.launch {
                        tiltX.animateTo(
                            -(ny - 0.5f) * 2f * maxTiltDegrees,
                            spring(dampingRatio = 0.68f, stiffness = 420f)
                        )
                    }
                }
                while (true) {
                    val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                    val tracked = event.changes.firstOrNull { it.id == down.id }
                    if (tracked == null || !tracked.pressed) break
                    if (cardSize.width > 0 && cardSize.height > 0) {
                        val nx = (tracked.position.x / cardSize.width).coerceIn(0f, 1f)
                        val ny = (tracked.position.y / cardSize.height).coerceIn(0f, 1f)
                        touchNormX = nx
                        touchNormY = ny
                        scope.launch {
                            tiltY.snapTo((nx - 0.5f) * 2f * maxTiltDegrees)
                            tiltX.snapTo(-(ny - 0.5f) * 2f * maxTiltDegrees)
                        }
                    }
                }
                // Release: spring damped return to flat
                scope.launch {
                    pressAmount.animateTo(0f, spring(dampingRatio = 0.62f, stiffness = 280f))
                }
                scope.launch {
                    tiltX.animateTo(0f, spring(dampingRatio = 0.52f, stiffness = 240f))
                }
                scope.launch {
                    tiltY.animateTo(0f, spring(dampingRatio = 0.52f, stiffness = 240f))
                }
            }
        }
        .graphicsLayer {
            rotationX = tiltX.value
            rotationY = tiltY.value
            cameraDistance = 14f * density
            val pressScale = 1f - 0.018f * pressAmount.value
            scaleX = pressScale
            scaleY = pressScale
            transformOrigin = TransformOrigin.Center
        }
        .drawWithContent {
            drawContent()
            val p = pressAmount.value
            if (p > 0.01f) {
                val spot = Offset(size.width * touchNormX, size.height * touchNormY)
                // Mirror specular radial sheen tracking the touch point
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = sheenAlpha * p),
                            Color.White.copy(alpha = sheenAlpha * 0.25f * p),
                            Color.Transparent
                        ),
                        center = spot,
                        radius = size.maxDimension * 0.72f
                    )
                )
                // Sweeping metallic reflection band opposite the tilt vector
                val sweepStart = Offset(size.width * (touchNormX - 0.35f), 0f)
                val sweepEnd = Offset(size.width * (touchNormX + 0.35f), size.height)
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.22f * p),
                            Color.Transparent
                        ),
                        start = sweepStart,
                        end = sweepEnd
                    )
                )
            }
        }
}

/**
 * Staggered elastic entrance animation: each item slides gently rightward into place
 * with a subtle spring overshoot and smooth fade.
 */
@Composable
fun Modifier.staggeredSlideIn(
    index: Int,
    triggerKey: Any? = Unit,
    fromOffsetDp: Dp = 28.dp,
    staggerMs: Long = 52L
): Modifier {
    val progress = remember(triggerKey, index) { Animatable(0f) }
    val density = LocalDensity.current
    LaunchedEffect(triggerKey, index) {
        delay((index.coerceAtMost(8)) * staggerMs)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.68f, // slight elastic overshoot
                stiffness = 280f
            )
        )
    }
    val offsetPx = with(density) { fromOffsetDp.toPx() }
    return this.graphicsLayer {
        val v = progress.value
        translationX = -offsetPx * (1f - v)
        alpha = v.coerceIn(0f, 1f)
        val s = lerp(0.955f, 1f, v.coerceIn(0f, 1.04f))
        scaleX = s
        scaleY = s
    }
}

/**
 * Tracks the exact screen bounds of a capsule/circle button so modal panels can perform
 * a fluid high-damping morph transition out of that button and back into it.
 */
fun Modifier.captureMorphOrigin(onBoundsChanged: (Rect) -> Unit): Modifier =
    this.onGloballyPositioned { coords ->
        if (coords.isAttached) {
            onBoundsChanged(coords.boundsInRoot())
        }
    }

/**
 * Fluid high-damping capsule-to-panel morphing modal overlay.
 * Seamlessly animates position, width, height, corner radius, and content alpha from
 * [originBounds] (captured from the trigger button) into a centered LiquidGlass panel.
 */
@Composable
fun FluidMorphModal(
    visible: Boolean,
    originBounds: Rect?,
    onDismiss: () -> Unit,
    maxWidth: Dp = 540.dp,
    panelCornerRadius: Dp = 32.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val scope = rememberCoroutineScope()
    val morph = remember { Animatable(0f) }
    var keepMounted by remember { mutableStateOf(visible) }

    LaunchedEffect(visible) {
        if (visible) {
            keepMounted = true
            morph.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.86f, // High damping fluid curve (zero jarring bounce)
                    stiffness = 280f
                )
            )
        } else if (keepMounted) {
            morph.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.90f,
                    stiffness = 340f
                )
            )
            keepMounted = false
        }
    }

    if (!keepMounted) return

    BackHandler(enabled = visible) { onDismiss() }

    val density = LocalDensity.current
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(40f)
    ) {
        val t = morph.value.coerceIn(0f, 1.04f)
        val clampedT = t.coerceIn(0f, 1f)
        val rootW = constraints.maxWidth.toFloat()
        val rootH = constraints.maxHeight.toFloat()

        // Dim scrim fades fluidly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.28f * clampedT))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        )

        val maxPanelW = with(density) { maxWidth.toPx() }.coerceAtMost(rootW - with(density) { 28.dp.toPx() })
        val targetLeft = (rootW - maxPanelW) / 2f
        val targetTop = rootH * 0.14f
        val targetHeight = (rootH * 0.72f).coerceAtLeast(with(density) { 260.dp.toPx() })

        val origin = originBounds ?: Rect(
            left = rootW * 0.3f,
            top = rootH * 0.12f,
            right = rootW * 0.7f,
            bottom = rootH * 0.12f + with(density) { 48.dp.toPx() }
        )

        val curLeft = lerp(origin.left, targetLeft, t)
        val curTop = lerp(origin.top, targetTop, t)
        val curW = lerp(origin.width.coerceAtLeast(with(density) { 48.dp.toPx() }), maxPanelW, t)
        val curH = lerp(origin.height.coerceAtLeast(with(density) { 48.dp.toPx() }), targetHeight, t)
        val curRadius = lerp(
            with(density) { (origin.height / 2f).coerceAtLeast(24f).toDp() },
            panelCornerRadius,
            clampedT
        )

        val curWDp = with(density) { curW.toDp() }
        val curHDp = with(density) { curH.toDp() }

        GlassCard(
            cornerRadius = curRadius,
            tone = GlassTone.Frost,
            blurRadius = 28.dp,
            refractionHeight = 16.dp,
            refractionAmount = 28.dp,
            tintOverride = Color(0xA4F4F6F9),
            modifier = Modifier
                .offset { IntOffset(curLeft.roundToInt(), curTop.roundToInt()) }
                .width(curWDp)
                .height(curHDp)
                .graphicsLayer {
                    alpha = (clampedT * 1.4f).coerceIn(0f, 1f)
                }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val contentAlpha = ((clampedT - 0.28f) / 0.72f).coerceIn(0f, 1f)
                        alpha = contentAlpha
                        val contentScale = lerp(0.94f, 1f, contentAlpha)
                        scaleX = contentScale
                        scaleY = contentScale
                    },
                content = content
            )
        }
    }
}

/**
 * Custom physics-driven LiquidGlass Bottom Sheet supporting:
 * - Rubber-band elastic overscroll resistance when pulled past the expanded detent
 * - Velocity-tracked vertical drag gestures
 * - Automatic snap anchor calculation (Hidden / Half / Expanded) based on release velocity
 */
@Composable
fun RubberBandBottomSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    initialFraction: Float = 0.62f,
    expandedFraction: Float = 0.90f,
    content: @Composable ColumnScope.() -> Unit
) {
    val scope = rememberCoroutineScope()
    var keepMounted by remember { mutableStateOf(visible) }
    val offsetY = remember { Animatable(1800f) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val containerHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val expandedTopPx = containerHeightPx * (1f - expandedFraction)
        val halfTopPx = containerHeightPx * (1f - initialFraction)
        val hiddenTopPx = containerHeightPx + with(density) { 40.dp.toPx() }

        LaunchedEffect(visible, containerHeightPx) {
            if (visible) {
                keepMounted = true
                if (offsetY.value > hiddenTopPx * 0.95f) {
                    offsetY.snapTo(hiddenTopPx)
                }
                offsetY.animateTo(
                    targetValue = halfTopPx,
                    animationSpec = spring(
                        dampingRatio = 0.80f,
                        stiffness = 280f
                    )
                )
            } else if (keepMounted) {
                offsetY.animateTo(
                    targetValue = hiddenTopPx,
                    animationSpec = tween(durationMillis = 220)
                )
                keepMounted = false
            }
        }

        if (!keepMounted) return@BoxWithConstraints

        BackHandler(enabled = visible) { onDismiss() }

        val scrimProgress = ((hiddenTopPx - offsetY.value) / (hiddenTopPx - halfTopPx)).coerceIn(0f, 1f)

        Box(modifier = Modifier.fillMaxSize()) {
            // Backdrop dim scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f * scrimProgress))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )

            val sheetHeightDp = with(density) { (containerHeightPx - expandedTopPx + 120f).toDp() }

            // Compute rubber-band resistance display position when pulled past top anchor
            val rawY = offsetY.value
            val displayY = if (rawY < expandedTopPx) {
                val overshoot = expandedTopPx - rawY
                expandedTopPx - (overshoot / (1f + overshoot / 220f)) * 0.55f
            } else {
                rawY
            }

            GlassCard(
                cornerRadius = 34.dp,
                tone = GlassTone.Frost,
                blurRadius = 30.dp,
                refractionHeight = 16.dp,
                refractionAmount = 30.dp,
                tintOverride = Color(0xC2F3F5F8),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(sheetHeightDp)
                    .offset { IntOffset(0, displayY.roundToInt()) }
                    .pointerInput(containerHeightPx, expandedTopPx, halfTopPx, hiddenTopPx) {
                        val velocityTracker = VelocityTracker()
                        detectVerticalDragGestures(
                            onDragStart = {
                                velocityTracker.resetTracking()
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                velocityTracker.addPosition(change.uptimeMillis, change.position)
                                val next = offsetY.value + dragAmount
                                // Apply subtle rubber-band damping while dragging past the expanded detent
                                val damped = if (next < expandedTopPx && dragAmount < 0) {
                                    offsetY.value + dragAmount * 0.34f
                                } else {
                                    next
                                }
                                scope.launch { offsetY.snapTo(damped) }
                            },
                            onDragEnd = {
                                val velocityY = velocityTracker.calculateVelocity().y // px/s
                                val current = offsetY.value
                                // Velocity-projected target for natural flick snapping
                                val projected = current + velocityY * 0.16f

                                val target = when {
                                    velocityY > 1400f && current > halfTopPx * 0.85f -> hiddenTopPx
                                    velocityY > 1400f -> halfTopPx
                                    velocityY < -1100f -> expandedTopPx
                                    projected < (expandedTopPx + halfTopPx) * 0.5f -> expandedTopPx
                                    projected < (halfTopPx + hiddenTopPx) * 0.52f -> halfTopPx
                                    else -> hiddenTopPx
                                }

                                if (target >= hiddenTopPx - 1f) {
                                    onDismiss()
                                } else {
                                    scope.launch {
                                        offsetY.animateTo(
                                            targetValue = target,
                                            initialVelocity = velocityY.coerceIn(-4000f, 4000f),
                                            animationSpec = spring(
                                                dampingRatio = 0.72f, // Rubber-band elastic settle
                                                stiffness = 290f
                                            )
                                        )
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    offsetY.animateTo(
                                        targetValue = halfTopPx,
                                        animationSpec = spring(dampingRatio = 0.74f, stiffness = 290f)
                                    )
                                }
                            }
                        )
                    }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    // Apple pill grabber handle
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp, bottom = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(38.dp)
                                .height(4.5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0x420E1014))
                        )
                    }
                    content()
                }
            }
        }
    }
}
