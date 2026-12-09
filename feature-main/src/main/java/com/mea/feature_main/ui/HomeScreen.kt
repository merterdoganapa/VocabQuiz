package com.mea.feature_main.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mea.core_data.R as CoreR
import com.mea.core_data.session.QuizMode
import com.mea.core_data.settings.FLASHCARD_CATEGORIES
import com.mea.core_data.settings.FLASHCARD_LEVELS
import com.mea.core_data.data.model.Word
import com.mea.core_data.data.model.firstExample
import com.mea.core_data.data.model.primaryTranslation
import com.mea.core_ui.components.LexiconCard
import com.mea.core_ui.components.LexiconProgressBar
import com.mea.core_ui.components.LevelBadge
import com.mea.core_ui.components.MessageState
import com.mea.core_ui.components.PartOfSpeechChip
import com.mea.core_ui.components.WeeklyStreak
import com.mea.core_ui.components.LocalBottomBarInset
import com.mea.core_data.badges.BadgeCatalog
import com.mea.core_ui.components.LexiconChip
import com.mea.core_data.session.XpLevel
import com.mea.feature_main.domain.model.BadgeStatus
import com.mea.feature_main.domain.model.Quest
import com.mea.core_ui.theme.LexiconTheme
import com.mea.core_ui.theme.Spacing
import com.mea.core_ui.theme.WordFontFamily

@Composable
fun HomeRoute(
    onLearnClick: () -> Unit,
    onQuizClick: (QuizMode) -> Unit,
    onReviewClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Coming back from a flashcard/quiz session: the recommendations are stale.
    LifecycleResumeEffect(Unit) {
        viewModel.refreshRecommended()
        onPauseOrDispose {}
    }

    HomeScreen(
        state, onLearnClick, onQuizClick, onReviewClick,
        onRetry = viewModel::load,
        onLevelChange = viewModel::setFlashcardLevel,
        onCategoryChange = viewModel::setFlashcardCategory,
    )
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    onLearnClick: () -> Unit,
    onQuizClick: (QuizMode) -> Unit,
    onReviewClick: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onLevelChange: (String?) -> Unit = {},
    onCategoryChange: (String?) -> Unit = {},
) {
    var chooseQuiz by remember { mutableStateOf(false) }
    if (chooseQuiz) {
        QuizModeDialog(onPick = { chooseQuiz = false; onQuizClick(it) }, onDismiss = { chooseQuiz = false })
    }
    when {
        state.isLoading -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
        }

        state.hasError -> MessageState(
            message = stringResource(CoreR.string.error_generic),
            modifier = modifier,
            actionText = stringResource(CoreR.string.retry),
            onAction = onRetry,
        )

        else -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = Spacing.md, top = Spacing.md, end = Spacing.md, bottom = Spacing.md + LocalBottomBarInset.current),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            state.activity?.let { activity ->
                item {
                    WeeklyStreak(
                        title = stringResource(CoreR.string.streak_title, activity.streak),
                        activity = activity.weekActivity,
                        dayLabels = dayLabels(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            if (state.xp > 0 || state.freezes > 0) item { LevelCard(state.xp, state.freezes) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    ActionCard(
                        text = stringResource(CoreR.string.learn_today),
                        icon = Icons.Rounded.School,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        onClick = onLearnClick,
                        modifier = Modifier.weight(1f),
                    )
                    ActionCard(
                        text = stringResource(CoreR.string.start_quiz),
                        icon = Icons.Rounded.Quiz,
                        containerColor = MaterialTheme.colorScheme.inverseSurface,
                        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                        onClick = { chooseQuiz = true },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item { LevelFilter(state.flashcardLevel, onLevelChange) }
            item { CategoryFilter(state.flashcardCategory, onCategoryChange) }
            item { DailyGoalCard(state.todayStudied, state.dailyGoal) }
            if (state.quests.isNotEmpty()) item { QuestsCard(state.quests) }
            item { ReviewCard(state.reviewDue, onReviewClick) }
            state.nextBadge?.let { badge -> item { NextBadgeCard(badge) } }
            if (state.recommendedWords.isNotEmpty()) {
                item {
                    Text(
                        stringResource(CoreR.string.recommended_words),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = Spacing.xs),
                    )
                }
                items(state.recommendedWords, key = { it.id }) { RecommendedWordCard(it) }
            }
        }
    }
}

/** Sunday-first labels, matching the backend's `weekActivity` order. */
@Composable
private fun dayLabels(): List<String> = listOf(
    stringResource(CoreR.string.sun),
    stringResource(CoreR.string.mon),
    stringResource(CoreR.string.tue),
    stringResource(CoreR.string.wed),
    stringResource(CoreR.string.thu),
    stringResource(CoreR.string.fri),
    stringResource(CoreR.string.sat),
)

/** Limits the "Learn today" words to one CEFR level (or all). */
@Composable
private fun LevelFilter(selected: String?, onChange: (String?) -> Unit) {
    Column {
        Text(
            stringResource(CoreR.string.level_filter_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(Modifier.padding(top = Spacing.xs), horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            FilterChip(selected == null, { onChange(null) }, { Text(stringResource(CoreR.string.level_all)) })
            FLASHCARD_LEVELS.forEach { level ->
                FilterChip(selected == level, { onChange(level) }, { Text(level) })
            }
        }
    }
}

/** Limits the "Learn today" words to one word type (noun, verb, ...). */
@Composable
private fun CategoryFilter(selected: String?, onChange: (String?) -> Unit) {
    Column {
        Text(
            stringResource(CoreR.string.category_filter_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            Modifier.padding(top = Spacing.xs).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            FilterChip(selected == null, { onChange(null) }, { Text(stringResource(CoreR.string.level_all)) })
            FLASHCARD_CATEGORIES.forEach { category ->
                FilterChip(selected == category, { onChange(category) }, { Text(stringResource(categoryLabel(category))) })
            }
        }
    }
}

private fun categoryLabel(category: String): Int = when (category) {
    "noun" -> CoreR.string.category_noun
    "verb" -> CoreR.string.category_verb
    "adjective" -> CoreR.string.category_adjective
    else -> CoreR.string.category_adverb
}

@Composable
private fun QuizModeDialog(onPick: (QuizMode) -> Unit, onDismiss: () -> Unit) {
    val options = listOf(
        Triple(QuizMode.Meaning, CoreR.string.quiz_mode_meaning, CoreR.string.quiz_mode_meaning_desc),
        Triple(QuizMode.Cloze, CoreR.string.quiz_mode_cloze, CoreR.string.quiz_mode_cloze_desc),
        Triple(QuizMode.Listening, CoreR.string.quiz_mode_listening, CoreR.string.quiz_mode_listening_desc),
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(CoreR.string.quiz_mode_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                options.forEach { (mode, title, description) ->
                    LexiconCard(Modifier.fillMaxWidth(), onClick = { onPick(mode) }) {
                        Text(stringResource(title), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(stringResource(description), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(CoreR.string.cancel)) } },
    )
}

@Composable
private fun DailyGoalCard(studied: Int, goal: Int) {
    LexiconCard(Modifier.fillMaxWidth()) {
        Text(
            stringResource(CoreR.string.daily_goal),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(Spacing.xs))
        LexiconProgressBar(if (goal > 0) studied.toFloat() / goal else 0f)
        Spacer(Modifier.height(Spacing.xs))
        Text(
            stringResource(
                if (studied >= goal) CoreR.string.daily_goal_reached else CoreR.string.daily_goal_progress,
                *(if (studied >= goal) emptyArray() else arrayOf<Any>(studied, goal)),
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Level, XP progress and streak freezes in stock. */
@Composable
private fun LevelCard(xp: Int, freezes: Int) {
    val level = XpLevel.forXp(xp)
    LexiconCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(
                stringResource(CoreR.string.level_label, level.level),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (freezes > 0) {
                LexiconChip(
                    stringResource(CoreR.string.streak_freezes, freezes),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
        Spacer(Modifier.height(Spacing.xs))
        LexiconProgressBar(level.ratio)
        Spacer(Modifier.height(Spacing.xs))
        Text(
            stringResource(CoreR.string.level_xp_progress, level.xpIntoLevel, level.xpForNext),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** The day's three quests; each finished one pays bonus XP at the end of the session that completes it. */
@Composable
private fun QuestsCard(quests: List<Quest>) {
    LexiconCard(Modifier.fillMaxWidth()) {
        Text(
            stringResource(CoreR.string.quests_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            stringResource(CoreR.string.quests_bonus, 15),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        quests.forEach { quest ->
            Spacer(Modifier.height(Spacing.sm))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    questLabel(quest),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (quest.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    if (quest.done) "✓" else "${quest.current} / ${quest.target}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (quest.done) LexiconTheme.colors.success else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(Spacing.xs))
            LexiconProgressBar(quest.ratio)
        }
    }
}

@Composable
private fun questLabel(quest: Quest): String = when (quest.id) {
    "words" -> stringResource(CoreR.string.quest_words, quest.target)
    "quiz" -> if (quest.target == 1) stringResource(CoreR.string.quest_quiz_one) else stringResource(CoreR.string.quest_quiz_many, quest.target)
    "review" -> stringResource(CoreR.string.quest_review, quest.target)
    else -> quest.id
}

/** The badge closest to done, so the next goal is always in sight. */
@Composable
private fun NextBadgeCard(badge: BadgeStatus) {
    val def = BadgeCatalog.find(badge.id) ?: return
    LexiconCard(Modifier.fillMaxWidth()) {
        Text(
            stringResource(CoreR.string.next_badge_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Spacing.xs))
        Text(stringResource(def.nameRes), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        Text(stringResource(def.descriptionRes), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(Spacing.xs))
        LexiconProgressBar(badge.ratio)
        Spacer(Modifier.height(Spacing.xs))
        Text(
            stringResource(CoreR.string.next_badge_remaining, badge.target - badge.current),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Spaced-repetition entry point; tapping is only possible when something is due. */
@Composable
private fun ReviewCard(due: Int, onClick: () -> Unit) {
    LexiconCard(Modifier.fillMaxWidth(), onClick = if (due > 0) onClick else null) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Icon(Icons.Rounded.Replay, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(28.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(CoreR.string.review), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    if (due > 0) stringResource(CoreR.string.review_due, due) else stringResource(CoreR.string.review_nothing_due),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ActionCard(
    text: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(120.dp),
        shape = MaterialTheme.shapes.large,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Column(
            Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(32.dp))
            Text(text, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun RecommendedWordCard(word: Word) {
    LexiconCard(modifier = Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            PartOfSpeechChip(word.partOfSpeech)
            LevelBadge(word.level)
        }
        Spacer(Modifier.height(Spacing.xs))
        Text(
            word.word,
            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = WordFontFamily),
            color = MaterialTheme.colorScheme.onSurface,
        )
        val translation = word.primaryTranslation()
        if (translation.isNotEmpty()) {
            Text(translation, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        word.firstExample()?.let {
            Spacer(Modifier.height(Spacing.xs))
            Text(
                it.sentence,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
