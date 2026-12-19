package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CourseTemplateAndSeed
import com.example.tts.EnglishTtsController
import com.example.ui.ActiveRoute
import com.example.ui.BailianViewModel
import com.example.ui.components.CourseLibrarySheet
import com.example.ui.components.ImportAndTemplateSheet
import com.example.ui.components.LocalAppBackdrop
import com.example.ui.components.SettingsSheet
import com.example.ui.screens.CourseDeckScreen
import com.example.ui.screens.ImportAndHubScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.SavedAndNotesScreen
import com.example.ui.theme.BailianTheme
import com.example.ui.theme.CanvasBase
import com.example.ui.theme.Obsidian
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            BailianTheme {
                BailianApp()
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun BailianApp(
    viewModel: BailianViewModel = viewModel()
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val backdrop = rememberLayerBackdrop()

    var settingsMorphOrigin by remember { mutableStateOf<Rect?>(null) }
    var importMorphOrigin by remember { mutableStateOf<Rect?>(null) }

    val ttsController = remember(context) { EnglishTtsController(context) }
    val ttsState by ttsController.state.collectAsStateWithLifecycle()

    DisposableEffect(ttsController) {
        onDispose {
            ttsController.setOnUnavailableListener(null)
            ttsController.shutdown()
        }
    }

    LaunchedEffect(state.route) {
        if (state.route != ActiveRoute.DETAIL) {
            ttsController.stop()
        }
    }

    val openCourseLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val displayName = resolveDocumentDisplayName(context, uri)
        viewModel.importLocalUri(uri, displayName)
    }
    val launchCoursePicker = {
        openCourseLauncher.launch(
            arrayOf(
                "application/zip",
                "application/x-zip-compressed",
                "application/json",
                "text/plain",
                "*/*"
            )
        )
    }

    CompositionLocalProvider(LocalAppBackdrop provides backdrop) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Original clean cool minimalist background layer captured by Kyant0 LiquidGlass
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFF6F7F9),
                                Color(0xFFECEFF3),
                                CanvasBase
                            )
                        )
                    )
            )

            if (state.isLoading) {
                CircularProgressIndicator(
                    color = Obsidian,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = state.route,
                        transitionSpec = {
                            if (targetState == ActiveRoute.DETAIL || initialState == ActiveRoute.DETAIL) {
                                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                            } else {
                                fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(160))
                            }
                        },
                        label = "root_route_transition"
                    ) { currentRoute ->
                        when (currentRoute) {
                            ActiveRoute.DECK -> CourseDeckScreen(
                                activeCourse = state.activeCourse,
                                units = state.activeCourseUnits,
                                selectedUnitIndex = state.selectedUnitIndex,
                                savedBadgeCount = state.bookmarkedUnits.size + state.notedUnits.size,
                                onUnitIndexChanged = viewModel::selectUnitIndex,
                                onOpenCourseSheet = { _ -> viewModel.setCourseSheetVisible(true) },
                                onOpenSaved = { viewModel.selectTab(ActiveRoute.SAVED) },
                                onOpenSettingsSheet = { rect ->
                                    settingsMorphOrigin = rect
                                    viewModel.setSettingsSheetVisible(true)
                                },
                                onOpenLessonDetail = { unit -> viewModel.openLessonDetail(unit) },
                                onLockedUnitClick = { _, _ -> },
                                sharedTransitionScope = this@SharedTransitionLayout,
                                animatedVisibilityScope = this@AnimatedContent
                            )

                            ActiveRoute.SAVED -> SavedAndNotesScreen(
                                bookmarkedUnits = state.bookmarkedUnits,
                                notedUnits = state.notedUnits,
                                onOpenUnit = { unit -> viewModel.openLessonDetail(unit) },
                                onBack = { viewModel.selectTab(ActiveRoute.DECK) }
                            )

                            ActiveRoute.IMPORT -> ImportAndHubScreen(
                                courses = state.courses,
                                activeCourseId = state.activeCourse?.entity?.id,
                                isSyncing = state.isSyncingCatalog,
                                onPickZipOrJson = launchCoursePicker,
                                onSyncCatalog = { viewModel.syncOnlineCatalog() },
                                onOpenTemplateModal = { rect ->
                                    importMorphOrigin = rect
                                    viewModel.setImportSheetVisible(true, initialTab = 1)
                                },
                                onSelectCourse = viewModel::selectCourse,
                                onDeleteCourse = viewModel::deleteCourse,
                                onRestoreBundled = viewModel::restoreBundledCourse,
                                onTestTts = {
                                    ttsController.speak("Hello! Welcome to Bai Lian English.", false, "tts_test")
                                },
                                onOpenTtsSettings = {
                                    EnglishTtsController.openTtsSettings(context)
                                },
                                onBack = { viewModel.selectTab(ActiveRoute.DECK) }
                            )

                            ActiveRoute.DETAIL -> {
                                state.expandedUnit?.let { unit ->
                                    LessonDetailScreen(
                                        unit = unit,
                                        isReviewMode = state.isReviewMode,
                                        ttsState = ttsState,
                                        onBack = viewModel::closeLessonDetail,
                                        onToggleBookmark = { viewModel.toggleUnitBookmarked(unit) },
                                        onToggleComplete = { viewModel.toggleUnitCompleted(unit) },
                                        onMarkCompleted = { viewModel.markUnitCompleted(unit) },
                                        onSaveNote = { note -> viewModel.saveNote(unit, note) },
                                        onSpeak = { text, slow, id ->
                                            ttsController.speak(text, slow, id)
                                        },
                                        onRecordQuizScore = { score, total ->
                                            viewModel.recordQuizResult(unit, score, total)
                                        },
                                        sharedTransitionScope = this@SharedTransitionLayout,
                                        animatedVisibilityScope = this@AnimatedContent
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Fluid-morphed capsule-to-panel Settings modal
            SettingsSheet(
                visible = state.showSettingsSheet,
                originBounds = settingsMorphOrigin,
                isSyncing = state.isSyncingCatalog,
                onImportLocalJson = {
                    viewModel.setSettingsSheetVisible(false)
                    launchCoursePicker()
                },
                onSyncCatalog = { viewModel.syncOnlineCatalog() },
                onOpenTemplate = {
                    viewModel.setSettingsSheetVisible(false)
                    importMorphOrigin = settingsMorphOrigin
                    viewModel.setImportSheetVisible(true, initialTab = 1)
                },
                onOpenCourseLibrary = {
                    viewModel.setSettingsSheetVisible(false)
                    viewModel.setCourseSheetVisible(true)
                },
                onTestTts = {
                    ttsController.speak("Hello! Welcome to Bai Lian English.", false, "tts_test")
                },
                onOpenTtsSettings = {
                    EnglishTtsController.openTtsSettings(context)
                },
                onDismiss = { viewModel.setSettingsSheetVisible(false) }
            )

            // Rubber-band velocity-snapping LiquidGlass Course Library bottom sheet
            CourseLibrarySheet(
                visible = state.showCourseSheet,
                courses = state.courses,
                activeCourseId = state.activeCourse?.entity?.id,
                onSelectCourse = viewModel::selectCourse,
                onDeleteCourse = viewModel::deleteCourse,
                onRestoreBundled = viewModel::restoreBundledCourse,
                onOpenImport = {
                    viewModel.setCourseSheetVisible(false)
                    viewModel.selectTab(ActiveRoute.IMPORT)
                },
                onDismiss = { viewModel.setCourseSheetVisible(false) }
            )

            // Fluid-morphed Import / JSON Template modal
            ImportAndTemplateSheet(
                visible = state.showImportSheet,
                originBounds = importMorphOrigin,
                selectedTab = state.importTabIndex,
                onSelectTab = viewModel::setImportTab,
                onPickLocalFile = launchCoursePicker,
                onCopyTemplate = {
                    copyToClipboard(context, "百练 JSON 模板", CourseTemplateAndSeed.TEMPLATE_JSON)
                },
                onShareTemplate = {
                    shareText(context, "百练社区课程 JSON 模板", CourseTemplateAndSeed.TEMPLATE_JSON)
                },
                onDismiss = { viewModel.setImportSheetVisible(false) }
            )
        }
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun resolveDocumentDisplayName(context: Context, uri: android.net.Uri): String? {
    return runCatching {
        context.contentResolver.query(
            uri,
            arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull() ?: uri.lastPathSegment
}

private fun shareText(context: Context, subject: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, subject))
}
