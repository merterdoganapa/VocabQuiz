package com.mea.feature_quiz.ui

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Animatable
import com.mea.core_ui.components.ambientBackground
import com.mea.core_ui.components.LexiconLoading
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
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
import com.mea.core_ui.components.TactileBox
import com.mea.core_ui.components.edge
import com.mea.core_ui.components.popWhen
import com.mea.core_ui.components.AnimatedCounter
import com.mea.core_ui.components.flicker
import com.mea.core_ui.components.breathe
import com.mea.core_ui.components.staggeredEntrance
import com.mea.core_ui.components.sparkleWhen
import com.mea.core_ui.components.pulseWhen
import com.mea.core_ui.components.popOnChange
import com.mea.core_ui.components.shakeWhen
import com.mea.core_ui.theme.LexiconTheme
import com.mea.core_ui.theme.Spacing

const val SPEED_ROUTE = "speed"

fun NavGraphBuilder.speedScreen(onExit: () -> Unit) {
    composable(SPEED_ROUTE) { SpeedRoute(onExit = onExit) }
}

@Composable
fun SpeedRoute(onExit: () -> Unit, viewModel: SpeedViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SpeedScreen(state, onStart = viewModel::start, onAnswer = viewModel::answer, onRetry = viewModel::load, onExit = onExit)
}

@Composable
fun SpeedScreen(
    state: SpeedUiState,
    onStart: () -> Unit,
    onAnswer: (Boolean) -> Unit,
    onRetry: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize().ambientBackground(LexiconTheme.colors.accentSpeed).systemBarsPadding()) {
        when {
            state.result != null -> GameResultScreen(
                title = stringResource(CoreR.string.speed_done),
                summary = stringResource(CoreR.string.speed_summary, state.result.correct, state.result.total, state.result.bestCombo),
                ratio = if (state.result.total > 0) state.result.correct.toFloat() / state.result.total else 0f,
                session = state.result.session,
                progressSaved = state.result.progressSaved,
                onDone = onExit,
            )
            state.isLoading || state.isSubmitting -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LexiconLoading(color = LexiconTheme.colors.accentSpeed, mascot = true)
            }
            state.hasError -> MessageState(stringResource(CoreR.string.error_generic), actionText = stringResource(CoreR.string.retry), onAction = onRetry)
            state.notEnoughWords -> MessageState(stringResource(CoreR.string.game_not_enough), actionText = stringResource(CoreR.string.back), onAction = onExit)
            !state.playing -> Intro(onStart, onExit)
            else -> Round(state, onAnswer, onExit)
        }
    }
}

@Composable
private fun Intro(onStart: () -> Unit, onExit: () -> Unit) {
    val accent = LexiconTheme.colors.accentSpeed
    BackHandler(onBack = onExit)
    // 0 = waiting for the button; 3, 2, 1 = counting down before the clock starts.
    var countdown by remember { mutableStateOf(0) }
    LaunchedEffect(countdown) {
        if (countdown > 0) {
            kotlinx.coroutines.delay(750)
            if (countdown == 1) onStart()
            countdown--
        }
    }
    if (countdown > 0) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            TactileBox(Modifier.size(180.dp).popOnChange(countdown), shape = MaterialTheme.shapes.extraLarge, container = accent, edgeColor = accent.edge(0.35f), borderColor = null) {
                Text("$countdown", style = MaterialTheme.typography.displayLarge, color = androidx.compose.ui.graphics.Color.White, modifier = Modifier.align(Alignment.Center))
            }
        }
        return
    }
    Column(Modifier.fillMaxSize().padding(Spacing.lg), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) {
            TactileBox(Modifier.size(96.dp).breathe(0.06f), shape = MaterialTheme.shapes.extraLarge, container = accent, edgeColor = accent.edge(0.35f), borderColor = null) {
                Text("60", style = MaterialTheme.typography.displaySmall, color = androidx.compose.ui.graphics.Color.White, modifier = Modifier.align(Alignment.Center))
            }
        }
        Spacer(Modifier.height(Spacing.lg))
        Text(stringResource(CoreR.string.speed_title), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.staggeredEntrance(1, "speed-title"))
        Spacer(Modifier.height(Spacing.xs))
        Text(stringResource(CoreR.string.speed_intro), modifier = Modifier.staggeredEntrance(2, "speed-intro"), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(Spacing.xl))
        LexiconButton(stringResource(CoreR.string.speed_start), onClick = { countdown = 3 }, modifier = Modifier.fillMaxWidth().staggeredEntrance(3, "speed-start").breathe())
    }
}

@Composable
private fun Round(state: SpeedUiState, onAnswer: (Boolean) -> Unit, onExit: () -> Unit) {
    val lexicon = LexiconTheme.colors
    val scheme = MaterialTheme.colorScheme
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
    val cardColor by animateColorAsState(
        when (state.feedback) {
            true -> lexicon.successContainer
            false -> lexicon.dangerContainer
            null -> scheme.surface
        },
        label = "speedCard",
    )
    val cardLine = when (state.feedback) {
        true -> lexicon.success
        false -> lexicon.danger
        null -> scheme.outlineVariant
    }
    Column(Modifier.fillMaxSize().padding(horizontal = Spacing.md)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { confirmExit = true }) {
                Icon(Icons.Rounded.Close, stringResource(CoreR.string.exit_session), modifier = Modifier.size(28.dp))
            }
            LexiconProgressBar(state.secondsLeft.toFloat() / SPEED_SECONDS, Modifier.weight(1f), color = if (state.secondsLeft <= 10) lexicon.danger else lexicon.accentSpeed, height = 16.dp)
            Text("${state.secondsLeft}", style = MaterialTheme.typography.titleLarge, color = if (state.secondsLeft <= 10) lexicon.danger else scheme.onBackground, modifier = Modifier.padding(start = Spacing.sm).pulseWhen(state.secondsLeft <= 10))
        }
        Spacer(Modifier.height(Spacing.md))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(CoreR.string.speed_title), style = MaterialTheme.typography.titleMedium, color = scheme.onSurfaceVariant)
            if (state.combo >= 2) {
                Row(Modifier.popOnChange(state.combo), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.LocalFireDepartment, null, tint = lexicon.streak, modifier = Modifier.size(18.dp).flicker())
                    Text(stringResource(CoreR.string.match_combo, state.combo), style = MaterialTheme.typography.labelLarge, color = lexicon.streak)
                }
            }
            AnimatedCounter(state.correct, style = MaterialTheme.typography.titleLarge, color = lexicon.accentSpeed)
        }
        Box(Modifier.fillMaxWidth().weight(0.4f), contentAlignment = Alignment.BottomCenter) { PlusOne(state.correct) }
        TactileBox(
            Modifier.fillMaxWidth().shakeWhen(state.feedback == false).popWhen(state.feedback == true).sparkleWhen(state.feedback == true, lexicon.success),
            shape = MaterialTheme.shapes.extraLarge,
            container = cardColor,
            edgeColor = cardLine,
            borderColor = cardLine,
            borderWidth = 2.dp,
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = 40.dp).popOnChange(state.word + state.shown), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(state.word, style = MaterialTheme.typography.displaySmall, color = scheme.onSurface, textAlign = TextAlign.Center)
                Spacer(Modifier.height(Spacing.sm))
                Text("=", style = MaterialTheme.typography.titleLarge, color = scheme.onSurfaceVariant)
                Spacer(Modifier.height(Spacing.sm))
                Text(state.shown, style = MaterialTheme.typography.headlineMedium, color = scheme.onSurface, textAlign = TextAlign.Center)
            }
        }
        Spacer(Modifier.weight(0.6f))
        Row(Modifier.fillMaxWidth().padding(bottom = Spacing.lg), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            AnswerButton(Icons.Rounded.Close, stringResource(CoreR.string.speed_false), lexicon.danger, Modifier.weight(1f)) { onAnswer(false) }
            AnswerButton(Icons.Rounded.Check, stringResource(CoreR.string.speed_true), lexicon.success, Modifier.weight(1f)) { onAnswer(true) }
        }
    }
}

/** "+1" floating up and fading each time the score rises. */
@Composable
private fun PlusOne(score: Int) {
    val rise = remember { Animatable(1f) }
    LaunchedEffect(score) {
        if (score > 0) {
            rise.snapTo(0f)
            rise.animateTo(1f, tween(700))
        }
    }
    Text(
        "+1",
        style = MaterialTheme.typography.displaySmall,
        color = LexiconTheme.colors.success,
        modifier = Modifier.graphicsLayer {
            alpha = 1f - rise.value
            translationY = -60.dp.toPx() * rise.value
        },
    )
}

@Composable
private fun AnswerButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier, onClick: () -> Unit) {
    TactileBox(modifier, shape = MaterialTheme.shapes.large, container = color, edgeColor = color.edge(0.35f), borderColor = null, onClick = onClick) {
        Column(Modifier.fillMaxWidth().padding(vertical = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(32.dp))
            Text(label, style = MaterialTheme.typography.titleMedium, color = androidx.compose.ui.graphics.Color.White)
        }
    }
}
