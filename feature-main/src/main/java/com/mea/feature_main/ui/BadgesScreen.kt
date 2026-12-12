package com.mea.feature_main.ui

import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.compositeOver
import com.mea.feature_main.domain.model.BadgeStatus
import com.mea.core_data.badges.BadgeDefinition
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.border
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
            BadgeMedal(earned = status.earned, def = def, modifier = Modifier.breathe(0.1f).sparkleWhen(status.earned, LexiconTheme.colors.streak))
            if (!status.earned && status.target > 1) {
                LexiconProgressBar(status.ratio, color = MaterialTheme.colorScheme.primary, height = 12.dp)
                Text(stringResource(CoreR.string.badges_progress, status.current, status.target), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    // Only badges the server reported appear: a level without words has no badge.
    val visible = BadgeCatalog.all.filter { it.id in byId }
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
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
        stats.nextBadge?.let { next ->
            val def = BadgeCatalog.find(next.id) ?: return@let
            LexiconCard(Modifier.fillMaxWidth(), containerColor = LexiconTheme.colors.streakContainer, onClick = { openId = def.id }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    BadgeMedal(earned = false, def = def, modifier = Modifier.breathe(0.08f))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(CoreR.string.next_badge_title), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(stringResource(def.nameRes), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(stringResource(CoreR.string.next_badge_remaining, next.target - next.current), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        var index = 0
        BadgeGroup.entries.forEach { group ->
            // Easiest first; the server list grew over time and is not in that order.
            val items = visible.filter { it.group == group }.sortedBy { badgeLooks.keys.indexOf(it.id) }
            if (items.isEmpty()) return@forEach
            Row(Modifier.fillMaxWidth().padding(top = Spacing.sm), verticalAlignment = Alignment.Bottom) {
                Text(
                    stringResource(groupTitle(group)),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "${items.count { byId.getValue(it.id).earned }} / ${items.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items.chunked(COLUMNS).forEach { row ->
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    row.forEach { def ->
                        BadgeTile(
                            def,
                            byId.getValue(def.id),
                            onClick = { openId = def.id },
                            modifier = Modifier.weight(1f).fillMaxHeight().staggeredEntrance(index++, "badge-${def.id}"),
                        )
                    }
                    // Keeps the last tiles of a group the same width as the rest.
                    repeat(COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        Spacer(Modifier.height(Spacing.md))
    }
}

private const val COLUMNS = 3

@Composable
private fun BadgeTile(def: BadgeDefinition, status: BadgeStatus, onClick: () -> Unit, modifier: Modifier = Modifier) {
    LexiconCard(modifier, contentPadding = 10.dp, onClick = onClick) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            BadgeMedal(earned = status.earned, def = def, modifier = if (status.earned) Modifier.breathe(0.05f) else Modifier)
            Text(
                stringResource(def.nameRes),
                style = MaterialTheme.typography.labelMedium,
                color = if (status.earned) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 3,
            )
            if (!status.earned && status.target > 1) {
                LexiconProgressBar(status.ratio, Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.primary, height = 8.dp)
                Text(
                    stringResource(CoreR.string.badges_progress, status.current, status.target),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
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

/** A family of badges shares a colour; each badge in it has its own picture and number. */
private fun groupColor(group: BadgeGroup): Color = when (group) {
    BadgeGroup.Words -> Color(0xFF22A65A)
    BadgeGroup.Streak -> Color(0xFFF97316)
    BadgeGroup.Quiz -> Color(0xFFE0457B)
    BadgeGroup.Level -> Color(0xFF6366F1)
    BadgeGroup.Xp -> Color(0xFF8B5CF6)
    BadgeGroup.Activity -> Color(0xFFE5A000)
    BadgeGroup.Time -> Color(0xFF0EA5E9)
    BadgeGroup.Match -> Color(0xFF0D9488)
    BadgeGroup.Quests -> Color(0xFFDC4C4C)
    BadgeGroup.Speed -> Color(0xFF0284C7)
    BadgeGroup.Spell -> Color(0xFF9333EA)
}

private val rimMetals = listOf(Color(0xFFC77B43), Color(0xFFB8C2CE), Color(0xFFFFC933), Color(0xFF5FE0E8))

/** Bronze, silver, gold, diamond: how far up its family a badge sits. */
private fun rimMetal(def: BadgeDefinition): Color {
    val family = badgeLooks.keys.filter { BadgeCatalog.find(it)?.group == def.group }
    val step = family.indexOf(def.id).coerceAtLeast(0)
    return rimMetals[step * rimMetals.size / family.size.coerceAtLeast(1)]
}

@Composable
internal fun BadgeMedal(earned: Boolean, def: BadgeDefinition, modifier: Modifier = Modifier) {
    val color = groupColor(def.group)
    val look = badgeLooks[def.id] ?: BadgeLook(Icons.Rounded.EmojiEvents, "")
    val surface = MaterialTheme.colorScheme.surface
    // A badge still to be won shows its own picture, washed out and locked.
    val bg = if (earned) color else color.copy(alpha = 0.16f).compositeOver(surface)
    val fg = if (earned) Color.White else color.copy(alpha = 0.6f)
    val rim = if (earned) rimMetal(def) else rimMetal(def).copy(alpha = 0.45f).compositeOver(surface)
    Box(modifier.size(width = 62.dp, height = 70.dp)) {
        Box(
            Modifier.align(Alignment.TopCenter).size(width = 60.dp, height = 64.dp)
                .tactile(CircleShape, bg, if (earned) lerp(color, Color.Black, 0.3f) else color.copy(alpha = 0.3f).compositeOver(surface), edge = 4.dp, borderColor = null)
                .border(3.dp, rim, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(look.icon, null, tint = fg, modifier = Modifier.size(30.dp))
        }
        if (look.mark.isNotEmpty()) {
            Text(
                look.mark,
                style = MaterialTheme.typography.labelSmall,
                color = if (earned) Color(0xFF26233A) else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.BottomCenter)
                    .background(if (earned) rim else surface, CircleShape)
                    .border(1.5.dp, rim, CircleShape)
                    .padding(horizontal = 8.dp),
            )
        }
        if (!earned) {
            Box(
                Modifier.align(Alignment.TopEnd).size(20.dp).background(surface, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Lock, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
            }
        }
    }
}
