package com.mea.feature_main.ui

import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import com.mea.core_ui.components.sparkleWhen
import com.mea.core_ui.components.MascotMood
import com.mea.core_ui.components.LexiconButton
import com.mea.core_ui.components.LexiconDialog
import androidx.compose.ui.graphics.Color
import com.mea.core_ui.components.AnimatedCounter
import com.mea.core_ui.components.breathe
import com.mea.core_ui.components.staggeredEntrance
import com.mea.core_ui.components.LexiconLoading
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mea.core_data.R as CoreR
import com.mea.core_data.badges.BadgeCatalog
import com.mea.core_data.badges.BadgeGroup
import com.mea.core_ui.components.LexiconCard
import com.mea.core_ui.components.LexiconProgressBar
import com.mea.core_ui.components.MessageState
import com.mea.core_ui.components.tactile
import com.mea.core_ui.theme.LexiconTheme
import com.mea.core_ui.theme.Spacing
import com.mea.feature_main.domain.model.Stats

@Composable
fun BadgesRoute(onBack: () -> Unit, viewModel: StatsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }
    BadgesScreen(state, onBack = onBack, onRetry = viewModel::refresh)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BadgesScreen(
    state: StatsUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(CoreR.string.badges), style = MaterialTheme.typography.headlineMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(CoreR.string.back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                // MainScreen already pads for the status bar; adding it here doubled the gap.
                windowInsets = WindowInsets(0),
            )
        },
    ) { padding ->
        val stats = state.stats
        when {
            stats == null && state.isLoading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                LexiconLoading(color = MaterialTheme.colorScheme.secondary, mascot = true)
            }

            stats == null -> MessageState(
                message = stringResource(CoreR.string.error_generic),
                modifier = Modifier.padding(padding),
                actionText = stringResource(CoreR.string.retry),
                onAction = onRetry,
            )

            else -> BadgesContent(stats, Modifier.padding(padding))
        }
    }
}

@Composable
private fun BadgesContent(stats: Stats, modifier: Modifier = Modifier) {
    val byId = stats.badges.associateBy { it.id }
    var openId by remember { mutableStateOf<String?>(null) }
    BadgeCatalog.all.firstOrNull { it.id == openId }?.let { def ->
        val status = byId.getValue(def.id)
        LexiconDialog(
            title = stringResource(def.nameRes),
            message = stringResource(def.descriptionRes),
            mood = if (status.earned) MascotMood.Cheer else MascotMood.Happy,
            onDismiss = { openId = null },
            buttons = { LexiconButton(stringResource(CoreR.string.dialog_ok), onClick = { openId = null }, modifier = Modifier.fillMaxWidth()) },
        ) {
            BadgeMedal(earned = status.earned, modifier = Modifier.breathe(0.1f).sparkleWhen(status.earned, LexiconTheme.colors.streak))
            if (!status.earned && status.target > 1) {
                LexiconProgressBar(status.ratio, color = MaterialTheme.colorScheme.primary, height = 12.dp)
                Text(stringResource(CoreR.string.badges_progress, status.current, status.target), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        // Only badges the server reported appear: a level without words has no badge.
        val visible = BadgeCatalog.all.filter { it.id in byId }
        val ctx = androidx.compose.ui.platform.LocalContext.current
        AnimatedCounter(
            stats.earnedBadges,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        ) { ctx.getString(CoreR.string.badges_earned_count, it, visible.size) }
        LexiconProgressBar(
            if (visible.isEmpty()) 0f else stats.earnedBadges.toFloat() / visible.size,
            Modifier.fillMaxWidth(),
            color = LexiconTheme.colors.streak,
            height = 12.dp,
        )
        BadgeGroup.entries.forEach { group ->
            val items = visible.filter { it.group == group }
            if (items.isEmpty()) return@forEach
            Spacer(Modifier.height(Spacing.xs))
            Text(
                stringResource(groupTitle(group)),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            items.forEachIndexed { n, def ->
                val status = byId.getValue(def.id)
                LexiconCard(Modifier.fillMaxWidth().staggeredEntrance(n, "badge-${def.id}"), onClick = { openId = def.id }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                        BadgeMedal(earned = status.earned, modifier = if (status.earned) Modifier.breathe(0.05f) else Modifier)
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(def.nameRes), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(stringResource(def.descriptionRes), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (!status.earned && status.target > 1) {
                                Spacer(Modifier.height(Spacing.xs))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                    LexiconProgressBar(status.ratio, Modifier.weight(1f), color = MaterialTheme.colorScheme.primary, height = 10.dp)
                                    Text(
                                        stringResource(CoreR.string.badges_progress, status.current, status.target),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(Spacing.md))
    }
}

private fun groupTitle(group: BadgeGroup): Int = when (group) {
    BadgeGroup.Words -> CoreR.string.badge_group_words
    BadgeGroup.Streak -> CoreR.string.badge_group_streak
    BadgeGroup.Quiz -> CoreR.string.badge_group_quiz
    BadgeGroup.Level -> CoreR.string.badge_group_level
    BadgeGroup.Xp -> CoreR.string.badge_group_xp
    BadgeGroup.Activity -> CoreR.string.badge_group_activity
    BadgeGroup.Time -> CoreR.string.badge_group_time
    BadgeGroup.Match -> CoreR.string.badge_group_match
    BadgeGroup.Quests -> CoreR.string.badge_group_quests
    BadgeGroup.Speed -> CoreR.string.badge_group_speed
    BadgeGroup.Spell -> CoreR.string.badge_group_spell
}

@Composable
internal fun BadgeMedal(earned: Boolean, modifier: Modifier = Modifier) {
    val bg = if (earned) LexiconTheme.colors.streakContainer else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (earned) LexiconTheme.colors.streak else MaterialTheme.colorScheme.onSurfaceVariant
    Box(
        modifier.size(width = 48.dp, height = 52.dp).tactile(CircleShape, bg, if (earned) androidx.compose.ui.graphics.lerp(bg, fg, 0.45f) else MaterialTheme.colorScheme.outlineVariant, edge = 3.dp, borderColor = null),
        contentAlignment = Alignment.Center,
    ) {
        Icon(if (earned) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock, null, tint = fg, modifier = Modifier.size(26.dp))
    }
}
