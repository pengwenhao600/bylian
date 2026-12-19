package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SettingsVoice
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CourseOverview
import com.example.data.CourseSource
import com.example.data.CourseTemplateAndSeed
import com.example.ui.theme.HairlineLight
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.Obsidian

/**
 * Fluid-morphed capsule-to-panel Settings modal powered by Kyant0 LiquidGlass.
 */
@Composable
fun SettingsSheet(
    visible: Boolean,
    originBounds: Rect?,
    isSyncing: Boolean,
    onImportLocalJson: () -> Unit,
    onSyncCatalog: () -> Unit,
    onOpenTemplate: () -> Unit,
    onOpenCourseLibrary: () -> Unit,
    onTestTts: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    FluidMorphModal(
        visible = visible,
        originBounds = originBounds,
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "设置与课程管理",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    modifier = Modifier.weight(1f)
                )
                GlassCircleButton(
                    onClick = onDismiss,
                    contentDescription = "关闭",
                    size = 48.dp,
                    showShadow = false
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = InkSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "课程与社区",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkTertiary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                GlassCard(
                    cornerRadius = 22.dp,
                    tone = GlassTone.Clear,
                    showShadow = false,
                    useBackdrop = false,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        SettingsRowItem(
                            icon = Icons.Default.FileOpen,
                            title = "从本地导入 ZIP / JSON 课程",
                            onClick = onImportLocalJson,
                            testTag = "settings_import_local"
                        )
                        HorizontalDivider(color = HairlineLight, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsRowItem(
                            icon = Icons.Default.Sync,
                            title = if (isSyncing) "正在同步…" else "同步社区在线课程",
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
                            onClick = { if (!isSyncing) onSyncCatalog() },
                            testTag = "settings_sync_catalog"
                        )
                        HorizontalDivider(color = HairlineLight, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsRowItem(
                            icon = Icons.Default.Code,
                            title = "查看 / 复制 JSON 模板",
                            onClick = onOpenTemplate,
                            testTag = "settings_open_template"
                        )
                        HorizontalDivider(color = HairlineLight, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsRowItem(
                            icon = Icons.Default.FolderOpen,
                            title = "管理已导入课程",
                            onClick = onOpenCourseLibrary,
                            testTag = "settings_manage_courses"
                        )
                    }
                }

                Text(
                    text = "语音朗读",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkTertiary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                GlassCard(
                    cornerRadius = 22.dp,
                    tone = GlassTone.Clear,
                    showShadow = false,
                    useBackdrop = false,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        SettingsRowItem(
                            icon = Icons.AutoMirrored.Filled.VolumeUp,
                            title = "测试英语朗读发音",
                            onClick = onTestTts,
                            testTag = "settings_test_tts"
                        )
                        HorizontalDivider(color = HairlineLight, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsRowItem(
                            icon = Icons.Default.SettingsVoice,
                            title = "系统文字转语音设置",
                            onClick = onOpenTtsSettings,
                            testTag = "settings_system_tts"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsRowItem(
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
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0x160E1014)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Obsidian,
                modifier = Modifier.size(18.dp)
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

/**
 * Custom Rubber-Band velocity-snapping LiquidGlass bottom sheet for the Course Library.
 */
@Composable
fun CourseLibrarySheet(
    visible: Boolean,
    courses: List<CourseOverview>,
    activeCourseId: String?,
    onSelectCourse: (String) -> Unit,
    onDeleteCourse: (CourseOverview) -> Unit,
    onRestoreBundled: () -> Unit,
    onOpenImport: () -> Unit,
    onDismiss: () -> Unit
) {
    RubberBandBottomSheet(
        visible = visible,
        onDismiss = onDismiss,
        initialFraction = 0.62f,
        expandedFraction = 0.90f
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "课程库与进度",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    modifier = Modifier.weight(1f)
                )
                GlassButton(
                    onClick = onOpenImport,
                    tone = GlassTone.Obsidian,
                    horizontalPadding = 16.dp,
                    verticalPadding = 8.dp,
                    minHeight = 48.dp,
                    modifier = Modifier.testTag("sheet_import_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("导入", style = MaterialTheme.typography.labelMedium)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (courses.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("当前还没有课程", style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                    GlassButton(onClick = onRestoreBundled, tone = GlassTone.Clear) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("恢复内置英文主课", style = MaterialTheme.typography.labelLarge)
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(courses, key = { _, it -> it.entity.id }) { idx, overview ->
                        val isActive = overview.entity.id == activeCourseId
                        val progress = if (overview.totalUnits > 0) {
                            overview.completedUnits.toFloat() / overview.totalUnits.toFloat()
                        } else 0f

                        GlassCard(
                            cornerRadius = 22.dp,
                            tone = if (isActive) GlassTone.Frost else GlassTone.Clear,
                            showShadow = false,
                            useBackdrop = false,
                            onClick = { onSelectCourse(overview.entity.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .staggeredSlideIn(idx, visible)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                            SourceBadge(overview.source)
                                        }
                                        Text(
                                            text = "作者：${overview.entity.author} · v${overview.entity.version}",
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
                                                contentDescription = "删除课程",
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
                                            .background(Color(0x1E0E1014))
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
                                        color = InkSecondary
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

/**
 * Fluid-morphed LiquidGlass panel for ZIP/JSON import & JSON schema template viewer.
 */
@Composable
fun ImportAndTemplateSheet(
    visible: Boolean,
    originBounds: Rect?,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onPickLocalFile: () -> Unit,
    onCopyTemplate: () -> Unit,
    onShareTemplate: () -> Unit,
    onDismiss: () -> Unit
) {
    FluidMorphModal(
        visible = visible,
        originBounds = originBounds,
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "导入与课程模板",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    modifier = Modifier.weight(1f)
                )
                GlassCircleButton(
                    onClick = onDismiss,
                    contentDescription = "关闭",
                    size = 48.dp,
                    showShadow = false
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = InkSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassButton(
                    onClick = { onSelectTab(0) },
                    tone = if (selectedTab == 0) GlassTone.Obsidian else GlassTone.Clear,
                    showShadow = false,
                    horizontalPadding = 16.dp,
                    verticalPadding = 8.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("导入 ZIP / JSON", style = MaterialTheme.typography.labelMedium)
                }
                GlassButton(
                    onClick = { onSelectTab(1) },
                    tone = if (selectedTab == 1) GlassTone.Obsidian else GlassTone.Clear,
                    showShadow = false,
                    horizontalPadding = 16.dp,
                    verticalPadding = 8.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("JSON 模板", style = MaterialTheme.typography.labelMedium)
                }
            }

            if (selectedTab == 0) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    GlassCard(
                        cornerRadius = 22.dp,
                        tone = GlassTone.Clear,
                        showShadow = false,
                        useBackdrop = false,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "导入 ZIP / JSON",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary
                            )
                            GlassButton(
                                onClick = onPickLocalFile,
                                tone = GlassTone.Obsidian,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pick_local_json_button")
                            ) {
                                Icon(Icons.Default.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("选择本地 ZIP 或 JSON", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        GlassButton(
                            onClick = onCopyTemplate,
                            tone = GlassTone.Obsidian,
                            showShadow = false,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("copy_template_button")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("复制模板", style = MaterialTheme.typography.labelLarge)
                        }
                        GlassButton(
                            onClick = onShareTemplate,
                            tone = GlassTone.Clear,
                            showShadow = false,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("分享模板", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xE8101318))
                            .verticalScroll(rememberScrollState())
                            .horizontalScroll(rememberScrollState())
                            .padding(14.dp)
                    ) {
                        Text(
                            text = CourseTemplateAndSeed.TEMPLATE_JSON,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.5.sp,
                            lineHeight = 17.sp,
                            color = Color(0xFFE5E9EF)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SourceBadge(source: CourseSource) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0x180E1014))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = source.label,
            style = MaterialTheme.typography.labelSmall,
            color = InkSecondary,
            fontWeight = FontWeight.SemiBold
        )
    }
}
