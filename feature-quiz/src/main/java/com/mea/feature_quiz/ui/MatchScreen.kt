package com.mea.feature_quiz.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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

fun NavGraphBuilder.matchScreen(onExit: () -> Unit) {
    composable(MATCH_ROUTE) { MatchRoute(onExit = onExit) }
}

@Composable
fun MatchRoute(onExit: () -> Unit, viewModel: MatchViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MatchScreen(state, onTap = viewModel::tap, onRetry = viewModel::load, onExit = onExit)
}

@Composable
fun MatchScreen(
    state: MatchUiState,
    onTap: (MatchTile) -> Unit,
    onRetry: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize().systemBarsPadding()) {
        when {
            state.result != null -> MatchResultScreen(state.result, onDone = onExit)
            state.isLoading || state.isSubmitting -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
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
            dismissText = stringResource(CoreR.string.cancel),
            onConfirm = onExit,
            onDismiss = { confirmExit = false },
        )
    }
    Column(Modifier.fillMaxSize().padding(horizontal = Spacing.md)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { confirmExit = true }) {
                Icon(Icons.Rounded.Close, stringResource(CoreR.string.exit_session), modifier = Modifier.size(28.dp))
            }
            LexiconProgressBar(
                progress = state.matched.size.toFloat() / state.pairs,
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.primary,
                height = 16.dp,
            )
        }
        Spacer(Modifier.height(Spacing.xs))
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
        Spacer(Modifier.height(Spacing.md))
        Row(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                state.english.forEach { Tile(it, state, onTap) }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                state.turkish.forEach { Tile(it, state, onTap) }
            }
        }
    }
}

@Composable
private fun Tile(tile: MatchTile, state: MatchUiState, onTap: (MatchTile) -> Unit) {
    val lexicon = LexiconTheme.colors
    val scheme = MaterialTheme.colorScheme
    val matched = tile.wordId in state.matched
    val wrong = tile.key in state.wrong
    val selected = state.selected == tile
    val (container, line) = when {
        matched -> lexicon.successContainer to lexicon.success
        wrong -> lexicon.dangerContainer to lexicon.danger
        selected -> scheme.primaryContainer to scheme.primary
        else -> scheme.surface to scheme.outlineVariant
    }
    TactileBox(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        container = container,
        edgeColor = line,
        borderColor = line,
        borderWidth = 2.dp,
        onClick = { onTap(tile) },
        enabled = !matched,
    ) {
        Box(Modifier.fillMaxWidth().defaultMinSize(minHeight = 64.dp).padding(12.dp), contentAlignment = Alignment.Center) {
            Text(
                tile.text,
                style = if (tile.isEnglish) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
                color = if (matched) scheme.onSurface.copy(alpha = 0.55f) else scheme.onSurface,
                textAlign = TextAlign.Center,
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
            ScoreRing(ratio)
            Text(
                stringResource(if (result.mistakes == 0) CoreR.string.match_perfect else CoreR.string.match_done),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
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
