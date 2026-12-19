package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.CourseOverview
import com.example.data.UnitItem
import com.example.ui.components.AnnotatedSentenceText
import com.example.ui.components.AppleCapsuleShape
import com.example.ui.components.BookmarkRibbon
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTone
import com.example.ui.components.appleRoundedShape
import com.example.ui.components.captureMorphOrigin
import com.example.ui.components.liquidGlass
import com.example.ui.components.staggeredSlideIn
import com.example.ui.components.tilt3DWithSheen
import com.example.ui.isUnitUnlocked
import com.example.ui.theme.EditorialSerifFamily
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SilverMist
import com.example.ui.theme.parseAccentColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun CourseDeckScreen(
    activeCourse: CourseOverview?,
    units: List<UnitItem>,
    selectedUnitIndex: Int,
    savedBadgeCount: Int = 0,
    onUnitIndexChanged: (Int) -> Unit,
    onOpenCourseSheet: (Rect?) -> Unit,
    onOpenSaved: () -> Unit = {},
    onOpenSettingsSheet: (Rect?) -> Unit,
    onOpenLessonDetail: (UnitItem) -> Unit,
    onLockedUnitClick: (UnitItem, UnitItem?) -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var coursePillBounds: Rect? = remember { null }
    var settingsBounds: Rect? = remember { null }

    // Continuous arc scroll position (in card-index units)
    val arcPosition = remember(activeCourse?.entity?.id) {
        Animatable(selectedUnitIndex.coerceIn(0, (units.size - 1).coerceAtLeast(0)).toFloat())
    }

    // Staggered entrance animation when screen/course loads
    val deckEntrance = remember(activeCourse?.entity?.id) { Animatable(0f) }
    LaunchedEffect(activeCourse?.entity?.id) {
        deckEntrance.snapTo(0f)
        delay(60)
        deckEntrance.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 210f)
        )
    }

    LaunchedEffect(selectedUnitIndex, units.size) {
        if (units.isEmpty()) return@LaunchedEffect
        val target = selectedUnitIndex.coerceIn(0, units.lastIndex).toFloat()
        if (abs(arcPosition.value - target) > 0.01f && !arcPosition.isRunning) {
            arcPosition.animateTo(
                targetValue = target,
                animationSpec = spring(dampingRatio = 0.80f, stiffness = 260f)
            )
        }
    }

    val settledIndex by remember(units.size) {
        derivedStateOf {
            if (units.isEmpty()) 0 else arcPosition.value.roundToInt().coerceIn(0, units.lastIndex)
        }
    }

    LaunchedEffect(settledIndex) {
        if (units.isNotEmpty() && settledIndex != selectedUnitIndex) {
            onUnitIndexChanged(settledIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Minimal Apple-style translucent LiquidGlass top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FloatingCircleButton(
                onClick = { onOpenCourseSheet(coursePillBounds) },
                contentDescription = stringResource(R.string.cd_course_library),
                testTag = "course_library_button",
                modifier = Modifier.captureMorphOrigin { coursePillBounds = it }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.LibraryBooks,
                    contentDescription = null,
                    tint = InkPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            val activeUnit = units.getOrNull(settledIndex)
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .captureMorphOrigin { coursePillBounds = it }
                    .liquidGlass(
                        shape = AppleCapsuleShape,
                        tone = GlassTone.Clear,
                        blurRadius = 18.dp,
                        refractionHeight = 10.dp,
                        refractionAmount = 18.dp,
                        showShadow = true
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onOpenCourseSheet(coursePillBounds) }
                    )
                    .padding(horizontal = 16.dp, vertical = 9.dp)
                    .testTag("course_switcher_pill")
            ) {
                Column {
                    Text(
                        text = activeCourse?.entity?.title ?: "百练课程库",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val pageLabel = if (units.isNotEmpty()) {
                            "${settledIndex + 1} / ${units.size}"
                        } else {
                            "暂无单元"
                        }
                        Text(
                            text = activeUnit?.let { "$pageLabel  ·  ${it.badgeTop}${it.badgeBottom}" } ?: pageLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.cd_switch_course),
                            tint = InkSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            FloatingCircleButton(
                onClick = onOpenSaved,
                contentDescription = stringResource(R.string.cd_saved_notes),
                testTag = "saved_notes_button"
            ) {
                Box {
                    Icon(
                        imageVector = Icons.Outlined.Bookmarks,
                        contentDescription = null,
                        tint = InkPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    if (savedBadgeCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 3.dp, y = (-2).dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Obsidian)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            FloatingCircleButton(
                onClick = { onOpenSettingsSheet(settingsBounds) },
                contentDescription = "设置与课程管理",
                testTag = "settings_button",
                modifier = Modifier.captureMorphOrigin { settingsBounds = it }
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = null,
                    tint = InkPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.55f))

        if (units.isEmpty()) {
            EmptyDeckPlaceholder(
                onOpenSettings = { onOpenSettingsSheet(settingsBounds) },
                modifier = Modifier
                    .padding(horizontal = 28.dp)
                    .staggeredSlideIn(0, "empty_deck")
            )
        } else {
            // Circular Fan-Arc Card Carousel
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .height(388.dp)
                    .pointerInput(units.size) {
                        val velocityTracker = VelocityTracker()
                        val dragSensitivity = (210.dp.toPx()).coerceAtLeast(120f)
                        detectHorizontalDragGestures(
                            onDragStart = {
                                velocityTracker.resetTracking()
                                scope.launch { arcPosition.stop() }
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                velocityTracker.addPosition(change.uptimeMillis, change.position)
                                val deltaIndex = -dragAmount / dragSensitivity
                                val rawNext = arcPosition.value + deltaIndex
                                val maxIdx = (units.size - 1).coerceAtLeast(0).toFloat()
                                // Subtle rubber-band resistance at both ends of the arc
                                val clamped = when {
                                    rawNext < 0f -> (rawNext * 0.32f).coerceAtLeast(-0.42f)
                                    rawNext > maxIdx -> maxIdx + ((rawNext - maxIdx) * 0.32f).coerceAtMost(0.42f)
                                    else -> rawNext
                                }
                                scope.launch { arcPosition.snapTo(clamped) }
                            },
                            onDragEnd = {
                                val velocityX = velocityTracker.calculateVelocity().x
                                val maxIdx = (units.size - 1).coerceAtLeast(0)
                                val velocityPages = -velocityX / (dragSensitivity * 3.8f)
                                val target = (arcPosition.value + velocityPages)
                                    .roundToInt()
                                    .coerceIn(0, maxIdx)
                                    .toFloat()
                                scope.launch {
                                    arcPosition.animateTo(
                                        targetValue = target,
                                        initialVelocity = (-velocityX / dragSensitivity).coerceIn(-12f, 12f),
                                        animationSpec = spring(
                                            dampingRatio = 0.78f,
                                            stiffness = 240f
                                        )
                                    )
                                }
                            },
                            onDragCancel = {
                                val maxIdx = (units.size - 1).coerceAtLeast(0)
                                val target = arcPosition.value.roundToInt().coerceIn(0, maxIdx).toFloat()
                                scope.launch {
                                    arcPosition.animateTo(
                                        targetValue = target,
                                        animationSpec = spring(dampingRatio = 0.80f, stiffness = 260f)
                                    )
                                }
                            }
                        )
                    }
                    .testTag("arc_fan_carousel"),
                contentAlignment = Alignment.Center
            ) {
                val cardWidthDp = (maxWidth * 0.66f).coerceIn(228.dp, 286.dp)
                val cardHeightDp = (cardWidthDp * 1.32f).coerceIn(300.dp, 360.dp)
                val arcRadiusPx = with(density) { (maxWidth * 1.18f).toPx() }.coerceAtLeast(540f)
                val angleStepDeg = 14.5f // Fan spread angle along circular arc

                val currentPos = arcPosition.value
                val entranceVal = deckEntrance.value

                // Draw cards sorted by distance to apex so center card always floats cleanly above neighbors
                val visibleIndices = remember(units.size, currentPos.roundToInt()) {
                    val center = currentPos.roundToInt().coerceIn(0, units.lastIndex)
                    val from = (center - 3).coerceAtLeast(0)
                    val to = (center + 3).coerceAtMost(units.lastIndex)
                    (from..to).sortedByDescending { abs(it - currentPos) }
                }

                visibleIndices.forEach { page ->
                    val unit = units[page]
                    val unlocked = isUnitUnlocked(units, page)
                    val prevUnit = units.getOrNull(page - 1)
                    val rel = page - currentPos // 0 = apex of arc
                    val absRel = abs(rel)

                    // Circular arc geometry around virtual pivot far below center
                    val thetaDeg = rel * angleStepDeg
                    val thetaRad = thetaDeg * (PI / 180.0)
                    val arcX = (arcRadiusPx * sin(thetaRad)).toFloat()
                    val arcY = (arcRadiusPx * (1.0 - cos(thetaRad))).toFloat()

                    val cardScale = lerp(1.0f, 0.82f, absRel.coerceIn(0f, 1.5f) / 1.5f)
                    val cardAlpha = lerp(1.0f, 0.34f, (absRel - 0.15f).coerceIn(0f, 2.2f) / 2.2f)
                    val isApex = absRel < 0.28f

                    // Staggered elastic fan-in from the right when entering the app
                    val staggerFraction = ((entranceVal * 1.45f) - absRel * 0.18f).coerceIn(0f, 1.05f)
                    val entranceSlidePx = (1f - staggerFraction.coerceIn(0f, 1f)) * with(density) { 42.dp.toPx() }
                    val entranceSpread = lerp(0.55f, 1f, staggerFraction.coerceIn(0f, 1f))

                    val sharedKey = "unit_card_${unit.courseId}_${unit.id}"
                    val sharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null && isApex) {
                        with(sharedTransitionScope) {
                            Modifier.sharedBounds(
                                sharedContentState = rememberSharedContentState(key = sharedKey),
                                animatedVisibilityScope = animatedVisibilityScope,
                                boundsTransform = { _, _ ->
                                    spring(
                                        dampingRatio = 0.84f,
                                        stiffness = 260f
                                    )
                                },
                                clipInOverlayDuringTransition = OverlayClip(appleRoundedShape(30.dp))
                            )
                        }
                    } else Modifier

                    Box(
                        modifier = Modifier
                            .zIndex(if (isApex) 10f else (5f - absRel).coerceAtLeast(1f))
                            .graphicsLayer {
                                translationX = arcX * entranceSpread + entranceSlidePx
                                translationY = arcY * 1.08f
                                rotationZ = thetaDeg * entranceSpread
                                scaleX = cardScale * lerp(0.92f, 1f, staggerFraction.coerceIn(0f, 1f))
                                scaleY = cardScale * lerp(0.92f, 1f, staggerFraction.coerceIn(0f, 1f))
                                alpha = (cardAlpha * staggerFraction.coerceIn(0f, 1f)).coerceIn(0f, 1f)
                                transformOrigin = TransformOrigin(0.5f, 0.88f)
                            }
                            .width(cardWidthDp)
                            .height(cardHeightDp)
                            .then(sharedModifier)
                            .tilt3DWithSheen(enabled = isApex, maxTiltDegrees = 10f, sheenAlpha = 0.44f)
                    ) {
                        ArcUnitCard(
                            unit = unit,
                            unlocked = unlocked,
                            isApex = isApex,
                            onClick = {
                                if (isApex) {
                                    if (unlocked) {
                                        onOpenLessonDetail(unit)
                                    } else {
                                        onLockedUnitClick(unit, prevUnit)
                                    }
                                } else {
                                    scope.launch {
                                        arcPosition.animateTo(
                                            targetValue = page.toFloat(),
                                            animationSpec = spring(
                                                dampingRatio = 0.78f,
                                                stiffness = 260f
                                            )
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Synchronized apex title + summary/status (NO "开始学习" button beneath the card!)
            val activeUnit = units[settledIndex]
            val activeUnlocked = isUnitUnlocked(units, settledIndex)
            val prevUnit = units.getOrNull(settledIndex - 1)

            AnimatedContent(
                targetState = Triple(activeUnit.id, activeUnlocked, activeUnit.isCompleted),
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "arc_title_sync"
            ) { (_, unlocked, completed) ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 28.dp)
                ) {
                    Text(
                        text = activeUnit.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = if (unlocked) InkPrimary else InkSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    when {
                        !unlocked -> StatusBadgePill(
                            text = "未解锁",
                            icon = Icons.Default.Lock
                        )
                        completed -> StatusBadgePill(
                            text = "已完成",
                            icon = Icons.Default.CheckCircle
                        )
                        activeUnit.summary.isNotBlank() -> Text(
                            text = activeUnit.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Synchronized monochrome pagination dots following the arc apex
            val dotScroll = rememberScrollState()
            LaunchedEffect(settledIndex) {
                val targetScroll = (settledIndex * 24 - 120).coerceAtLeast(0)
                dotScroll.animateScrollTo(targetScroll)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .horizontalScroll(dotScroll)
                    .padding(horizontal = 24.dp)
            ) {
                units.forEachIndexed { index, unit ->
                    val isCurrent = index == settledIndex
                    val unlocked = isUnitUnlocked(units, index)
                    val dotWidth by animateDpAsState(
                        targetValue = if (isCurrent) 24.dp else 6.dp,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
                        label = "dot_width"
                    )
                    val dotColor = when {
                        isCurrent && unlocked -> Obsidian
                        isCurrent -> InkSecondary
                        unit.isCompleted -> Color(0xFF424852)
                        unlocked -> Color(0x550E1014)
                        else -> Color(0x280E1014)
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                scope.launch {
                                    arcPosition.animateTo(
                                        targetValue = index.toFloat(),
                                        animationSpec = spring(dampingRatio = 0.78f, stiffness = 260f)
                                    )
                                }
                            }
                            .padding(vertical = 8.dp, horizontal = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ArcUnitCard(
    unit: UnitItem,
    unlocked: Boolean,
    isApex: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = remember(unit.accentHex) { parseAccentColor(unit.accentHex) }
    val displayAccent = if (unlocked) accent else Color(0xFF6B727D)
    val firstSentence = unit.sentences.firstOrNull()

    GlassCard(
        cornerRadius = 30.dp,
        tone = if (isApex) GlassTone.Frost else GlassTone.Clear,
        blurRadius = if (isApex) 24.dp else 14.dp,
        refractionHeight = if (isApex) 16.dp else 10.dp,
        refractionAmount = if (isApex) 28.dp else 18.dp,
        showShadow = true,
        tintOverride = if (unlocked) Color(0x7CF9FAFC) else Color(0x52E9ECEF),
        onClick = onClick,
        modifier = modifier.testTag("unit_card_${unit.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Subtle cool architectural gradient sheen inside the translucent cover
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.24f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.05f)
                            )
                        )
                    )
            )

            // Monochrome smoked-glass top-right unit badge ribbon
            BookmarkRibbon(
                topText = unit.badgeTop,
                bottomText = unit.badgeBottom,
                accentColor = displayAccent,
                modifier = Modifier.align(Alignment.TopEnd)
            )

            // Subtle unit meta header on top-left
            Text(
                text = "UNIT ${unit.badgeBottom.padStart(2, '0')}",
                style = MaterialTheme.typography.labelSmall,
                color = InkTertiary,
                letterSpacing = 1.6.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 24.dp, top = 24.dp)
            )

            // Editorial English sentence preview centered inside cover
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 24.dp, end = 24.dp, top = 74.dp, bottom = 52.dp)
                    .alpha(if (unlocked) 1f else 0.48f),
                verticalArrangement = Arrangement.Center
            ) {
                if (firstSentence != null && firstSentence.segments.isNotEmpty()) {
                    AnnotatedSentenceText(
                        segments = firstSentence.segments,
                        accentColor = displayAccent,
                        fontSize = 23.sp,
                        lineHeight = 34.sp,
                        interactive = false
                    )
                } else {
                    Text(
                        text = unit.summary.ifBlank { unit.title },
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = EditorialSerifFamily
                        ),
                        color = InkPrimary
                    )
                }
            }

            // Bottom subtle translucent footer row inside card
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!unlocked) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0x200E1014))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "已锁定",
                                tint = InkSecondary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "未解锁",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else if (unit.isCompleted) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0x1E0E1014))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "已打卡",
                                tint = Obsidian,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "已掌握",
                                style = MaterialTheme.typography.labelSmall,
                                color = Obsidian,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Text(
                            text = "${unit.grammarPoints.size} 语法  ·  ${unit.quizzes.size} 题",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                }

                if (unit.isBookmarked) {
                    Icon(
                        imageVector = Icons.Default.Bookmark,
                        contentDescription = "已收藏",
                        tint = Obsidian,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusBadgePill(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier
            .clip(AppleCapsuleShape)
            .background(Color(0x140E1014))
            .border(0.8.dp, Color(0x180E1014), AppleCapsuleShape)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = InkPrimary,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = InkPrimary,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun EmptyDeckPlaceholder(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        cornerRadius = 30.dp,
        tone = GlassTone.Frost,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color(0x180E1014))
                    .border(1.dp, SilverMist.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Style,
                    contentDescription = null,
                    tint = Obsidian,
                    modifier = Modifier.size(26.dp)
                )
            }
            Text(
                text = "暂无课程卡片",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            GlassButton(
                onClick = onOpenSettings,
                tone = GlassTone.Obsidian,
                horizontalPadding = 28.dp,
                modifier = Modifier.testTag("empty_settings_button")
            ) {
                Text(
                    text = "导入课程",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
