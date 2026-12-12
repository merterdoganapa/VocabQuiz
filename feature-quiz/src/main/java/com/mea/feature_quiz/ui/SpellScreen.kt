package com.mea.feature_quiz.ui

import com.mea.core_ui.components.AnswerSound
import com.mea.core_ui.components.MascotSessionMoment
import com.mea.core_ui.components.MascotGuide
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.togetherWith
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.AnimatedContent
import com.mea.core_ui.components.Motion
import com.mea.core_ui.components.ambientBackground
import com.mea.core_ui.components.LexiconLoading
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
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
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.mea.core_data.R as CoreR
import com.mea.core_ui.components.ConfirmDialog
import com.mea.core_ui.components.LexiconOutlinedButton
import com.mea.core_ui.components.LexiconProgressBar
import com.mea.core_ui.components.MessageState
import com.mea.core_ui.components.TactileBox
import com.mea.core_ui.components.edge
import com.mea.core_ui.components.popWhen
import com.mea.core_ui.components.staggeredEntrance
import com.mea.core_ui.components.sparkleWhen
import com.mea.core_ui.components.hopWhen
import com.mea.core_ui.components.popOnChange
import com.mea.core_ui.components.shakeWhen
import com.mea.core_ui.theme.LexiconTheme
import com.mea.core_ui.theme.Spacing

const val SPELL_ROUTE = "spell"

fun NavGraphBuilder.spellScreen(onExit: () -> Unit, onReview: () -> Unit = {}) {
    composable(SPELL_ROUTE) { SpellRoute(onExit = onExit, onReview = onReview) }
}

@Composable
fun SpellRoute(onExit: () -> Unit, onReview: () -> Unit = {}, viewModel: SpellViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SpellScreen(state, viewModel::tapTray, viewModel::tapPlaced, viewModel::hint, viewModel::load, onExit)
    MascotGuide("spell", CoreR.string.guide_spell_title, CoreR.string.guide_spell_text, ready = state.length > 0 && state.result == null)
    state.result?.let { result ->
        MascotSessionMoment(
            ratio = if (result.total > 0) result.clean.toFloat() / result.total else 0f,
            savedOffline = result.session?.savedOffline == true,
            progressSaved = result.progressSaved,
            xpGained = result.session?.xpGained ?: 0,
            onReview = onReview,
        )
    }
}

@Composable
fun SpellScreen(
    state: SpellUiState,
    onTapTray: (LetterTile) -> Unit,
    onTapPlaced: (LetterTile) -> Unit,
    onHint: () -> Unit,
    onRetry: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize().ambientBackground(LexiconTheme.colors.accentSpell).systemBarsPadding()) {
        when {
            state.result != null -> GameResultScreen(
                title = stringResource(CoreR.string.spell_done),
                summary = stringResource(CoreR.string.spell_summary, state.result.clean, state.result.total, state.result.wrongTries),
                ratio = if (state.result.total > 0) state.result.clean.toFloat() / state.result.total else 0f,
                session = state.result.session,
                progressSaved = state.result.progressSaved,
                onDone = onExit,
            )
            state.isLoading || state.isSubmitting -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LexiconLoading(color = LexiconTheme.colors.accentSpell, mascot = true)
            }
            state.hasError -> MessageState(stringResource(CoreR.string.error_generic), actionText = stringResource(CoreR.string.retry), onAction = onRetry)
            state.notEnoughWords -> MessageState(stringResource(CoreR.string.game_not_enough), actionText = stringResource(CoreR.string.back), onAction = onExit)
            else -> Puzzle(state, onTapTray, onTapPlaced, onHint, onExit)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Puzzle(
    state: SpellUiState,
    onTapTray: (LetterTile) -> Unit,
    onTapPlaced: (LetterTile) -> Unit,
    onHint: () -> Unit,
    onExit: () -> Unit,
) {
    val lexicon = LexiconTheme.colors
    val scheme = MaterialTheme.colorScheme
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
    val order = remember(state.index, state.meaning) { state.tray + state.placed }
    val slotColor = when (state.status) {
        SpellStatus.Correct -> lexicon.success
        SpellStatus.Wrong -> lexicon.danger
        SpellStatus.Typing -> lexicon.accentSpell
    }
    AnswerSound(
        when (state.status) {
            SpellStatus.Correct -> true
            SpellStatus.Wrong -> false
            SpellStatus.Typing -> null
        },
    )
    Column(Modifier.fillMaxSize().padding(horizontal = Spacing.md)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { confirmExit = true }) {
                Icon(Icons.Rounded.Close, stringResource(CoreR.string.exit_session), modifier = Modifier.size(28.dp))
            }
            LexiconProgressBar(state.index.toFloat() / state.total, Modifier.weight(1f), color = lexicon.accentSpell, height = 16.dp)
        }
        Spacer(Modifier.height(Spacing.xs))
        Text("${state.index + 1} / ${state.total}", style = MaterialTheme.typography.labelLarge, color = lexicon.accentSpell, modifier = Modifier.popOnChange(state.index))
        Spacer(Modifier.height(Spacing.md))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            com.mea.core_ui.components.Mascot(
                when (state.status) {
                    SpellStatus.Correct -> com.mea.core_ui.components.MascotMood.Cheer
                    SpellStatus.Wrong -> com.mea.core_ui.components.MascotMood.Sad
                    SpellStatus.Typing -> com.mea.core_ui.components.MascotMood.Idle
                },
                size = 88.dp,
            )
        }
        Text(stringResource(CoreR.string.spell_prompt), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium, color = scheme.onSurfaceVariant)
        Spacer(Modifier.height(Spacing.xs))
        AnimatedContent(
            targetState = state.meaning,
            modifier = Modifier.fillMaxWidth(),
            transitionSpec = {
                (slideInHorizontally(tween(380, easing = Motion.Arrive)) { it / 2 } + fadeIn(tween(240)))
                    .togetherWith(slideOutHorizontally(tween(220, easing = Motion.Leave)) { -it / 2 } + fadeOut(tween(160)))
            },
            label = "meaning",
        ) { meaning ->
            Text(meaning, style = MaterialTheme.typography.displaySmall, color = scheme.onBackground, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(Spacing.xl))
        FlowRow(
            Modifier.fillMaxWidth().shakeWhen(state.status == SpellStatus.Wrong).popWhen(state.status == SpellStatus.Correct).sparkleWhen(state.status == SpellStatus.Correct, lexicon.success),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            repeat(state.length) { i ->
                val tile = state.placed.getOrNull(i)
                Slot(tile?.ch?.toString().orEmpty(), filled = tile != null, color = slotColor, modifier = Modifier.hopWhen(state.status == SpellStatus.Correct, i)) { tile?.let(onTapPlaced) }
            }
        }
        Spacer(Modifier.weight(1f))
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Every letter keeps its place; a used one leaves a hollow behind so nothing reshuffles.
            order.forEachIndexed { n, tile ->
                val c = lexicon.accentSpell
                if (tile !in state.tray) {
                    Box(Modifier.size(56.dp).padding(bottom = 4.dp).background(scheme.outlineVariant.copy(alpha = 0.7f), MaterialTheme.shapes.medium))
                    return@forEachIndexed
                }
                TactileBox(Modifier.size(56.dp).staggeredEntrance(n, "tray-${state.index}-${tile.id}"), shape = MaterialTheme.shapes.medium, container = scheme.surface, edgeColor = c.copy(alpha = 0.5f), borderColor = c.copy(alpha = 0.5f), borderWidth = 2.dp, onClick = { onTapTray(tile) }) {
                    Text(tile.ch.uppercaseChar().toString(), style = MaterialTheme.typography.titleLarge, color = scheme.onSurface, modifier = Modifier.align(Alignment.Center))
                }
            }
        }
        Spacer(Modifier.height(Spacing.lg))
        LexiconOutlinedButton(stringResource(CoreR.string.spell_hint), onClick = onHint, icon = Icons.Rounded.Lightbulb, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(Spacing.md))
    }
}

@Composable
private fun Slot(letter: String, filled: Boolean, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    TactileBox(
        modifier.size(width = 44.dp, height = 56.dp),
        shape = MaterialTheme.shapes.medium,
        container = if (filled) color.copy(alpha = 0.14f).compositeOverSurface(scheme.surface) else scheme.surfaceVariant,
        edgeColor = if (filled) color else scheme.outlineVariant,
        borderColor = if (filled) color else scheme.outlineVariant,
        borderWidth = 2.dp,
        onClick = if (filled) onClick else null,
        edge = 3.dp,
    ) {
        // The letter arrives from below, where the tray is.
        val arrive = remember { Animatable(1f) }
        LaunchedEffect(letter) {
            if (letter.isNotEmpty()) {
                arrive.snapTo(0f)
                arrive.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow))
            }
        }
        Text(
            letter.uppercase(), style = MaterialTheme.typography.titleLarge, color = scheme.onSurface, textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.Center).graphicsLayer {
                translationY = (1f - arrive.value) * 46.dp.toPx()
                alpha = arrive.value.coerceIn(0f, 1f)
                scaleX = 1.3f - 0.3f * arrive.value
                scaleY = scaleX
            },
        )
    }
}

private fun androidx.compose.ui.graphics.Color.compositeOverSurface(bg: androidx.compose.ui.graphics.Color) =
    this.compositeOver(bg)
