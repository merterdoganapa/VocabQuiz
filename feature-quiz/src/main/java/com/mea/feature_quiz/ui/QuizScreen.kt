package com.mea.feature_quiz.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.navigation.compose.composable
import com.mea.core_data.R as CoreR
import com.mea.core_ui.components.AnswerOption
import com.mea.core_ui.components.AnswerState
import com.mea.core_ui.components.ConfirmDialog
import com.mea.core_ui.components.LexiconButton
import com.mea.core_ui.components.LexiconCard
import com.mea.core_ui.components.LevelBadge
import com.mea.core_ui.components.LexiconProgressBar
import com.mea.core_ui.components.MessageState
import com.mea.core_ui.components.PartOfSpeechChip
import com.mea.core_ui.theme.Spacing
import com.mea.core_ui.theme.WordFontFamily

const val QUIZ_ROUTE = "quiz"

fun NavGraphBuilder.quizScreen(onExit: () -> Unit) {
    composable(QUIZ_ROUTE) { QuizRoute(onExit = onExit) }
}

@Composable
fun QuizRoute(onExit: () -> Unit, viewModel: QuizViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    QuizScreen(
        state = state,
        onSelectAnswer = viewModel::selectAnswer,
        onNext = viewModel::nextQuestion,
        onComplete = viewModel::completeQuiz,
        onRetry = viewModel::load,
        onExit = onExit,
    )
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
    Box(modifier.fillMaxSize().systemBarsPadding()) {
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
        CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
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
    var confirmExit by remember { mutableStateOf(false) }
    BackHandler { confirmExit = true }

    if (confirmExit) {
        ConfirmDialog(
            title = stringResource(CoreR.string.warning),
            message = stringResource(CoreR.string.exit_confirmation),
            confirmText = stringResource(CoreR.string.leave),
            dismissText = stringResource(CoreR.string.cancel),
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
                    Icon(Icons.Rounded.Close, stringResource(CoreR.string.exit_session))
                }
                LexiconProgressBar(
                    progress = (state.currentIndex + 1f) / state.questions.size,
                    modifier = Modifier.weight(1f),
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

            LexiconCard(Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    PartOfSpeechChip(question.partOfSpeech)
                    LevelBadge(question.level)
                }
                Spacer(Modifier.height(Spacing.md))
                Text(
                    question.word,
                    style = MaterialTheme.typography.displaySmall.copy(fontFamily = WordFontFamily),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(Spacing.xs))
                Text(
                    stringResource(CoreR.string.choose_the_correct_answer_from_the_options_below),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(Modifier.height(Spacing.lg))
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                question.options.forEachIndexed { index, text ->
                    AnswerOption(
                        text = text,
                        state = answerState(index, question.correctIndex, state.selectedIndex),
                        enabled = state.selectedIndex == null,
                        onClick = { onSelectAnswer(index) },
                    )
                }
            }
            Spacer(Modifier.height(Spacing.md))
        }

        Box(Modifier.fillMaxWidth().padding(Spacing.md)) {
            if (state.isLastQuestion) {
                LexiconButton(
                    text = stringResource(CoreR.string.complete_quiz),
                    onClick = onComplete,
                    loading = state.isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                LexiconButton(
                    text = stringResource(CoreR.string.next_question),
                    onClick = onNext,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/** Before answering every option is idle; afterwards the right one turns green and a wrong pick red. */
private fun answerState(index: Int, correctIndex: Int, selectedIndex: Int?): AnswerState = when {
    selectedIndex == null -> AnswerState.Idle
    index == correctIndex -> AnswerState.Correct
    index == selectedIndex -> AnswerState.Wrong
    else -> AnswerState.Dimmed
}
