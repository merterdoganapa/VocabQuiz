package com.mea.feature_main.ui

import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.ui.draw.rotate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.AnimatedVisibility
import com.mea.core_ui.components.rememberSpeaker
import com.mea.core_ui.components.TactileIconButton
import com.mea.core_ui.components.breathe
import com.mea.core_ui.components.LexiconOutlinedButton
import com.mea.core_ui.components.LexiconDialog
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Edit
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
import androidx.compose.material.icons.rounded.SwapHoriz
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
import com.mea.core_ui.components.FreezeOffer
import com.mea.core_ui.components.EnergyPill
import com.mea.core_ui.components.LocalMonetization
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
import com.mea.core_data.data.model.Word
import com.mea.core_data.data.model.firstExample
import com.mea.core_data.data.model.primaryTranslation
import com.mea.core_ui.components.LexiconCard
import com.mea.core_ui.components.AnimatedCounter
import com.mea.core_ui.components.flicker
import com.mea.core_ui.components.staggeredEntrance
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
    onSpeedClick: () -> Unit = {},
    onSpellClick: () -> Unit = {},
    onShopClick: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Coming back from a flashcard/quiz session: the recommendations are stale.
    LifecycleResumeEffect(Unit) {
        viewModel.refreshRecommended()
        onPauseOrDispose {}
    }

    // Nothing interrupts while the guided tour is due or running.
    if (!LocalAppTour.current.pending) HomeMascotTips(state, onLearn = onLearnClick, onReview = onReviewClick)

    HomeScreen(
        state, onLearnClick, onQuizClick, onReviewClick,
        onRetry = viewModel::load,
        onShopClick = onShopClick,
        onMatchClick = onMatchClick,
        onSpeedClick = onSpeedClick,
        onSpellClick = onSpellClick,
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
    onMatchClick: () -> Unit = {},
    onSpeedClick: () -> Unit = {},
    onSpellClick: () -> Unit = {},
    onShopClick: () -> Unit = {},
) {
    var chooseQuiz by remember { mutableStateOf(false) }
    var allWords by rememberSaveable { mutableStateOf(false) }
    if (chooseQuiz) {
        QuizModeDialog(onPick = { chooseQuiz = false; onQuizClick(it) }, onDismiss = { chooseQuiz = false })
    }
    when {
        state.isLoading -> HomeSkeleton(modifier)

        state.hasError -> MessageState(
            message = stringResource(CoreR.string.error_generic),
            modifier = modifier,
            actionText = stringResource(CoreR.string.retry),
            onAction = onRetry,
        )

        else -> LazyColumn(
            state = tourScrollState(),
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = Spacing.md, top = Spacing.md, end = Spacing.md, bottom = Spacing.md + LocalBottomBarInset.current),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            item { Box(Modifier.staggeredEntrance(0)) { TopBar(streak = state.activity?.streak ?: 0, xp = state.xp, onShopClick = onShopClick) } }
            item { Box(Modifier.staggeredEntrance(1).padding(top = 10.dp)) { MascotGreeting(state.todayStudied, state.dailyGoal, state.activity?.streak ?: 0) } }
            item {
                Box(Modifier.staggeredEntrance(2).tourTarget(TOUR_HERO)) { PlanHero(
                    studied = state.todayStudied,
                    goal = state.dailyGoal,
                    xp = state.xp,
                    freezes = state.freezes,
                    quests = state.quests,
                    subtitle = learnSubtitle(state),
                    onContinue = onLearnClick,
                    reviewDue = state.reviewDue,
                    reviewFirst = state.reviewDue >= REVIEW_NUDGE_FROM,
                    onReview = onReviewClick,
                ) }
            }
            item {
                Box(Modifier.staggeredEntrance(2).tourTarget(TOUR_PRACTICE)) { PracticeGrid(
                    quizSubtitle = stringResource(CoreR.string.start_quiz_sub, 10),
                    reviewDue = state.reviewDue,
                    onQuiz = { chooseQuiz = true },
                    onMatch = onMatchClick,
                    onReview = onReviewClick,
                    onSpeed = onSpeedClick,
                    onSpell = onSpellClick,
                    showReview = state.reviewDue < REVIEW_NUDGE_FROM,
                ) }
            }
            // Today's goals sit right under the ways to reach them.
            if (state.quests.isNotEmpty()) item { Box(Modifier.staggeredEntrance(3)) { QuestsCard(state.quests) } }
            state.activity?.let { activity ->
                item {
                    Box(Modifier.staggeredEntrance(3)) {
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
            }
            item { FreezeOffer(streak = state.activity?.streak ?: 0, freezes = state.freezes) }
            state.nextBadge?.let { badge -> item { Box(Modifier.staggeredEntrance(5)) { NextBadgeCard(badge) } } }
            if (state.recommendedWords.isNotEmpty()) {
                item {
                    Text(
                        stringResource(CoreR.string.recommended_words),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = Spacing.xs),
                    )
                }
                // A taste first: the whole list would bury everything above it.
                val words = if (allWords) state.recommendedWords else state.recommendedWords.take(WORDS_SHOWN)
                items(words, key = { it.id }) { RecommendedWordCard(it) }
                if (state.recommendedWords.size > WORDS_SHOWN) item {
                    LexiconOutlinedButton(
                        stringResource(if (allWords) CoreR.string.show_less else CoreR.string.show_all_words, state.recommendedWords.size),
                        onClick = { allWords = !allWords },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

private const val WORDS_SHOWN = 3
private const val PRACTICE_ITEM = 3

/** The list's scroll position, moved to whatever the guided tour is pointing at. */
@Composable
private fun tourScrollState(): LazyListState {
    val list = rememberLazyListState()
    val target = LocalAppTour.current.stop?.target
    LaunchedEffect(target) {
        when (target) {
            TOUR_HERO -> list.animateScrollToItem(0)
            TOUR_PRACTICE -> list.animateScrollToItem(PRACTICE_ITEM)
        }
    }
    return list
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

/** "10 new words", or the active filters ("A1 · Verbs · Food") so a narrowed deck is never a surprise. */
@Composable
private fun learnSubtitle(state: HomeUiState): String {
    val filters = listOfNotNull(
        state.flashcardLevel,
        state.flashcardCategory?.let { stringResource(categoryLabel(it)) },
        state.flashcardTopic?.let { stringResource(topicLabel(it)) },
    )
    return if (filters.isEmpty()) stringResource(CoreR.string.learn_today_sub, state.dailyGoal) else filters.joinToString(" · ")
}

@Composable
private fun QuizModeDialog(onPick: (QuizMode) -> Unit, onDismiss: () -> Unit) {
    val lexicon = LexiconTheme.colors
    val options = listOf(
        QuizOption(QuizMode.Meaning, CoreR.string.quiz_mode_meaning, CoreR.string.quiz_mode_meaning_desc, Icons.Rounded.Quiz, lexicon.accentQuiz),
        QuizOption(QuizMode.Cloze, CoreR.string.quiz_mode_cloze, CoreR.string.quiz_mode_cloze_desc, Icons.Rounded.Edit, lexicon.accentMatch),
        QuizOption(QuizMode.Listening, CoreR.string.quiz_mode_listening, CoreR.string.quiz_mode_listening_desc, Icons.Rounded.Headphones, lexicon.accentSpeed),
    )
    LexiconDialog(
        title = stringResource(CoreR.string.quiz_mode_title),
        onDismiss = onDismiss,
        buttons = { LexiconOutlinedButton(stringResource(CoreR.string.cancel), onClick = onDismiss, modifier = Modifier.fillMaxWidth()) },
    ) {
        options.forEachIndexed { i, option ->
            TactileBox(
                Modifier.fillMaxWidth().staggeredEntrance(i + 2, "quizmode-$i"),
                shape = MaterialTheme.shapes.large,
                container = option.color,
                edgeColor = option.color.edge(0.35f),
                borderColor = null,
                onClick = { onPick(option.mode) },
            ) {
                Row(Modifier.fillMaxWidth().padding(Spacing.sm), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Box(Modifier.size(44.dp).background(Color.White.copy(alpha = 0.2f), MaterialTheme.shapes.medium), contentAlignment = Alignment.Center) {
                        Icon(option.icon, null, tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(option.title), style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(stringResource(option.description), style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                    }
                }
            }
        }
    }
}

private class QuizOption(val mode: QuizMode, val title: Int, val description: Int, val icon: ImageVector, val color: Color)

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
            Box(Modifier.breathe(0.08f).size(48.dp).background(lexicon.streakContainer, CircleShape), contentAlignment = Alignment.Center) {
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

/** Logo plus the two numbers that matter most: streak and XP. */
@Composable
private fun TopBar(streak: Int, xp: Int, onShopClick: () -> Unit) {
    val lexicon = LexiconTheme.colors
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text("VocabQuiz", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
            LocalMonetization.current?.let { money ->
                val energy by money.energy.collectAsStateWithLifecycle()
                // Time gives energy back while the screen is just sitting there.
                LifecycleResumeEffect(Unit) {
                    money.refreshEnergy()
                    onPauseOrDispose {}
                }
                EnergyPill(energy, money::openEnergy)
            }
            StatPill(Icons.Rounded.LocalFireDepartment, lexicon.streak, streak, MaterialTheme.colorScheme.onSurface, animateIcon = streak > 0) { it.toString() }
            StatPill(Icons.Rounded.Diamond, MaterialTheme.colorScheme.primary, xp, MaterialTheme.colorScheme.primary,
                onClick = onShopClick, label = stringResource(CoreR.string.shop_title),
            ) { n -> n.toString() }
        }
    }
}

@Composable
private fun StatPill(icon: ImageVector, iconTint: Color, value: Int, textColor: Color, animateIcon: Boolean = false, onClick: (() -> Unit)? = null, label: String? = null, format: (Int) -> String) {
    TactileBox(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
        container = MaterialTheme.colorScheme.surface,
        edgeColor = MaterialTheme.colorScheme.outlineVariant,
        edge = 2.dp,
        onClick = onClick,
        modifier = if (label == null) Modifier else Modifier.semantics { contentDescription = label },
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, null, tint = iconTint, modifier = Modifier.size(20.dp).then(if (animateIcon) Modifier.flicker() else Modifier))
            AnimatedCounter(value, style = MaterialTheme.typography.labelLarge, color = textColor, format = format)
        }
    }
}

@Composable
private fun RecommendedWordCard(word: Word) {
    var open by rememberSaveable(word.id) { mutableStateOf(false) }
    val speaker = rememberSpeaker()
    val scheme = MaterialTheme.colorScheme
    val lexicon = LexiconTheme.colors
    val accents = listOf(lexicon.accentLearn, lexicon.accentQuiz, lexicon.accentMatch, lexicon.accentReview, lexicon.accentSpeed, lexicon.accentSpell)
    val accent = accents[Math.floorMod(word.id.hashCode(), accents.size)]
    val arrow by animateFloatAsState(if (open) 180f else 0f, label = "arrow")
    LexiconCard(modifier = Modifier.fillMaxWidth().staggeredEntrance(1, "word-${word.id}"), onClick = { open = !open }) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Box(Modifier.size(width = 6.dp, height = 48.dp).background(accent, CircleShape))
            Column(Modifier.weight(1f)) {
                Text(word.word, style = MaterialTheme.typography.headlineSmall.copy(fontFamily = WordFontFamily), color = scheme.onSurface)
                val translation = word.primaryTranslation()
                if (translation.isNotEmpty()) {
                    Text(translation, style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant)
                }
            }
            TactileIconButton(Icons.Rounded.VolumeUp, stringResource(CoreR.string.speak_word), onClick = { speaker.speak(word.word, java.util.Locale.US) }, size = 44.dp)
            Icon(Icons.Rounded.ExpandMore, null, tint = scheme.onSurfaceVariant, modifier = Modifier.rotate(arrow))
        }
        AnimatedVisibility(open) {
            Column(Modifier.padding(top = Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    PartOfSpeechChip(word.partOfSpeech)
                    LevelBadge(word.level)
                }
                word.firstExample()?.let {
                    Text(it.sentence, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                }
            }
        }
    }
}
