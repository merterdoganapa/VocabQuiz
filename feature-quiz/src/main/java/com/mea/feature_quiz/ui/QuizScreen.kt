package com.mea.feature_quiz.ui

import com.mea.core_ui.components.AnswerSound
import com.mea.core_ui.components.MascotSessionMoment
import com.mea.core_ui.components.MascotGuide
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import com.mea.core_ui.components.Motion
import androidx.compose.ui.draw.drawBehind
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import com.mea.core_ui.components.breathe
import com.mea.core_ui.components.staggeredEntrance
import com.mea.core_ui.components.ambientBackground
import androidx.compose.animation.togetherWith
import com.mea.core_ui.components.LexiconLoading
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import com.mea.core_ui.theme.LexiconTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mea.core_data.R as CoreR
import java.util.Locale
import com.mea.core_ui.components.AnswerOption
import com.mea.core_ui.components.AnswerState
import com.mea.core_ui.components.ConfirmDialog
import com.mea.core_ui.components.LexiconButton
import com.mea.core_ui.components.LexiconCard
import com.mea.core_ui.components.LevelBadge
import com.mea.core_ui.components.LexiconProgressBar
import com.mea.core_data.session.QuizMode
import com.mea.core_ui.components.MessageState
import com.mea.core_ui.components.rememberSpeaker
import com.mea.core_ui.components.PartOfSpeechChip
import com.mea.core_ui.theme.Spacing
import com.mea.core_ui.theme.WordFontFamily

const val QUIZ_ROUTE = "quiz?$MODE_ARG=meaning"

fun quizRoute(mode: QuizMode) = "quiz?$MODE_ARG=${mode.wire}"

fun NavGraphBuilder.quizScreen(onExit: () -> Unit, onReview: () -> Unit = {}) {
    composable(
        route = "quiz?$MODE_ARG={$MODE_ARG}",
        arguments = listOf(navArgument(MODE_ARG) { type = NavType.StringType; defaultValue = QuizMode.Meaning.wire }),
    ) { QuizRoute(onExit = onExit, onReview = onReview) }
}

@Composable
fun QuizRoute(onExit: () -> Unit, onReview: () -> Unit = {}, viewModel: QuizViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    QuizScreen(
        state = state,
        onSelectAnswer = viewModel::selectAnswer,
        onNext = viewModel::nextQuestion,
        onComplete = viewModel::completeQuiz,
        onRetry = viewModel::load,
        onExit = onExit,
    )
    MascotGuide("quiz", CoreR.string.guide_quiz_title, CoreR.string.guide_quiz_text, ready = state.current != null && state.result == null)
    state.result?.let { result ->
        MascotSessionMoment(
            ratio = if (result.totalQuestions > 0) result.correctAnswers.toFloat() / result.totalQuestions else 0f,
            savedOffline = result.session?.savedOffline == true,
            progressSaved = result.progressSaved,
            xpGained = result.session?.xpGained ?: 0,
            onReview = onReview,
        )
    }
}

@Composable
fun QuizScreen(
    state: QuizUiState,
    onSelectAnswer: (Int) -> Unit,
    onNext: () -> Unit,
    onComplete: () -> Unit,
    onRetry: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize().ambientBackground(LexiconTheme.colors.accentQuiz).systemBarsPadding()) {
        when {
            state.result != null -> QuizResultScreen(state.result, onDone = onExit)

            state.isLoading -> CenteredSpinner()

            state.hasError -> MessageState(
                message = stringResource(CoreR.string.error_generic),
                actionText = stringResource(CoreR.string.retry),
                onAction = onRetry,
            )

            state.isEmpty -> MessageState(
                message = stringResource(CoreR.string.no_questions_available),
                actionText = stringResource(CoreR.string.back),
                onAction = onExit,
            )

            else -> QuestionContent(state, onSelectAnswer, onNext, onComplete, onExit)
        }
    }
}

@Composable
private fun CenteredSpinner() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        LexiconLoading(color = MaterialTheme.colorScheme.secondary, mascot = true)
    }
}

@Composable
private fun QuestionContent(
    state: QuizUiState,
    onSelectAnswer: (Int) -> Unit,
    onNext: () -> Unit,
    onComplete: () -> Unit,
    onExit: () -> Unit,
) {
    val question = state.current ?: return
    // The choice is only committed (and scored) when the learner presses "Check answer".
    var picked by remember(state.currentIndex) { mutableStateOf<Int?>(null) }
    var confirmExit by remember { mutableStateOf(false) }
    BackHandler { confirmExit = true }

    if (confirmExit) {
        ConfirmDialog(
            title = stringResource(CoreR.string.warning),
            message = stringResource(CoreR.string.exit_confirmation),
            confirmText = stringResource(CoreR.string.leave),
            dismissText = stringResource(CoreR.string.keep_going),
            onConfirm = onExit,
            onDismiss = { confirmExit = false },
        )
    }

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.md),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { confirmExit = true }) {
                    Icon(Icons.Rounded.Close, stringResource(CoreR.string.exit_session), modifier = Modifier.size(28.dp))
                }
                LexiconProgressBar(
                    progress = (state.currentIndex + 1f) / state.questions.size,
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.primary,
                    height = 16.dp,
                )
            }
            Spacer(Modifier.height(Spacing.xs))
            Text(
                stringResource(
                    CoreR.string.question_index_info,
                    (state.currentIndex + 1).toString(),
                    state.questions.size.toString(),
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Spacing.xs),
            )
            Spacer(Modifier.height(Spacing.md))

            // A new question slides in from the right while the previous one slides out to the left.
            // Each page is a snapshot, so the one sliding out keeps its own question and colours.
            androidx.compose.animation.AnimatedContent(
                targetState = QuizPage(state.currentIndex, question, state.selectedIndex, picked),
                contentKey = { it.index },
                transitionSpec = {
                    (slideInHorizontally(tween(420, easing = Motion.Arrive)) { it / 2 } + fadeIn(tween(260, delayMillis = 60)))
                        .togetherWith(slideOutHorizontally(tween(240, easing = Motion.Leave)) { -it / 2 } + fadeOut(tween(180)))
                        .using(androidx.compose.animation.SizeTransform(clip = false))
                },
                label = "question",
            ) { page ->
            val shown = page.question
            Column {
            LexiconCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        PartOfSpeechChip(shown.partOfSpeech)
                        LevelBadge(shown.level)
                    }
                    if (state.mode == QuizMode.Meaning) {
                        val speaker = rememberSpeaker()
                        Box(
                            Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f), CircleShape).clickable { speaker.speak(shown.word, Locale.US) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.VolumeUp, stringResource(CoreR.string.speak_word), tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(22.dp))
                        }
                    }
                }
                Spacer(Modifier.height(Spacing.md))
                when (state.mode) {
                    QuizMode.Cloze -> Text(
                        shown.clozeSentence.orEmpty(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )

                    QuizMode.Listening -> ListenPrompt(shown.word)

                    QuizMode.Meaning -> Text(
                        shown.word,
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = WordFontFamily),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(Spacing.xs))
                Text(
                    stringResource(
                        when (state.mode) {
                            QuizMode.Cloze -> CoreR.string.cloze_prompt
                            QuizMode.Listening -> CoreR.string.listening_prompt
                            QuizMode.Meaning -> CoreR.string.choose_the_correct_answer_from_the_options_below
                        },
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(Modifier.height(Spacing.lg))
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                shown.options.forEachIndexed { index, text ->
                    AnswerOption(
                        modifier = Modifier.staggeredEntrance(index + 1, "opt-${page.index}-$index"),
                        text = text,
                        letter = ('A' + index).toString(),
                        state = answerState(index, shown.correctIndex, page.selected, page.picked),
                        enabled = page.selected == null && page.index == state.currentIndex,
                        onClick = { picked = index },
                    )
                }
            }
            }
            }
            Spacer(Modifier.height(Spacing.md))
        }

        Column(Modifier.fillMaxWidth().padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            val answered = state.selectedIndex != null
            // Remembered so the panel keeps its colour and text while it slides away.
            val memory = remember { FeedbackMemory() }
            if (answered) {
                memory.correct = state.selectedIndex == question.correctIndex
                memory.answer = question.options.getOrNull(question.correctIndex).orEmpty()
            }
            AnswerSound(if (answered) state.selectedIndex == question.correctIndex else null)
            androidx.compose.animation.AnimatedVisibility(
                visible = answered,
                enter = slideInVertically(spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)) { it } + fadeIn() + expandVertically(),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(160)),
            ) {
                val correct = memory.correct
                FeedbackBanner(
                    correct = correct,
                    title = stringResource(if (correct) CoreR.string.quiz_feedback_correct else CoreR.string.quiz_feedback_wrong),
                    detail = if (correct) memory.answer else stringResource(CoreR.string.quiz_feedback_answer, memory.answer),
                )
            }
            when {
                !answered -> LexiconButton(
                    text = stringResource(CoreR.string.quiz_check),
                    onClick = { picked?.let(onSelectAnswer) },
                    enabled = picked != null,
                    modifier = Modifier.fillMaxWidth(),
                )
                state.isLastQuestion -> LexiconButton(
                    text = stringResource(CoreR.string.complete_quiz),
                    onClick = onComplete,
                    loading = state.isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                )
                else -> LexiconButton(
                    text = stringResource(CoreR.string.next_question),
                    onClick = onNext,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private data class QuizPage<Q>(val index: Int, val question: Q, val selected: Int?, val picked: Int?)

private class FeedbackMemory {
    var correct = false
    var answer = ""
}

/** Right or wrong, with the correct answer, shown above the continue button after checking. */
@Composable
private fun FeedbackBanner(correct: Boolean, title: String, detail: String) {
    val lexicon = LexiconTheme.colors
    val container = if (correct) lexicon.successContainer else lexicon.dangerContainer
    val tint = if (correct) lexicon.success else lexicon.danger
    Row(
        Modifier.fillMaxWidth().background(container, MaterialTheme.shapes.medium).padding(Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        com.mea.core_ui.components.Mascot(if (correct) com.mea.core_ui.components.MascotMood.Cheer else com.mea.core_ui.components.MascotMood.Sad, size = 56.dp)
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = tint)
            if (detail.isNotBlank()) Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

/** Before answering every option is idle; afterwards the right one turns green and a wrong pick red. */
private fun answerState(index: Int, correctIndex: Int, selectedIndex: Int?, picked: Int?): AnswerState = when {
    selectedIndex == null -> if (index == picked) AnswerState.Selected else AnswerState.Idle
    index == correctIndex -> AnswerState.Correct
    index == selectedIndex -> AnswerState.Wrong
    else -> AnswerState.Dimmed
}

/** Speaks the word on first show and whenever the button is pressed; the word itself stays hidden. */
@Composable
private fun ListenPrompt(word: String) {
    val speaker = rememberSpeaker()
    LaunchedEffect(word) {
        // The engine needs a moment to initialise on the first question.
        kotlinx.coroutines.delay(600)
        speaker.speak(word, Locale.US)
    }
    val ripple by rememberInfiniteTransition(label = "listen").animateFloat(
        0f, 1f, infiniteRepeatable(tween(1600, easing = LinearEasing)), label = "ripple",
    )
    val ringColor = MaterialTheme.colorScheme.primary
    Box(
        Modifier.fillMaxWidth().height(112.dp).drawBehind {
            for (i in 0..1) {
                val p = (ripple + i * 0.5f) % 1f
                drawCircle(ringColor.copy(alpha = 0.25f * (1f - p)), radius = 30.dp.toPx() + 30.dp.toPx() * p)
            }
        },
        contentAlignment = Alignment.Center,
    ) {
        IconButton(onClick = { speaker.speak(word, Locale.US) }, modifier = Modifier.size(72.dp).breathe(0.08f)) {
            Icon(
                Icons.Rounded.VolumeUp,
                contentDescription = stringResource(CoreR.string.speak_word),
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}
