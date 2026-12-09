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
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.mea.core_ui.components.edge
import com.mea.core_ui.components.TactileBox
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.border
import androidx.compose.foundation.background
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
import com.mea.core_data.settings.FLASHCARD_TOPICS
import com.mea.core_data.settings.FLASHCARD_LEVELS
import com.mea.core_data.data.model.Word
import com.mea.core_data.data.model.firstExample
import com.mea.core_data.data.model.primaryTranslation
import com.mea.core_ui.components.LexiconCard
import com.mea.core_ui.components.TactileChip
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
    onMatchClick: () -> Unit = {},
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
        onTopicChange = viewModel::setFlashcardTopic,
        onMatchClick = onMatchClick,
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
    onTopicChange: (String?) -> Unit = {},
    onMatchClick: () -> Unit = {},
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
            item { TopBar(streak = state.activity?.streak ?: 0, xp = state.xp) }
            state.activity?.let { activity ->
                item {
                    val today = remember { java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK) - 1 }
                    val doneToday = activity.weekActivity.getOrElse(today) { false }
                    WeeklyStreak(
                        title = stringResource(CoreR.string.streak_title, activity.streak),
                        subtitle = stringResource(if (doneToday) CoreR.string.streak_sub_done else CoreR.string.streak_sub_open),
                        status = if (activity.streak > 0) stringResource(CoreR.string.streak_active) else null,
                        activity = activity.weekActivity,
                        dayLabels = dayLabels(),
                        todayIndex = today,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            if (state.xp > 0 || state.freezes > 0) item { LevelCard(state.xp, state.freezes) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    ActionCard(
                        text = stringResource(CoreR.string.learn_today),
                        subtitle = stringResource(CoreR.string.learn_today_sub, state.dailyGoal),
                        icon = Icons.Rounded.School,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        onClick = onLearnClick,
                        modifier = Modifier.weight(1f),
                    )
                    ActionCard(
                        text = stringResource(CoreR.string.start_quiz),
                        subtitle = stringResource(CoreR.string.start_quiz_sub, 10),
                        icon = Icons.Rounded.Quiz,
                        containerColor = LexiconTheme.colors.navy,
                        contentColor = Color.White,
                        onClick = { chooseQuiz = true },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item {
                ActionCard(
                    text = stringResource(CoreR.string.match_title),
                    subtitle = stringResource(CoreR.string.match_sub),
                    icon = Icons.Rounded.Quiz,
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    onClick = onMatchClick,
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 0.dp),
                )
            }
            item { LevelFilter(state.flashcardLevel, onLevelChange) }
            item { CategoryFilter(state.flashcardCategory, onCategoryChange) }
            item { TopicFilter(state.flashcardTopic, onTopicChange) }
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
            TactileChip(stringResource(CoreR.string.level_all), selected == null, { onChange(null) })
            FLASHCARD_LEVELS.forEach { level ->
                TactileChip(level, selected == level, { onChange(level) })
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
            TactileChip(stringResource(CoreR.string.level_all), selected == null, { onChange(null) })
            FLASHCARD_CATEGORIES.forEach { category ->
                TactileChip(stringResource(categoryLabel(category)), selected == category, { onChange(category) })
            }
        }
    }
}

/** Limits the "Learn today" words to a theme (food, travel, work, ...). */
@Composable
private fun TopicFilter(selected: String?, onChange: (String?) -> Unit) {
    Column {
        Text(
            stringResource(CoreR.string.topic_filter_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            Modifier.padding(top = Spacing.xs).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            TactileChip(stringResource(CoreR.string.level_all), selected == null, { onChange(null) })
            FLASHCARD_TOPICS.forEach { topic ->
                TactileChip(stringResource(topicLabel(topic)), selected == topic, { onChange(topic) })
            }
        }
    }
}

private fun topicLabel(topic: String): Int = when (topic) {
    "food" -> CoreR.string.topic_food
    "travel" -> CoreR.string.topic_travel
    "home" -> CoreR.string.topic_home
    "family" -> CoreR.string.topic_family
    "work" -> CoreR.string.topic_work
    "health" -> CoreR.string.topic_health
    "school" -> CoreR.string.topic_school
    "nature" -> CoreR.string.topic_nature
    "shopping" -> CoreR.string.topic_shopping
    "tech" -> CoreR.string.topic_tech
    "sports" -> CoreR.string.topic_sports
    else -> CoreR.string.topic_feelings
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
    val reached = studied >= goal
    LexiconCard(Modifier.fillMaxWidth(), contentPadding = 20.dp) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(CoreR.string.daily_goal), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            LexiconChip(
                "${studied.coerceAtMost(goal)} / $goal",
                containerColor = if (reached) LexiconTheme.colors.successContainer else MaterialTheme.colorScheme.primaryContainer,
                contentColor = if (reached) LexiconTheme.colors.success else MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Spacer(Modifier.height(Spacing.sm))
        LexiconProgressBar(
            if (goal > 0) studied.toFloat() / goal else 0f,
            color = if (reached) LexiconTheme.colors.success else MaterialTheme.colorScheme.primary,
            height = 14.dp,
        )
        Spacer(Modifier.height(Spacing.xs))
        Text(
            stringResource(
                if (reached) CoreR.string.daily_goal_reached else CoreR.string.daily_goal_progress,
                *(if (reached) emptyArray() else arrayOf<Any>(studied, goal)),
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
    LexiconCard(Modifier.fillMaxWidth(), contentPadding = 20.dp) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Icon(Icons.Rounded.MilitaryTech, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
                Text(
                    stringResource(CoreR.string.level_label, level.level),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                stringResource(CoreR.string.level_xp_progress, level.xpIntoLevel, level.xpForNext),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(Spacing.sm))
        LexiconProgressBar(level.ratio, color = MaterialTheme.colorScheme.primary, height = 14.dp)
        if (freezes > 0) {
            Spacer(Modifier.height(Spacing.sm))
            LexiconChip(
                stringResource(CoreR.string.streak_freezes, freezes),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

/** The day's three quests; each finished one pays bonus XP at the end of the session that completes it. */
@Composable
private fun QuestsCard(quests: List<Quest>) {
    val lexicon = LexiconTheme.colors
    val scheme = MaterialTheme.colorScheme
    LexiconCard(Modifier.fillMaxWidth(), contentPadding = 20.dp) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(stringResource(CoreR.string.quests_title), style = MaterialTheme.typography.titleLarge, color = scheme.onSurface)
                Text(stringResource(CoreR.string.quests_bonus, 15), style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
            }
            Icon(Icons.Rounded.EmojiEvents, null, tint = lexicon.streak, modifier = Modifier.size(30.dp))
        }
        quests.forEach { quest ->
            Spacer(Modifier.height(Spacing.sm))
            if (quest.done) {
                Row(
                    Modifier.fillMaxWidth().background(lexicon.successContainer.copy(alpha = 0.6f), MaterialTheme.shapes.medium).padding(Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    Box(Modifier.size(36.dp).background(lexicon.success, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Check, null, tint = lexicon.onSuccess, modifier = Modifier.size(20.dp))
                    }
                    Text(questLabel(quest), style = MaterialTheme.typography.titleMedium, color = scheme.onSurface, modifier = Modifier.weight(1f))
                    Text("+15 XP", style = MaterialTheme.typography.labelMedium, color = lexicon.success)
                }
            } else {
                Column(
                    Modifier.fillMaxWidth()
                        .background(scheme.surfaceContainerLow, MaterialTheme.shapes.medium)
                        .border(1.dp, scheme.outlineVariant, MaterialTheme.shapes.medium)
                        .padding(Spacing.sm),
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(questLabel(quest), style = MaterialTheme.typography.titleMedium, color = scheme.onSurface)
                        Text("${quest.current} / ${quest.target}", style = MaterialTheme.typography.labelLarge, color = scheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(Spacing.xs))
                    LexiconProgressBar(quest.ratio, color = scheme.primary, height = 10.dp)
                }
            }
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
    val lexicon = LexiconTheme.colors
    LexiconCard(Modifier.fillMaxWidth(), contentPadding = 20.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Box(Modifier.size(48.dp).background(lexicon.streakContainer, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.WorkspacePremium, null, tint = lexicon.streak, modifier = Modifier.size(28.dp))
            }
            Column(Modifier.weight(1f)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(def.nameRes), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text("${badge.current} / ${badge.target}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(6.dp))
                LexiconProgressBar(badge.ratio, color = MaterialTheme.colorScheme.primary, height = 10.dp)
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(CoreR.string.next_badge_remaining, badge.target - badge.current),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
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
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TactileBox(
        modifier = modifier.defaultMinSize(minHeight = 132.dp),
        shape = MaterialTheme.shapes.large,
        container = containerColor,
        edgeColor = containerColor.edge(0.4f),
        borderColor = null,
        onClick = onClick,
    ) {
        Column(
            Modifier.fillMaxWidth().defaultMinSize(minHeight = 128.dp).padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                Modifier.size(44.dp).background(contentColor.copy(alpha = 0.15f), MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(26.dp))
            }
            Column {
                Text(text, style = MaterialTheme.typography.titleLarge, color = contentColor)
                Text(subtitle, style = MaterialTheme.typography.labelMedium, color = contentColor.copy(alpha = 0.9f))
            }
        }
    }
}

/** Logo plus the two numbers that matter most: streak and XP. */
@Composable
private fun TopBar(streak: Int, xp: Int) {
    val lexicon = LexiconTheme.colors
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            TactileBox(
                Modifier.size(38.dp),
                shape = MaterialTheme.shapes.medium,
                container = MaterialTheme.colorScheme.primary,
                edgeColor = MaterialTheme.colorScheme.primary.edge(),
                borderColor = null,
                edge = 2.dp,
            ) {
                Icon(Icons.Rounded.Bolt, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.align(Alignment.Center).size(22.dp))
            }
            Text("VocabQuiz", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            StatPill(Icons.Rounded.LocalFireDepartment, lexicon.streak, streak.toString(), MaterialTheme.colorScheme.onSurface)
            StatPill(Icons.Rounded.Diamond, MaterialTheme.colorScheme.primary, stringResource(CoreR.string.xp_amount, xp), MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun StatPill(icon: ImageVector, iconTint: Color, text: String, textColor: Color) {
    TactileBox(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
        container = MaterialTheme.colorScheme.surface,
        edgeColor = MaterialTheme.colorScheme.outlineVariant,
        edge = 2.dp,
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, null, tint = iconTint, modifier = Modifier.size(20.dp))
            Text(text, style = MaterialTheme.typography.labelLarge, color = textColor)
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
