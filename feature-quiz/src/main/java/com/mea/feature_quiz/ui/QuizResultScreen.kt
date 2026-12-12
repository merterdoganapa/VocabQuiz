package com.mea.feature_quiz.ui

import androidx.compose.foundation.lazy.itemsIndexed
import com.mea.core_ui.components.staggeredEntrance
import com.mea.core_ui.components.confettiRain
import com.mea.core_ui.components.ResultMascot
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mea.core_data.R as CoreR
import com.mea.core_ui.components.LexiconButton
import com.mea.core_data.badges.BadgeCatalog
import com.mea.core_data.session.EarnedBadge
import com.mea.core_ui.components.LexiconCard
import com.mea.core_ui.components.NewBadgesCard
import com.mea.core_ui.components.NewBadgesSection
import com.mea.core_ui.components.LexiconChip
import com.mea.core_ui.components.ScoreRing
import com.mea.core_ui.components.SessionCelebrations
import com.mea.core_ui.components.SessionRewardsCard
import com.mea.core_ui.theme.LexiconTheme
import com.mea.core_ui.theme.Spacing
import com.mea.core_ui.theme.WordFontFamily

private const val EXCELLENT_THRESHOLD = 0.8f
private const val GOOD_THRESHOLD = 0.5f

@Composable
fun QuizResultScreen(result: QuizResult, onDone: () -> Unit, modifier: Modifier = Modifier) {
    val ratio = if (result.totalQuestions > 0) result.correctAnswers.toFloat() / result.totalQuestions else 0f
    val headline = when {
        ratio >= EXCELLENT_THRESHOLD -> CoreR.string.motivation_excellent
        ratio >= GOOD_THRESHOLD -> CoreR.string.motivation_good
        else -> CoreR.string.motivation_keep_going
    }

    SessionCelebrations(result.session)
    Column(modifier.fillMaxSize().confettiRain(ratio >= EXCELLENT_THRESHOLD)) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            item {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(Spacing.lg))
                    ResultMascot(ratio, Modifier.staggeredEntrance(0, "qr-bird"))
                    ScoreRing(ratio)
                    Spacer(Modifier.height(Spacing.md))
                    Text(
                        stringResource(headline),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.staggeredEntrance(3, "qr-title"),
                    )
                    Text(
                        stringResource(CoreR.string.quiz_score_text, result.correctAnswers, result.totalQuestions),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    if (result.session?.savedOffline == true) {
                        Text(
                            stringResource(CoreR.string.progress_saved_offline),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = Spacing.xs),
                        )
                    } else if (!result.progressSaved) {
                        Text(
                            stringResource(CoreR.string.progress_not_saved),
                            style = MaterialTheme.typography.bodyMedium,
                            color = LexiconTheme.colors.danger,
                            modifier = Modifier.padding(top = Spacing.xs),
                        )
                    }
                    Spacer(Modifier.height(Spacing.lg))
                }
            }
            result.session?.takeIf { !it.savedOffline }?.let { session ->
                item { Box(Modifier.staggeredEntrance(6, "qr-rewards")) { SessionRewardsCard(session) } }
                session.newBadges.takeIf { it.isNotEmpty() }?.let { badges -> item { NewBadgesSection(badges) } }
            }
            if (result.attempts.isNotEmpty()) {
                item {
                    Text(
                        stringResource(CoreR.string.questions_review),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                itemsIndexed(result.attempts.sortedBy { it.isCorrect }, key = { _, a -> a.questionId }) { n, attempt ->
                    Box(Modifier.staggeredEntrance(n + 4, "attempt-${attempt.questionId}")) { AttemptCard(attempt) }
                }
            }
        }
        Box(Modifier.fillMaxWidth().padding(Spacing.md)) {
            LexiconButton(
                text = stringResource(CoreR.string.done),
                onClick = onDone,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun AttemptCard(attempt: QuestionAttempt) {
    val lexicon = LexiconTheme.colors
    LexiconCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                attempt.questionWord,
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = WordFontFamily),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            when {
                attempt.isSkipped -> LexiconChip(
                    stringResource(CoreR.string.skipped),
                    containerColor = lexicon.streakContainer,
                    contentColor = lexicon.streak,
                )

                attempt.isCorrect -> LexiconChip(
                    stringResource(CoreR.string.correct),
                    containerColor = lexicon.successContainer,
                    contentColor = lexicon.success,
                )

                else -> LexiconChip(
                    stringResource(CoreR.string.incorrect),
                    containerColor = lexicon.dangerContainer,
                    contentColor = lexicon.danger,
                )
            }
        }
        if (!attempt.isSkipped && !attempt.isCorrect && attempt.userAnswer != null) {
            Text(
                stringResource(CoreR.string.your_answer, attempt.userAnswer),
                style = MaterialTheme.typography.bodyMedium,
                color = lexicon.danger,
                modifier = Modifier.padding(top = Spacing.xs),
            )
        }
        if (!attempt.isCorrect) {
            Text(
                stringResource(CoreR.string.correct_answer, attempt.correctAnswer),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = Spacing.xxs),
            )
        } else {
            Text(
                attempt.correctAnswer,
                style = MaterialTheme.typography.bodyMedium,
                color = lexicon.success,
                modifier = Modifier.padding(top = Spacing.xxs),
            )
        }
    }
}

