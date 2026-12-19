package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GrammarPointJson
import com.example.data.PhraseJson
import com.example.data.QuizJson
import com.example.data.SentenceJson
import com.example.data.UnitItem
import com.example.tts.TtsUiState
import com.example.ui.components.AnnotatedSentenceText
import com.example.ui.components.AppleCapsuleShape
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassCircleButton
import com.example.ui.components.GlassTone
import com.example.ui.components.RubberBandBottomSheet
import com.example.ui.components.appleRoundedShape
import com.example.ui.components.liquidGlass
import com.example.ui.components.staggeredSlideIn
import com.example.ui.theme.EditorialSerifFamily
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorCrimsonSoft
import com.example.ui.theme.HairlineLight
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.Obsidian
import com.example.ui.theme.parseAccentColor
import kotlinx.coroutines.delay

private sealed interface LessonPhase {
    data class Study(val sentenceIndex: Int) : LessonPhase
    data class Quiz(val quiz: QuizJson, val isRetry: Boolean) : LessonPhase
    data class RetryIntro(val wrongCount: Int) : LessonPhase
    data object Summary : LessonPhase
}

private sealed interface QuizFeedbackState {
    data object Unchecked : QuizFeedbackState
    data class Checked(
        val isCorrect: Boolean,
        val answer: String,
        val explanation: String
    ) : QuizFeedbackState
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun LessonDetailScreen(
    unit: UnitItem,
    isReviewMode: Boolean,
    ttsState: TtsUiState,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleComplete: () -> Unit,
    onMarkCompleted: () -> Unit,
    onSaveNote: (String) -> Unit,
    onSpeak: (text: String, slow: Boolean, utteranceId: String) -> Unit,
    onRecordQuizScore: (score: Int, total: Int) -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    modifier: Modifier = Modifier
) {
    val accent = remember(unit.accentHex) { parseAccentColor(unit.accentHex) }
    val keyboardController = LocalSoftwareKeyboardController.current

    var noteDraft by remember(unit.courseId, unit.id) { mutableStateOf(unit.userNote) }
    LaunchedEffect(noteDraft) {
        if (noteDraft != unit.userNote) {
            delay(450)
            onSaveNote(noteDraft)
        }
    }

    val safeBack: () -> Unit = {
        if (noteDraft != unit.userNote) onSaveNote(noteDraft)
        onBack()
    }
    BackHandler(onBack = safeBack)

    var showNotesSheet by remember { mutableStateOf(false) }
    var showPhrasesSheet by remember { mutableStateOf(false) }

    val totalSentences = if (isReviewMode) 0 else unit.sentences.size
    val totalQuizzes = unit.quizzes.size
    val totalCoreSteps = (totalSentences + totalQuizzes).coerceAtLeast(1)

    var studyCursor by remember(unit.courseId, unit.id, isReviewMode) { mutableIntStateOf(0) }
    val quizQueue = remember(unit.courseId, unit.id, isReviewMode) {
        mutableStateListOf<QuizJson>().apply { addAll(unit.quizzes) }
    }
    val retryQueue = remember(unit.courseId, unit.id, isReviewMode) { mutableStateListOf<QuizJson>() }
    val attemptedFirstRoundIds = remember(unit.courseId, unit.id, isReviewMode) { mutableStateSetOf<String>() }
    val firstRoundCorrectIds = remember(unit.courseId, unit.id, isReviewMode) { mutableStateSetOf<String>() }

    var inRetryRound by remember(unit.courseId, unit.id, isReviewMode) { mutableStateOf(false) }
    var showingRetryIntro by remember(unit.courseId, unit.id, isReviewMode) { mutableStateOf(false) }
    var totalRetryAttempts by remember(unit.courseId, unit.id, isReviewMode) { mutableIntStateOf(0) }
    var masteredCount by remember(unit.courseId, unit.id, isReviewMode) { mutableIntStateOf(0) }
    var scoreRecorded by remember(unit.courseId, unit.id, isReviewMode) { mutableStateOf(false) }

    var selectedOption by remember { mutableStateOf<String?>(null) }
    var fillText by remember { mutableStateOf("") }
    var feedbackState by remember { mutableStateOf<QuizFeedbackState>(QuizFeedbackState.Unchecked) }
    var showGrammarHint by remember { mutableStateOf(false) }

    fun resetQuestionInput() {
        selectedOption = null
        fillText = ""
        feedbackState = QuizFeedbackState.Unchecked
        showGrammarHint = false
    }

    fun restartLesson() {
        studyCursor = 0
        quizQueue.clear()
        quizQueue.addAll(unit.quizzes)
        retryQueue.clear()
        attemptedFirstRoundIds.clear()
        firstRoundCorrectIds.clear()
        inRetryRound = false
        showingRetryIntro = false
        totalRetryAttempts = 0
        masteredCount = 0
        scoreRecorded = false
        resetQuestionInput()
    }

    val phase: LessonPhase = when {
        studyCursor < totalSentences -> LessonPhase.Study(studyCursor)
        showingRetryIntro -> LessonPhase.RetryIntro(retryQueue.size)
        quizQueue.isNotEmpty() -> LessonPhase.Quiz(quizQueue.first(), isRetry = inRetryRound)
        retryQueue.isNotEmpty() -> LessonPhase.RetryIntro(retryQueue.size)
        else -> LessonPhase.Summary
    }

    LaunchedEffect(phase) {
        if (phase is LessonPhase.Summary && !scoreRecorded && totalQuizzes > 0) {
            scoreRecorded = true
            onRecordQuizScore(firstRoundCorrectIds.size, totalQuizzes)
        }
    }

    val targetProgress = when (phase) {
        is LessonPhase.Study -> (studyCursor + 1).toFloat() / totalCoreSteps.toFloat()
        is LessonPhase.Quiz -> if (inRetryRound) {
            ((totalSentences + masteredCount).toFloat() / totalCoreSteps.toFloat()).coerceIn(0f, 0.99f)
        } else {
            ((totalSentences + masteredCount + 0.35f).toFloat() / totalCoreSteps.toFloat()).coerceIn(0f, 0.99f)
        }
        is LessonPhase.RetryIntro -> ((totalSentences + masteredCount).toFloat() / totalCoreSteps.toFloat()).coerceIn(0.15f, 0.96f)
        is LessonPhase.Summary -> 1f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress.coerceIn(0.05f, 1f),
        animationSpec = spring(dampingRatio = 0.85f),
        label = "lesson_progress"
    )

    val sharedKey = "unit_card_${unit.courseId}_${unit.id}"
    val sharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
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
                clipInOverlayDuringTransition = OverlayClip(appleRoundedShape(28.dp))
            )
        }
    } else Modifier

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(sharedModifier)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xD8ECEFF3),
                        Color(0xDCE3E7EC),
                        Color(0xE0D9DEE5)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Minimal translucent Apple top bar with progress pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassCircleButton(
                    onClick = safeBack,
                    contentDescription = stringResource(R.string.cd_back_to_deck),
                    size = 48.dp,
                    showShadow = false,
                    modifier = Modifier.testTag("detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = InkPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(AppleCapsuleShape)
                            .background(Color(0x200E1014))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress)
                                .height(6.dp)
                                .clip(AppleCapsuleShape)
                                .background(Obsidian)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "${unit.badgeTop}${unit.badgeBottom} · ${unit.title}",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (isReviewMode) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0x1E0E1014))
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VisibilityOff,
                                        contentDescription = null,
                                        tint = Obsidian,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "复习",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Obsidian,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        val counterText = when (phase) {
                            is LessonPhase.Study -> "精讲 ${studyCursor + 1}/$totalSentences"
                            is LessonPhase.Quiz -> if (inRetryRound) {
                                "重练·剩 ${quizQueue.size + retryQueue.size}"
                            } else {
                                "${if (isReviewMode) "复习" else "测验"} ${masteredCount + 1}/$totalQuizzes"
                            }
                            is LessonPhase.RetryIntro -> "错题待重练"
                            is LessonPhase.Summary -> "全部完成"
                        }
                        Text(
                            text = counterText,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkPrimary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }

                if (!isReviewMode && unit.phrases.isNotEmpty()) {
                    GlassCircleButton(
                        onClick = { showPhrasesSheet = true },
                        contentDescription = "拓展表达",
                        size = 48.dp,
                        showShadow = false,
                        modifier = Modifier.testTag("open_phrases_sheet_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = InkPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                GlassCircleButton(
                    onClick = { showNotesSheet = true },
                    contentDescription = stringResource(R.string.label_my_notes),
                    size = 48.dp,
                    showShadow = false,
                    modifier = Modifier.testTag("open_notes_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.EditNote,
                        contentDescription = null,
                        tint = if (noteDraft.isNotBlank()) Obsidian else InkSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                GlassCircleButton(
                    onClick = onToggleBookmark,
                    contentDescription = stringResource(R.string.cd_toggle_bookmark),
                    size = 48.dp,
                    tone = if (unit.isBookmarked) GlassTone.Obsidian else GlassTone.Clear,
                    showShadow = false,
                    modifier = Modifier.testTag("detail_bookmark_button")
                ) {
                    Icon(
                        imageVector = if (unit.isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        tint = if (unit.isBookmarked) Color.White else InkSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            // Main step canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                AnimatedContent(
                    targetState = phase,
                    transitionSpec = {
                        (slideInHorizontally(initialOffsetX = { it / 3 }) + fadeIn()) togetherWith
                            (slideOutHorizontally(targetOffsetX = { -it / 3 }) + fadeOut())
                    },
                    label = "lesson_step_content",
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxSize()
                ) { currentPhase ->
                    when (currentPhase) {
                        is LessonPhase.Study -> {
                            val sentence = unit.sentences[currentPhase.sentenceIndex]
                            val linkedGrammar = remember(sentence, unit.grammarPoints) {
                                val ids = sentence.segments.mapNotNull { it.grammarId }.toSet()
                                unit.grammarPoints.filter { it.id in ids }.ifEmpty {
                                    if (currentPhase.sentenceIndex == 0) unit.grammarPoints else emptyList()
                                }
                            }
                            StudyStepView(
                                unit = unit,
                                sentence = sentence,
                                grammarPoints = linkedGrammar,
                                accent = accent,
                                ttsState = ttsState,
                                onSpeak = onSpeak,
                                isLastStudy = currentPhase.sentenceIndex == totalSentences - 1,
                                hasQuizAfter = totalQuizzes > 0,
                                onContinue = {
                                    studyCursor += 1
                                    resetQuestionInput()
                                }
                            )
                        }

                        is LessonPhase.Quiz -> {
                            val quiz = currentPhase.quiz
                            val matchedGrammar = if (isReviewMode) {
                                null
                            } else {
                                remember(quiz, unit.grammarPoints) {
                                    resolveGrammarForQuiz(quiz, unit.grammarPoints)
                                }
                            }
                            val canCheck = if (quiz.type == "fill") {
                                fillText.isNotBlank()
                            } else {
                                selectedOption != null
                            }

                            QuizStepView(
                                quiz = quiz,
                                isRetry = currentPhase.isRetry,
                                isReviewMode = isReviewMode,
                                matchedGrammar = matchedGrammar,
                                showGrammarHint = showGrammarHint && !isReviewMode,
                                selectedOption = selectedOption,
                                fillText = fillText,
                                feedbackState = feedbackState,
                                canCheck = canCheck,
                                accent = accent,
                                ttsState = ttsState,
                                onToggleGrammarHint = {
                                    if (!isReviewMode) showGrammarHint = !showGrammarHint
                                },
                                onSelectOption = {
                                    if (feedbackState is QuizFeedbackState.Unchecked) selectedOption = it
                                },
                                onFillChange = {
                                    if (feedbackState is QuizFeedbackState.Unchecked) fillText = it
                                },
                                onSpeak = onSpeak,
                                onCheck = {
                                    keyboardController?.hide()
                                    val userVal = if (quiz.type == "fill") {
                                        fillText.trim()
                                    } else {
                                        selectedOption.orEmpty().trim()
                                    }
                                    val correct = userVal.equals(quiz.answer.trim(), ignoreCase = true)
                                    feedbackState = QuizFeedbackState.Checked(
                                        isCorrect = correct,
                                        answer = quiz.answer,
                                        explanation = quiz.explanation
                                    )
                                    if (!inRetryRound && attemptedFirstRoundIds.add(quiz.id)) {
                                        if (correct) firstRoundCorrectIds.add(quiz.id)
                                    } else if (inRetryRound) {
                                        totalRetryAttempts += 1
                                    }
                                },
                                onNextAfterFeedback = {
                                    val checked = feedbackState as? QuizFeedbackState.Checked
                                    val wasCorrect = checked?.isCorrect == true
                                    if (quizQueue.isNotEmpty()) {
                                        val finished = quizQueue.removeAt(0)
                                        if (wasCorrect) {
                                            masteredCount += 1
                                        } else {
                                            retryQueue.add(finished)
                                        }
                                    }
                                    if (quizQueue.isEmpty() && retryQueue.isNotEmpty()) {
                                        showingRetryIntro = true
                                    }
                                    resetQuestionInput()
                                }
                            )
                        }

                        is LessonPhase.RetryIntro -> {
                            RetryIntroView(
                                wrongCount = currentPhase.wrongCount,
                                onStartRetry = {
                                    quizQueue.addAll(retryQueue)
                                    retryQueue.clear()
                                    inRetryRound = true
                                    showingRetryIntro = false
                                    resetQuestionInput()
                                }
                            )
                        }

                        is LessonPhase.Summary -> {
                            LessonSummaryView(
                                unit = unit,
                                isReviewMode = isReviewMode,
                                firstRoundCorrect = firstRoundCorrectIds.size,
                                totalQuizzes = totalQuizzes,
                                retryAttempts = totalRetryAttempts,
                                onCompleteAndBack = {
                                    onMarkCompleted()
                                    safeBack()
                                },
                                onRestart = { restartLesson() },
                                onOpenNotes = { showNotesSheet = true }
                            )
                        }
                    }
                }
            }
        }

        // Rubber-band physics LiquidGlass bottom sheet for Notes
        RubberBandBottomSheet(
            visible = showNotesSheet,
            onDismiss = { showNotesSheet = false },
            initialFraction = 0.56f,
            expandedFraction = 0.88f
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.EditNote, contentDescription = null, tint = Obsidian)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.label_my_notes),
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(appleRoundedShape(20.dp))
                        .background(Color(0x160E1014))
                        .border(0.8.dp, Color(0x36FFFFFF), appleRoundedShape(20.dp))
                        .padding(16.dp)
                ) {
                    BasicTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        cursorBrush = SolidColor(Obsidian),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = InkPrimary),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("unit_note_input")
                    )
                }
            }
        }

        // Rubber-band physics LiquidGlass bottom sheet for Phrases
        RubberBandBottomSheet(
            visible = showPhrasesSheet,
            onDismiss = { showPhrasesSheet = false },
            initialFraction = 0.60f,
            expandedFraction = 0.90f
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "本单元拓展表达",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary
                )
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(unit.phrases, key = { _, it -> it.id }) { idx, phrase ->
                        PhraseRowCard(
                            phrase = phrase,
                            ttsState = ttsState,
                            onSpeak = onSpeak,
                            modifier = Modifier.staggeredSlideIn(idx, showPhrasesSheet)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyStepView(
    unit: UnitItem,
    sentence: SentenceJson,
    grammarPoints: List<GrammarPointJson>,
    accent: Color,
    ttsState: TtsUiState,
    onSpeak: (text: String, slow: Boolean, utteranceId: String) -> Unit,
    isLastStudy: Boolean,
    hasQuizAfter: Boolean,
    onContinue: () -> Unit
) {
    var selectedGrammarId by remember(sentence.id) {
        mutableStateOf(grammarPoints.firstOrNull()?.id)
    }
    val activeGrammar = remember(selectedGrammarId, grammarPoints) {
        grammarPoints.firstOrNull { it.id == selectedGrammarId }
    }

    val normalId = "sent_${sentence.id}_n"
    val slowId = "sent_${sentence.id}_s"
    val isSpeakingNormal = ttsState.activeUtteranceId == normalId
    val isSpeakingSlow = ttsState.activeUtteranceId == slowId

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (unit.summary.isNotBlank()) {
                Text(
                    text = unit.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
            }

            GlassCard(
                cornerRadius = 28.dp,
                tone = GlassTone.Frost,
                blurRadius = 22.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AnnotatedSentenceText(
                        segments = sentence.segments,
                        accentColor = accent,
                        selectedGrammarId = selectedGrammarId,
                        fontSize = 26.sp,
                        lineHeight = 38.sp,
                        interactive = true,
                        onGrammarClick = { selectedGrammarId = it }
                    )
                    if (sentence.zh.isNotBlank()) {
                        Text(
                            text = sentence.zh,
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkSecondary
                        )
                    }
                    HorizontalDivider(color = HairlineLight)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TtsPillButton(
                            label = if (isSpeakingNormal) "停止" else "朗读",
                            icon = if (isSpeakingNormal) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            active = isSpeakingNormal,
                            onClick = { onSpeak(sentence.en, false, normalId) },
                            testTag = "speak_normal_${sentence.id}"
                        )
                        TtsPillButton(
                            label = if (isSpeakingSlow) "停止" else "慢速 0.7x",
                            icon = if (isSpeakingSlow) Icons.Default.Stop else Icons.Default.SlowMotionVideo,
                            active = isSpeakingSlow,
                            onClick = { onSpeak(sentence.en, true, slowId) },
                            testTag = "speak_slow_${sentence.id}"
                        )
                    }
                }
            }

            if (grammarPoints.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "核心语法",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = InkPrimary
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        grammarPoints.forEach { gp ->
                            val isSelected = gp.id == selectedGrammarId
                            GlassButton(
                                onClick = { selectedGrammarId = gp.id },
                                tone = if (isSelected) GlassTone.Obsidian else GlassTone.Clear,
                                showShadow = false,
                                horizontalPadding = 14.dp,
                                verticalPadding = 8.dp,
                                minHeight = 48.dp
                            ) {
                                Text(
                                    text = gp.tag,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = activeGrammar != null,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        activeGrammar?.let { gp ->
                            GrammarDetailCard(
                                grammar = gp,
                                ttsState = ttsState,
                                onSpeak = onSpeak
                            )
                        }
                    }
                }
            }
        }

        // Translucent floating action bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            GlassButton(
                onClick = onContinue,
                tone = GlassTone.Obsidian,
                minHeight = 54.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("study_continue_button")
            ) {
                Text(
                    text = when {
                        !isLastStudy -> "继续下一句"
                        hasQuizAfter -> "开始闯关测验"
                        else -> "完成本单元学习"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun QuizStepView(
    quiz: QuizJson,
    isRetry: Boolean,
    isReviewMode: Boolean,
    matchedGrammar: GrammarPointJson?,
    showGrammarHint: Boolean,
    selectedOption: String?,
    fillText: String,
    feedbackState: QuizFeedbackState,
    canCheck: Boolean,
    accent: Color,
    ttsState: TtsUiState,
    onToggleGrammarHint: () -> Unit,
    onSelectOption: (String) -> Unit,
    onFillChange: (String) -> Unit,
    onSpeak: (text: String, slow: Boolean, utteranceId: String) -> Unit,
    onCheck: () -> Unit,
    onNextAfterFeedback: () -> Unit
) {
    val checkedSnapshot = feedbackState as? QuizFeedbackState.Checked
    val isChecked = checkedSnapshot != null
    val isCorrectNow = checkedSnapshot?.isCorrect == true

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isRetry) {
                    Box(
                        modifier = Modifier
                            .clip(AppleCapsuleShape)
                            .background(Color(0x220E1014))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Replay, contentDescription = null, tint = Obsidian, modifier = Modifier.size(13.dp))
                            Text(
                                text = "错题重练",
                                style = MaterialTheme.typography.labelSmall,
                                color = Obsidian,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(AppleCapsuleShape)
                        .background(Color(0x160E1014))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (quiz.type == "fill") "填空题" else "单选题",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                if (!isReviewMode && matchedGrammar != null) {
                    GlassButton(
                        onClick = onToggleGrammarHint,
                        tone = if (showGrammarHint) GlassTone.Obsidian else GlassTone.Clear,
                        showShadow = false,
                        horizontalPadding = 12.dp,
                        verticalPadding = 6.dp,
                        minHeight = 48.dp,
                        modifier = Modifier.testTag("quiz_grammar_hint_chip")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "注释：${matchedGrammar.tag}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                } else if (isReviewMode) {
                    Text(
                        text = "无注释挑战",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkTertiary
                    )
                }
            }

            AnimatedVisibility(
                visible = !isReviewMode && showGrammarHint && matchedGrammar != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                matchedGrammar?.let { gp ->
                    GrammarDetailCard(
                        grammar = gp,
                        ttsState = ttsState,
                        onSpeak = onSpeak
                    )
                }
            }

            val (instructionLine, sentenceLine) = remember(quiz.prompt) {
                splitPromptIntoTwoLines(quiz.prompt)
            }

            if (quiz.type == "fill") {
                Text(
                    text = instructionLine,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkSecondary,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
                InlineFillBlankCard(
                    quizId = quiz.id,
                    sentenceTemplate = sentenceLine ?: "___",
                    zhTranslation = quiz.zh,
                    value = fillText,
                    answer = quiz.answer,
                    accent = accent,
                    isChecked = isChecked,
                    isCorrect = isCorrectNow,
                    ttsState = ttsState,
                    onValueChange = onFillChange,
                    onDone = { if (canCheck && !isChecked) onCheck() },
                    onSpeak = onSpeak
                )
            } else {
                if (sentenceLine != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = instructionLine,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkSecondary,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                        GlassCard(
                            cornerRadius = 24.dp,
                            tone = GlassTone.Frost,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = sentenceLine,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = EditorialSerifFamily,
                                    fontSize = 23.sp,
                                    lineHeight = 34.sp
                                ),
                                color = InkPrimary,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)
                            )
                        }
                    }
                } else {
                    Text(
                        text = quiz.prompt,
                        style = MaterialTheme.typography.headlineSmall,
                        lineHeight = 30.sp,
                        color = InkPrimary,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    quiz.options.forEachIndexed { idx, option ->
                        val picked = selectedOption == option
                        val isCorrectOption = option.equals(quiz.answer.trim(), ignoreCase = true)
                        val tone = when {
                            isChecked && isCorrectOption -> GlassTone.Obsidian
                            isChecked && picked && !isCorrectNow -> GlassTone.Frost
                            picked -> GlassTone.Obsidian
                            else -> GlassTone.Clear
                        }
                        val tintOverride = when {
                            isChecked && picked && !isCorrectNow -> ErrorCrimsonSoft
                            else -> null
                        }
                        val fg = when {
                            isChecked && isCorrectOption -> Color.White
                            isChecked && picked && !isCorrectNow -> ErrorCrimson
                            picked -> Color.White
                            else -> InkPrimary
                        }
                        val letter = ('A' + idx).toString()

                        GlassCard(
                            cornerRadius = 20.dp,
                            tone = tone,
                            showShadow = false,
                            useBackdrop = false,
                            tintOverride = tintOverride,
                            onClick = if (!isChecked) ({ onSelectOption(option) }) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .staggeredSlideIn(idx, quiz.id, fromOffsetDp = 18.dp, staggerMs = 38L)
                                .testTag("quiz_option_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isChecked && isCorrectOption -> Color.White.copy(alpha = 0.22f)
                                                isChecked && picked && !isCorrectNow -> ErrorCrimson.copy(alpha = 0.16f)
                                                picked -> Color.White.copy(alpha = 0.22f)
                                                else -> Color(0x180E1014)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = letter,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = fg
                                    )
                                }
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = fg,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isChecked && isCorrectOption) {
                                    Icon(Icons.Default.Check, contentDescription = "正确答案", tint = Color.White, modifier = Modifier.size(19.dp))
                                } else if (isChecked && picked && !isCorrectNow) {
                                    Icon(Icons.Default.Close, contentDescription = "选择错误", tint = ErrorCrimson, modifier = Modifier.size(19.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        AnimatedContent(
            targetState = feedbackState,
            transitionSpec = {
                (slideInVertically { it / 2 } + fadeIn()) togetherWith
                    (slideOutVertically { it / 2 } + fadeOut())
            },
            label = "quiz_bottom_feedback"
        ) { snap ->
            when (snap) {
                is QuizFeedbackState.Unchecked -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        GlassButton(
                            onClick = onCheck,
                            enabled = canCheck,
                            tone = GlassTone.Obsidian,
                            minHeight = 54.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_check_button")
                        ) {
                            Text(
                                text = "检查",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                is QuizFeedbackState.Checked -> {
                    val statusColor = if (snap.isCorrect) Obsidian else ErrorCrimson
                    val tint = if (snap.isCorrect) Color(0x9EF5F6F8) else Color(0xC8F7ECEC)
                    GlassCard(
                        cornerRadius = 28.dp,
                        tone = GlassTone.Frost,
                        tintOverride = tint,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (snap.isCorrect) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = statusColor,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = if (snap.isCorrect) "回答正确" else "再想想 · 已记入错题重练",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = statusColor
                                )
                            }
                            if (!snap.isCorrect) {
                                Text(
                                    text = "参考答案：${snap.answer}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = InkPrimary
                                )
                            }
                            if (snap.explanation.isNotBlank()) {
                                Text(
                                    text = snap.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkPrimary
                                )
                            }
                            GlassButton(
                                onClick = onNextAfterFeedback,
                                tone = GlassTone.Obsidian,
                                tintOverride = if (snap.isCorrect) null else ErrorCrimson.copy(alpha = 0.88f),
                                minHeight = 50.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_next_button")
                            ) {
                                Text(
                                    text = if (snap.isCorrect) "下一题" else "继续",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RetryIntroView(
    wrongCount: Int,
    onStartRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        GlassCard(
            cornerRadius = 30.dp,
            tone = GlassTone.Frost,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color(0x160E1014)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Replay,
                        contentDescription = null,
                        tint = Obsidian,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Text(
                    text = "错题重练",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                GlassButton(
                    onClick = onStartRetry,
                    tone = GlassTone.Obsidian,
                    minHeight = 52.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_retry_round_button")
                ) {
                    Text("开始错题重练（$wrongCount 题）", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun LessonSummaryView(
    unit: UnitItem,
    isReviewMode: Boolean,
    firstRoundCorrect: Int,
    totalQuizzes: Int,
    retryAttempts: Int,
    onCompleteAndBack: () -> Unit,
    onRestart: () -> Unit,
    onOpenNotes: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .liquidGlass(
                    shape = CircleShape,
                    tone = GlassTone.Obsidian,
                    blurRadius = 18.dp,
                    showShadow = true
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(38.dp)
            )
        }
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = if (isReviewMode) "复习完成" else "本单元已完成",
            style = MaterialTheme.typography.headlineSmall,
            color = InkPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = unit.title,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary
        )

        if (totalQuizzes > 0) {
            Spacer(modifier = Modifier.height(22.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SummaryStatCard(
                    label = "首次答对",
                    value = "$firstRoundCorrect / $totalQuizzes",
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    label = "错题重练",
                    value = if (retryAttempts == 0) "一次全对" else "$retryAttempts 次",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
        GlassButton(
            onClick = onCompleteAndBack,
            tone = GlassTone.Obsidian,
            minHeight = 54.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("summary_complete_button")
        ) {
            Text(
                text = if (unit.isCompleted || isReviewMode) "返回选课台" else "完成打卡并解锁下一单元",
                style = MaterialTheme.typography.labelLarge
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            GlassButton(
                onClick = onRestart,
                tone = GlassTone.Clear,
                showShadow = false,
                modifier = Modifier.weight(1f)
            ) {
                Text("再练一遍", style = MaterialTheme.typography.labelLarge)
            }
            GlassButton(
                onClick = onOpenNotes,
                tone = GlassTone.Clear,
                showShadow = false,
                modifier = Modifier.weight(1f)
            ) {
                Text("写笔记", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    GlassCard(
        cornerRadius = 22.dp,
        tone = GlassTone.Frost,
        showShadow = false,
        useBackdrop = false,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = InkPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary
            )
        }
    }
}

@Composable
private fun GrammarDetailCard(
    grammar: GrammarPointJson,
    ttsState: TtsUiState,
    onSpeak: (text: String, slow: Boolean, utteranceId: String) -> Unit
) {
    val exId = "gram_${grammar.id}"
    val isSpeaking = ttsState.activeUtteranceId == exId

    GlassCard(
        cornerRadius = 24.dp,
        tone = GlassTone.Frost,
        showShadow = false,
        useBackdrop = false,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x1A0E1014))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = grammar.tag,
                        style = MaterialTheme.typography.labelSmall,
                        color = Obsidian,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = grammar.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = InkPrimary
                )
            }
            Text(
                text = grammar.explanation,
                style = MaterialTheme.typography.bodyMedium,
                color = InkPrimary
            )
            if (grammar.exampleEn.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x140E1014))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = grammar.exampleEn,
                            fontFamily = EditorialSerifFamily,
                            fontSize = 15.sp,
                            color = InkPrimary
                        )
                        if (grammar.exampleZh.isNotBlank()) {
                            Text(
                                text = grammar.exampleZh,
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                        }
                    }
                    IconButton(onClick = { onSpeak(grammar.exampleEn, false, exId) }) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = stringResource(R.string.cd_speak_normal),
                            tint = Obsidian
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PhraseRowCard(
    phrase: PhraseJson,
    ttsState: TtsUiState,
    onSpeak: (text: String, slow: Boolean, utteranceId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val speakId = "phrase_${phrase.id}"
    val isSpeaking = ttsState.activeUtteranceId == speakId
    GlassCard(
        cornerRadius = 20.dp,
        tone = GlassTone.Clear,
        showShadow = false,
        useBackdrop = false,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = phrase.en,
                    fontFamily = EditorialSerifFamily,
                    fontSize = 17.sp,
                    color = InkPrimary
                )
                Text(
                    text = phrase.zh,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
                if (phrase.note.isNotBlank()) {
                    Text(
                        text = phrase.note,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkTertiary
                    )
                }
            }
            IconButton(onClick = { onSpeak(phrase.en, false, speakId) }) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = stringResource(R.string.cd_speak_normal),
                    tint = Obsidian
                )
            }
        }
    }
}

@Composable
private fun TtsPillButton(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    GlassButton(
        onClick = onClick,
        tone = if (active) GlassTone.Obsidian else GlassTone.Clear,
        showShadow = false,
        horizontalPadding = 14.dp,
        verticalPadding = 8.dp,
        minHeight = 48.dp,
        modifier = Modifier.testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

private fun splitPromptIntoTwoLines(prompt: String): Pair<String, String?> {
    val trimmed = prompt.trim()
    val cnIdx = trimmed.indexOf('：')
    if (cnIdx > 0 && cnIdx < trimmed.lastIndex) {
        val left = trimmed.substring(0, cnIdx).trim()
        val right = trimmed.substring(cnIdx + 1).trim()
        if (right.isNotEmpty() && (right.contains("___") || right.any { it in 'a'..'z' || it in 'A'..'Z' })) {
            return left to right
        }
    }
    val enIdx = trimmed.indexOf(':')
    if (enIdx > 0 && enIdx < trimmed.lastIndex) {
        val left = trimmed.substring(0, enIdx).trim()
        val right = trimmed.substring(enIdx + 1).trim()
        if (right.isNotEmpty() && right.contains("___")) {
            return left to right
        }
    }
    return trimmed to null
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InlineFillBlankCard(
    quizId: String,
    sentenceTemplate: String,
    zhTranslation: String?,
    value: String,
    answer: String,
    accent: Color,
    isChecked: Boolean,
    isCorrect: Boolean,
    ttsState: TtsUiState,
    onValueChange: (String) -> Unit,
    onDone: () -> Unit,
    onSpeak: (text: String, slow: Boolean, utteranceId: String) -> Unit
) {
    val focusRequester = remember(quizId) { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var isFocused by remember(quizId) { mutableStateOf(false) }

    val blankIdx = sentenceTemplate.indexOf("___")
    val beforeRaw = if (blankIdx >= 0) sentenceTemplate.substring(0, blankIdx) else sentenceTemplate
    val afterRaw = if (blankIdx >= 0) sentenceTemplate.substring(blankIdx + 3) else ""

    val punctMatch = Regex("^([,.;:!?]+)(.*)$").find(afterRaw)
    val attachedPunct = punctMatch?.groupValues?.get(1).orEmpty()
    val afterWordsRaw = if (punctMatch != null) punctMatch.groupValues[2] else afterRaw

    val beforeTokens = remember(beforeRaw) {
        beforeRaw.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    }
    val afterTokens = remember(afterWordsRaw) {
        afterWordsRaw.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    }

    val blankWidth = remember(value, answer) {
        val charCount = maxOf(value.length, answer.trim().length, 3)
        (charCount * 14 + 22).coerceIn(66, 224).dp
    }

    val underlineColor = when {
        isChecked && isCorrect -> Obsidian
        isChecked && !isCorrect -> ErrorCrimson
        isFocused -> Obsidian
        else -> InkTertiary.copy(alpha = 0.72f)
    }
    val textColor = when {
        isChecked && isCorrect -> Obsidian
        isChecked && !isCorrect -> ErrorCrimson
        else -> accent
    }

    val completedSentence = remember(sentenceTemplate, answer) {
        if (sentenceTemplate.contains("___")) {
            sentenceTemplate.replace("___", answer.trim())
        } else {
            answer.trim()
        }
    }
    val speakId = "quiz_fill_ans_$quizId"
    val isSpeaking = ttsState.activeUtteranceId == speakId

    val sentenceTextStyle = TextStyle(
        fontFamily = EditorialSerifFamily,
        fontSize = 24.sp,
        lineHeight = 36.sp,
        color = InkPrimary,
        fontWeight = FontWeight.Normal
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GlassCard(
            cornerRadius = 26.dp,
            tone = GlassTone.Frost,
            onClick = if (!isChecked) {
                {
                    focusRequester.requestFocus()
                    keyboardController?.show()
                }
            } else null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    beforeTokens.forEach { token ->
                        Text(text = token, style = sentenceTextStyle, modifier = Modifier.alignByBaseline())
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.alignByBaseline()
                    ) {
                        BasicTextField(
                            value = value,
                            onValueChange = onValueChange,
                            enabled = !isChecked,
                            singleLine = true,
                            cursorBrush = SolidColor(Obsidian),
                            textStyle = sentenceTextStyle.copy(
                                color = textColor,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            ),
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Done,
                                capitalization = KeyboardCapitalization.None
                            ),
                            keyboardActions = KeyboardActions(onDone = { onDone() }),
                            decorationBox = { innerTextField ->
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .drawBehind {
                                            val strokePx = (if (isFocused || isChecked) 2.2.dp else 1.5.dp).toPx()
                                            val y = size.height - 2.dp.toPx()
                                            drawLine(
                                                color = underlineColor,
                                                start = Offset(0f, y),
                                                end = Offset(size.width, y),
                                                strokeWidth = strokePx
                                            )
                                        }
                                        .padding(horizontal = 4.dp)
                                ) {
                                    innerTextField()
                                }
                            },
                            modifier = Modifier
                                .width(blankWidth)
                                .alignByBaseline()
                                .focusRequester(focusRequester)
                                .onFocusChanged { isFocused = it.isFocused }
                                .testTag("quiz_fill_input")
                        )
                        if (attachedPunct.isNotEmpty()) {
                            Text(text = attachedPunct, style = sentenceTextStyle, modifier = Modifier.alignByBaseline())
                        }
                    }
                    afterTokens.forEach { token ->
                        Text(text = token, style = sentenceTextStyle, modifier = Modifier.alignByBaseline())
                    }
                }

                if (!zhTranslation.isNullOrBlank()) {
                    HorizontalDivider(color = HairlineLight)
                    Text(
                        text = zhTranslation,
                        style = MaterialTheme.typography.bodyLarge,
                        color = InkSecondary
                    )
                }

                AnimatedVisibility(visible = isChecked) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (!isCorrect) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x180E1014))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "参考：${answer.trim()}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Obsidian,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        TtsPillButton(
                            label = if (isSpeaking) "停止" else "听整句",
                            icon = if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            active = isSpeaking,
                            onClick = { onSpeak(completedSentence, false, speakId) },
                            testTag = "speak_fill_completed_$quizId"
                        )
                    }
                }
            }
        }
    }
}

private fun resolveGrammarForQuiz(
    quiz: QuizJson,
    grammarPoints: List<GrammarPointJson>
): GrammarPointJson? {
    if (grammarPoints.isEmpty()) return null
    val explicitId = quiz.grammarId
    if (!explicitId.isNullOrBlank()) {
        grammarPoints.firstOrNull { it.id == explicitId }?.let { return it }
    }
    val haystack = "${quiz.prompt} ${quiz.answer} ${quiz.explanation}".lowercase()
    return grammarPoints.maxByOrNull { gp ->
        var score = 0
        if (haystack.contains(gp.tag.lowercase())) score += 3
        gp.title.lowercase()
            .split(Regex("[^a-z0-9\\u4e00-\\u9fa5]+"))
            .filter { it.length >= 2 }
            .forEach { token -> if (haystack.contains(token)) score += 2 }
        score
    }?.takeIf { gp ->
        haystack.contains(gp.tag.lowercase()) ||
            gp.title.lowercase()
                .split(Regex("[^a-z0-9\\u4e00-\\u9fa5]+"))
                .any { it.length >= 2 && haystack.contains(it) }
    } ?: grammarPoints.firstOrNull()
}
