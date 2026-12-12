package com.mea.feature_quiz.ui

import com.mea.core_ui.components.LocalAnswerSounds
import com.mea.core_ui.components.MascotSessionMoment
import com.mea.core_ui.components.LocalMascotHost
import com.mea.core_ui.components.MascotGuide
import com.mea.core_ui.components.popOnChange
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.scaleIn
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import com.mea.core_ui.components.sparkleWhen
import com.mea.core_ui.components.staggeredEntrance
import com.mea.core_ui.components.ambientBackground
import com.mea.core_ui.components.ResultMascot
import com.mea.core_ui.components.LexiconLoading
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.mea.core_ui.components.shakeWhen
import com.mea.core_ui.components.popWhen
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
import com.mea.core_ui.components.ConfirmDialog
import com.mea.core_ui.components.LexiconButton
import com.mea.core_ui.components.LexiconProgressBar
import com.mea.core_ui.components.MessageState
import com.mea.core_ui.components.NewBadgesSection
import com.mea.core_ui.components.ScoreRing
import com.mea.core_ui.components.SessionCelebrations
import com.mea.core_ui.components.SessionRewardsCard
import com.mea.core_ui.components.TactileBox
import com.mea.core_ui.theme.LexiconTheme
import com.mea.core_ui.theme.Spacing

const val MATCH_ROUTE = "match"

fun NavGraphBuilder.matchScreen(onExit: () -> Unit, onReview: () -> Unit = {}) {
    composable(MATCH_ROUTE) { MatchRoute(onExit = onExit, onReview = onReview) }
}

@Composable
fun MatchRoute(onExit: () -> Unit, onReview: () -> Unit = {}, viewModel: MatchViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val paused = LocalMascotHost.current.current != null
    LaunchedEffect(paused) { viewModel.setPaused(paused) }
    MatchScreen(state, onTap = viewModel::tap, onRetry = viewModel::load, onExit = onExit)
    MascotGuide("match", CoreR.string.guide_match_title, CoreR.string.guide_match_text, ready = state.english.isNotEmpty() && state.result == null)
    state.result?.let { result ->
        MascotSessionMoment(
            ratio = if (result.pairs > 0) result.clean.toFloat() / result.pairs else 0f,
            savedOffline = result.session?.savedOffline == true,
            progressSaved = result.progressSaved,
            xpGained = result.session?.xpGained ?: 0,
            onReview = onReview,
        )
    }
}

@Composable
fun MatchScreen(
    state: MatchUiState,
    onTap: (MatchTile) -> Unit,
    onRetry: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize().ambientBackground(LexiconTheme.colors.accentMatch).systemBarsPadding()) {
        when {
            state.result != null -> MatchResultScreen(state.result, onDone = onExit)
            state.isLoading || state.isSubmitting -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LexiconLoading(color = MaterialTheme.colorScheme.primary, mascot = true)
            }
            state.hasError -> MessageState(
                message = stringResource(CoreR.string.error_generic),
                actionText = stringResource(CoreR.string.retry),
                onAction = onRetry,
            )
            state.notEnoughWords -> MessageState(
                message = stringResource(CoreR.string.match_not_enough, MATCH_PAIRS),
                actionText = stringResource(CoreR.string.back),
                onAction = onExit,
            )
            else -> Board(state, onTap, onExit)
        }
    }
}

@Composable
private fun Board(state: MatchUiState, onTap: (MatchTile) -> Unit, onExit: () -> Unit) {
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
    var elapsed by remember { mutableStateOf(0) }
    val paused = LocalMascotHost.current.current != null
    LaunchedEffect(paused) {
        while (!paused) {
            delay(1000)
            elapsed++
        }
    }
    // A found pair and a missed one each sound once; the count tells pairs apart.
    val sounds = LocalAnswerSounds.current
    LaunchedEffect(state.matched.size) { if (state.matched.isNotEmpty()) sounds.play(true) }
    LaunchedEffect(state.wrong) { if (state.wrong.isNotEmpty()) sounds.play(false) }
    Column(Modifier.fillMaxSize().padding(horizontal = Spacing.md)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { confirmExit = true }) {
                Icon(Icons.Rounded.Close, stringResource(CoreR.string.exit_session), modifier = Modifier.size(28.dp))
            }
            LexiconProgressBar(
                progress = state.matched.size.toFloat() / state.pairs,
                modifier = Modifier.weight(1f),
                color = LexiconTheme.colors.accentMatch,
                height = 16.dp,
            )
        }
        Spacer(Modifier.height(Spacing.xs))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(CoreR.string.match_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    stringResource(CoreR.string.match_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                HudChip(Icons.Rounded.Timer, "%d:%02d".format(elapsed / 60, elapsed % 60), MaterialTheme.colorScheme.onSurfaceVariant)
                // Keeps the last streak number on screen while the chip fades away.
                val streakShown = remember { intArrayOf(2) }
                if (state.combo >= 2) streakShown[0] = state.combo
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.combo >= 2,
                    enter = scaleIn(spring(Spring.DampingRatioMediumBouncy)) + fadeIn(),
                    exit = scaleOut() + fadeOut(),
                ) {
                    Box(Modifier.popOnChange(streakShown[0])) {
                        HudChip(Icons.Rounded.LocalFireDepartment, stringResource(CoreR.string.match_combo, streakShown[0]), LexiconTheme.colors.streak)
                    }
                }
            }
        }
        Spacer(Modifier.height(Spacing.md))
        Row(
            Modifier.fillMaxWidth().weight(1f).padding(bottom = Spacing.md),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                state.english.forEachIndexed { i, tile -> Tile(tile, state, onTap, Modifier.weight(1f).staggeredEntrance(i * 2, "match-${tile.key}")) }
            }
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                state.turkish.forEachIndexed { i, tile -> Tile(tile, state, onTap, Modifier.weight(1f).staggeredEntrance(i * 2 + 1, "match-${tile.key}")) }
            }
        }
    }
}

@Composable
private fun HudChip(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, tint: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
        Text(text, style = MaterialTheme.typography.labelLarge, color = tint)
    }
}

@Composable
private fun Tile(tile: MatchTile, state: MatchUiState, onTap: (MatchTile) -> Unit, modifier: Modifier = Modifier) {
    val lexicon = LexiconTheme.colors
    val scheme = MaterialTheme.colorScheme
    val matched = tile.wordId in state.matched
    val wrong = tile.key in state.wrong
    val selected = state.selected == tile
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(wrong) { if (wrong) haptics.performHapticFeedback(HapticFeedbackType.LongPress) }
    val (container, line) = when {
        matched -> lexicon.successContainer to lexicon.success
        wrong -> lexicon.dangerContainer to lexicon.danger
        selected -> scheme.primaryContainer to scheme.primary
        else -> scheme.surface to scheme.outlineVariant
    }
    val settle by animateFloatAsState(if (matched) 0.92f else if (selected) 1.05f else 1f, spring(Spring.DampingRatioMediumBouncy), label = "tileSettle")
    // A solved pair steps back after its celebration, leaving the open ones in front.
    val presence by animateFloatAsState(if (matched) 0.6f else 1f, tween(400, delayMillis = if (matched) 700 else 0), label = "tilePresence")
    val lifted by animateFloatAsState(if (selected) 1f else 0f, spring(Spring.DampingRatioMediumBouncy), label = "tileLift")
    TactileBox(
        modifier = modifier.fillMaxWidth().heightIn(max = 110.dp).graphicsLayer { scaleX = settle; scaleY = settle; alpha = presence; translationY = -3.dp.toPx() * lifted }
            .shakeWhen(wrong).popWhen(matched).sparkleWhen(matched, lexicon.success, particles = 8),
        shape = MaterialTheme.shapes.medium,
        container = container,
        edgeColor = line,
        borderColor = line,
        borderWidth = 2.dp,
        onClick = { onTap(tile) },
        enabled = !matched,
    ) {
        Box(Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
            Text(
                tile.text,
                style = if (tile.isEnglish) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 19.sp),
                color = if (matched) scheme.onSurface.copy(alpha = 0.55f) else scheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MatchResultScreen(result: MatchResult, onDone: () -> Unit) {
    val ratio = if (result.pairs > 0) result.clean.toFloat() / result.pairs else 0f
    SessionCelebrations(result.session)
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Spacer(Modifier.height(Spacing.lg))
            ResultMascot(ratio, Modifier.staggeredEntrance(0, "match-bird"))
            ScoreRing(ratio)
            Text(
                stringResource(if (result.mistakes == 0) CoreR.string.match_perfect else CoreR.string.match_done),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.staggeredEntrance(3, "match-title"),
            )
            Text(
                stringResource(CoreR.string.match_summary, result.clean, result.pairs, result.mistakes, result.seconds),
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
                )
            } else if (!result.progressSaved) {
                Text(
                    stringResource(CoreR.string.progress_not_saved),
                    style = MaterialTheme.typography.bodyMedium,
                    color = LexiconTheme.colors.danger,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(Spacing.sm))
            result.session?.takeIf { !it.savedOffline }?.let { session ->
                SessionRewardsCard(session)
                session.newBadges.takeIf { it.isNotEmpty() }?.let { NewBadgesSection(it) }
            }
        }
        Box(Modifier.fillMaxWidth().padding(Spacing.md)) {
            LexiconButton(text = stringResource(CoreR.string.done), onClick = onDone, modifier = Modifier.fillMaxWidth())
        }
    }
}
