package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SettingsVoice
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CourseOverview
import com.example.data.CourseSource
import com.example.ui.components.AppleCapsuleShape
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTone
import com.example.ui.components.captureMorphOrigin
import com.example.ui.components.staggeredSlideIn
import com.example.ui.theme.HairlineLight
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.Obsidian

/**
 * Dedicated Apple-style LiquidGlass Import & Course Hub tab.
 */
@Composable
fun ImportAndHubScreen(
    courses: List<CourseOverview>,
    activeCourseId: String?,
    isSyncing: Boolean,
    onPickZipOrJson: () -> Unit,
    onSyncCatalog: () -> Unit,
    onOpenTemplateModal: (Rect?) -> Unit,
    onSelectCourse: (String) -> Unit,
    onDeleteCourse: (CourseOverview) -> Unit,
    onRestoreBundled: () -> Unit,
    onTestTts: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var templateBtnBounds: Rect? = remember { null }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FloatingCircleButton(
                onClick = onBack,
                contentDescription = "返回选课台",
                testTag = "import_back_button"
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
                text = "课程与导入",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = InkPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${courses.size} 套课程",
                style = MaterialTheme.typography.labelMedium,
                color = InkSecondary
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Hero ZIP / JSON Import Glass Card
            item(key = "hero_zip_import") {
                GlassCard(
                    cornerRadius = 30.dp,
                    tone = GlassTone.Frost,
                    blurRadius = 24.dp,
                    refractionHeight = 14.dp,
                    refractionAmount = 24.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredSlideIn(0, "import_hub")
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Obsidian.copy(alpha = 0.90f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FolderZip,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "导入 ZIP 或 JSON 课程包",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = InkPrimary
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            GlassButton(
                                onClick = onPickZipOrJson,
                                tone = GlassTone.Obsidian,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("hub_pick_zip_json_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FileOpen,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "选择 ZIP / JSON",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            GlassButton(
                                onClick = { onOpenTemplateModal(templateBtnBounds) },
                                tone = GlassTone.Clear,
                                showShadow = false,
                                modifier = Modifier
                                    .captureMorphOrigin { templateBtnBounds = it }
                                    .testTag("hub_template_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Code,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "模板",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            // 2. Sync & Speech Glass Group
            item(key = "sync_tts_group") {
                GlassCard(
                    cornerRadius = 26.dp,
                    tone = GlassTone.Clear,
                    showShadow = false,
                    useBackdrop = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredSlideIn(1, "import_hub")
                ) {
                    Column {
                        HubRowItem(
                            icon = Icons.Default.Sync,
                            title = if (isSyncing) "正在同步…" else "同步社区在线课程",
                            onClick = { if (!isSyncing) onSyncCatalog() },
                            trailing = {
                                if (isSyncing) {
                                    CircularProgressIndicator(
                                        color = Obsidian,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = InkTertiary
                                    )
                                }
                            },
                            testTag = "hub_sync_catalog"
                        )
                        HorizontalDivider(color = HairlineLight, modifier = Modifier.padding(horizontal = 16.dp))
                        HubRowItem(
                            icon = Icons.AutoMirrored.Filled.VolumeUp,
                            title = "测试英语朗读发音",
                            onClick = onTestTts,
                            testTag = "hub_test_tts"
                        )
                        HorizontalDivider(color = HairlineLight, modifier = Modifier.padding(horizontal = 16.dp))
                        HubRowItem(
                            icon = Icons.Default.SettingsVoice,
                            title = "系统文字转语音设置",
                            onClick = onOpenTtsSettings,
                            testTag = "hub_system_tts"
                        )
                    }
                }
            }

            // 3. Imported Courses Section Header
            item(key = "courses_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                        .staggeredSlideIn(2, "import_hub"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "已导入课程",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = InkPrimary
                    )
                    if (courses.none { it.source == CourseSource.BUNDLED }) {
                        GlassButton(
                            onClick = onRestoreBundled,
                            tone = GlassTone.Clear,
                            showShadow = false,
                            horizontalPadding = 12.dp,
                            verticalPadding = 6.dp,
                            minHeight = 48.dp
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("恢复内置", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            itemsIndexed(courses, key = { _, it -> "hub_course_${it.entity.id}" }) { idx, overview ->
                val isActive = overview.entity.id == activeCourseId
                val progress = if (overview.totalUnits > 0) {
                    overview.completedUnits.toFloat() / overview.totalUnits.toFloat()
                } else 0f

                GlassCard(
                    cornerRadius = 24.dp,
                    tone = if (isActive) GlassTone.Frost else GlassTone.Clear,
                    showShadow = false,
                    useBackdrop = false,
                    onClick = { onSelectCourse(overview.entity.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredSlideIn(index = idx + 3, triggerKey = "import_hub")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = overview.entity.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0x180E1014))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = overview.source.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkSecondary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Text(
                                    text = "${overview.entity.author}  ·  v${overview.entity.version}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkTertiary
                                )
                            }
                            if (isActive) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "当前课程",
                                    tint = Obsidian,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            if (overview.source != CourseSource.BUNDLED) {
                                IconButton(onClick = { onDeleteCourse(overview) }) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "移除课程",
                                        tint = InkSecondary
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(5.dp)
                                    .clip(AppleCapsuleShape)
                                    .background(Color(0x1D0E1014))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                                        .height(5.dp)
                                        .clip(AppleCapsuleShape)
                                        .background(Obsidian)
                                )
                            }
                            Text(
                                text = "${overview.completedUnits}/${overview.totalUnits}",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary,
                                letterSpacing = 0.2.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HubRowItem(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    testTag: String,
    trailing: @Composable () -> Unit = {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = InkTertiary
        )
    }
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(Color(0x160E1014)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Obsidian,
                modifier = Modifier.size(19.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = InkPrimary,
            modifier = Modifier.weight(1f)
        )
        trailing()
    }
}
