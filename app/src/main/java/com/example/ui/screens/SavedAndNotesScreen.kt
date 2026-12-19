package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.UnitItem
import com.example.ui.components.AppleCapsuleShape
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTone
import com.example.ui.components.liquidGlass
import com.example.ui.components.staggeredSlideIn
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.Obsidian
import com.example.ui.theme.parseAccentColor

@Composable
fun SavedAndNotesScreen(
    bookmarkedUnits: List<UnitItem>,
    notedUnits: List<UnitItem>,
    onOpenUnit: (UnitItem) -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    val displayed = remember(selectedTab, searchQuery, bookmarkedUnits, notedUnits) {
        val base = if (selectedTab == 0) bookmarkedUnits else notedUnits
        val q = searchQuery.trim()
        if (q.isEmpty()) base else base.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.courseTitle.contains(q, ignoreCase = true) ||
                it.userNote.contains(q, ignoreCase = true) ||
                it.summary.contains(q, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Minimal editorial header with back button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .padding(top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FloatingCircleButton(
                onClick = onBack,
                contentDescription = stringResource(R.string.cd_back_to_deck),
                testTag = "saved_back_button"
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = InkPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.cd_saved_notes),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = InkPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${bookmarkedUnits.size + notedUnits.size} 条",
                style = MaterialTheme.typography.labelMedium,
                color = InkSecondary
            )
        }

        // Clean flat search bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .height(48.dp)
                .clip(AppleCapsuleShape)
                .background(Color(0xEEFFFFFF))
                .border(0.8.dp, Color(0x160E1014), AppleCapsuleShape)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = InkTertiary,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "搜索",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkTertiary
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        cursorBrush = SolidColor(Obsidian),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = InkPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("saved_search_input")
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "清空搜索",
                            tint = InkSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Apple LiquidGlass segmented capsule switcher
        val tabs = listOf(
            "${stringResource(R.string.label_saved_tab)}  ${bookmarkedUnits.size}",
            "${stringResource(R.string.label_notes_tab)}  ${notedUnits.size}"
        )
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .height(44.dp)
                .clip(AppleCapsuleShape)
                .background(Color(0x140E1014))
                .padding(4.dp)
        ) {
            val slotW = maxWidth / tabs.size
            val thumbOffset by animateDpAsState(
                targetValue = slotW * selectedTab,
                animationSpec = spring(dampingRatio = 0.80f, stiffness = 360f),
                label = "saved_seg_thumb"
            )
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .width(slotW)
                    .fillMaxHeight()
                    .clip(AppleCapsuleShape)
                    .background(Color.White)
                    .border(0.6.dp, Color(0x140E1014), AppleCapsuleShape)
            )
            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEachIndexed { idx, label ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(AppleCapsuleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { selectedTab = idx },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = if (selectedTab == idx) InkPrimary else InkSecondary,
                            fontWeight = if (selectedTab == idx) FontWeight.SemiBold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (displayed.isEmpty()) {
            GlassCard(
                cornerRadius = 28.dp,
                tone = GlassTone.Clear,
                showShadow = false,
                useBackdrop = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(top = 24.dp)
                    .staggeredSlideIn(0, selectedTab)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 44.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (selectedTab == 0) Icons.Default.Bookmark else Icons.Default.EditNote,
                        contentDescription = null,
                        tint = InkTertiary,
                        modifier = Modifier.size(38.dp)
                    )
                    Text(
                        text = if (searchQuery.isNotBlank()) {
                            "未找到匹配记录"
                        } else if (selectedTab == 0) {
                            stringResource(R.string.empty_saved)
                        } else {
                            stringResource(R.string.empty_notes)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(top = 2.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(
                    items = displayed,
                    key = { _, it -> "${selectedTab}::${it.courseId}::${it.id}" }
                ) { idx, unit ->
                    val accent = remember(unit.accentHex) { parseAccentColor(unit.accentHex) }
                    GlassCard(
                        cornerRadius = 24.dp,
                        tone = GlassTone.Frost,
                        showShadow = false,
                        useBackdrop = false,
                        onClick = { onOpenUnit(unit) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredSlideIn(index = idx, triggerKey = selectedTab)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.88f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${unit.badgeTop}${unit.badgeBottom}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = unit.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InkPrimary,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (unit.isCompleted) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "已打卡",
                                            tint = Obsidian,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    if (unit.isBookmarked) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.Bookmark,
                                            contentDescription = "已收藏",
                                            tint = Obsidian,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = unit.courseTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkTertiary
                                )
                                if (unit.userNote.isNotBlank()) {
                                    Text(
                                        text = unit.userNote,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkPrimary,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0x160E1014))
                                            .padding(10.dp)
                                    )
                                } else if (unit.summary.isNotBlank()) {
                                    Text(
                                        text = unit.summary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
