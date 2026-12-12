package com.mea.feature_main.ui

import androidx.compose.runtime.collectAsState
import com.mea.core_ui.components.MascotPicker
import com.mea.core_ui.components.MascotKind
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.togetherWith
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.AnimatedContent
import com.mea.core_ui.components.TactileBox
import com.mea.core_ui.components.popOnChange
import com.mea.core_ui.components.popWhen
import com.mea.core_ui.components.staggeredEntrance
import com.mea.core_ui.components.ambientBackground
import com.mea.core_ui.components.MascotMood
import com.mea.core_ui.components.Mascot
import com.mea.core_ui.components.LexiconProgressBar
import com.mea.core_ui.components.LexiconTimePickerDialog
import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.mea.core_data.R as CoreR
import com.mea.core_data.settings.DAILY_GOAL_OPTIONS
import com.mea.core_data.settings.FLASHCARD_LEVELS
import com.mea.core_ui.components.LexiconButton
import com.mea.core_ui.components.LexiconCard
import com.mea.core_ui.theme.Spacing

// The feature pages come first, then the four choices.
private const val MASCOT_STEP = INTRO_PAGES
private const val GOAL_STEP = MASCOT_STEP + 1
private const val LEVEL_STEP = MASCOT_STEP + 2
private const val STEPS = MASCOT_STEP + 4

@Composable
fun OnboardingRoute(viewModel: OnboardingViewModel = hiltViewModel()) {
    val mascot by viewModel.mascot.collectAsState()
    var step by rememberSaveable { mutableIntStateOf(0) }
    var goal by rememberSaveable { mutableIntStateOf(viewModel.defaultGoal) }
    var level by rememberSaveable { mutableStateOf<String?>(null) }
    var reminderOn by rememberSaveable { mutableStateOf(true) }
    var hour by rememberSaveable { mutableIntStateOf(20) }
    var minute by rememberSaveable { mutableIntStateOf(0) }

    val finish = { viewModel.finish(goal, level, reminderOn, hour, minute) }
    // Android 13+ needs the permission before the first reminder can show; finish either way.
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { finish() }
    val context = LocalContext.current
    var pickingTime by remember { mutableStateOf(false) }
    var testing by rememberSaveable { mutableStateOf(false) }
    var measured by rememberSaveable { mutableStateOf<String?>(null) }
    if (testing) {
        PlacementQuiz(onResult = { level = it; measured = it; testing = false }, onClose = { testing = false })
        return
    }
    BackHandler(enabled = step > 0) { step-- }
    LaunchedEffect(step) { viewModel.onStep(step) }
    if (pickingTime) {
        LexiconTimePickerDialog(
            title = stringResource(CoreR.string.reminder_time),
            hour = hour,
            minute = minute,
            onConfirm = { h, m -> hour = h; minute = m; pickingTime = false },
            onDismiss = { pickingTime = false },
        )
    }

    Column(
        Modifier.fillMaxSize().ambientBackground().statusBarsPadding().navigationBarsPadding().padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            LexiconProgressBar((step + 1f) / STEPS, Modifier.weight(1f), color = MaterialTheme.colorScheme.primary, height = 14.dp)
            TextButton(onClick = { viewModel.finish(null, null, false, hour, minute) }) {
                Text(stringResource(CoreR.string.onboarding_skip))
            }
        }
        // Each step slides in from the side it is reached from.
        AnimatedContent(
            targetState = step,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                val dir = if (targetState > initialState) 1 else -1
                (slideInHorizontally(tween(340)) { it / 3 * dir } + fadeIn(tween(340)))
                    .togetherWith(slideOutHorizontally(tween(240)) { -it / 3 * dir } + fadeOut(tween(180)))
            },
            label = "onboardingStep",
        ) { page ->
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                if (page == GOAL_STEP || page == STEPS - 1) Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Mascot(if (page == STEPS - 1) MascotMood.Cheer else MascotMood.Happy, size = 110.dp)
                }
                if (page < INTRO_PAGES) IntroPage(page)
                else when (page) {
                    MASCOT_STEP -> {
                        Title(CoreR.string.onboarding_mascot_title)
                        MascotPicker(
                            MascotKind.fromWire(mascot), viewModel.mascotName,
                            { viewModel.setMascot(it.wire) }, viewModel::setMascotName,
                        )
                    }
                    GOAL_STEP -> {
                        Title(CoreR.string.onboarding_goal_title)
                        DAILY_GOAL_OPTIONS.forEachIndexed { i, option ->
                            ChoiceCard(stringResource(goalLabel(option)), goalIcon(option), goal == option, i) { goal = option }
                        }
                    }
                    LEVEL_STEP -> {
                        Title(CoreR.string.onboarding_level_title)
                        PlacementOffer(measured) { testing = true }
                        ChoiceCard(stringResource(CoreR.string.onboarding_level_all), "🌈", level == null, 0) { level = null }
                        FLASHCARD_LEVELS.forEachIndexed { i, option ->
                            ChoiceCard(option, levelIcon(i), level == option, i + 1) { level = option }
                        }
                        Text(
                            stringResource(CoreR.string.onboarding_level_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    else -> {
                        Title(CoreR.string.onboarding_reminder_title)
                        Text(
                            stringResource(CoreR.string.onboarding_reminder_hint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        LexiconCard(Modifier.fillMaxWidth().staggeredEntrance(1, "onb-reminder")) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(stringResource(CoreR.string.reminder_setting), style = MaterialTheme.typography.titleMedium)
                                Switch(checked = reminderOn, onCheckedChange = { reminderOn = it })
                            }
                            if (reminderOn) {
                                Row(Modifier.fillMaxWidth().padding(top = Spacing.sm), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(stringResource(CoreR.string.reminder_time), style = MaterialTheme.typography.bodyLarge)
                                    TextButton(onClick = { pickingTime = true }) {
                                        Text("%02d:%02d".format(hour, minute), style = MaterialTheme.typography.headlineSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
            if (step > 0) {
                TextButton(onClick = { step-- }) { Text(stringResource(CoreR.string.onboarding_back)) }
            }
            LexiconButton(
                text = stringResource(if (step < STEPS - 1) CoreR.string.onboarding_next else CoreR.string.onboarding_start),
                onClick = {
                    when {
                        step < STEPS - 1 -> step++
                        reminderOn && Build.VERSION.SDK_INT >= 33 -> permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        else -> finish()
                    }
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** The way into the level check, or what it found. */
@Composable
private fun PlacementOffer(measured: String?, onStart: () -> Unit) {
    LexiconCard(Modifier.fillMaxWidth().staggeredEntrance(1, "onb-placement"), containerColor = MaterialTheme.colorScheme.primaryContainer) {
        Text(
            if (measured == null) stringResource(CoreR.string.placement_offer) else stringResource(CoreR.string.placement_result, measured),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        LexiconButton(
            stringResource(if (measured == null) CoreR.string.placement_start else CoreR.string.placement_again),
            onClick = onStart,
            modifier = Modifier.fillMaxWidth().padding(top = Spacing.sm),
        )
    }
}

@Composable
private fun Title(res: Int) {
    Text(
        stringResource(res),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ChoiceCard(text: String, icon: String, selected: Boolean, index: Int, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val container by animateColorAsState(if (selected) scheme.primaryContainer else scheme.surface, label = "choice")
    val line = if (selected) scheme.primary else scheme.outlineVariant
    TactileBox(
        modifier = Modifier.fillMaxWidth().staggeredEntrance(index + 1, "choice-$text").popWhen(selected),
        shape = MaterialTheme.shapes.large,
        container = container,
        edgeColor = line,
        borderColor = line,
        borderWidth = 2.dp,
        onClick = onClick,
    ) {
        Row(Modifier.fillMaxWidth().padding(Spacing.md), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(icon, style = MaterialTheme.typography.headlineSmall)
            Text(text, style = MaterialTheme.typography.titleMedium, color = scheme.onSurface, modifier = Modifier.weight(1f))
            if (selected) Icon(Icons.Rounded.CheckCircle, null, tint = scheme.primary, modifier = Modifier.popOnChange(Unit))
        }
    }
}

private fun goalIcon(goal: Int): String = when (goal) {
    5 -> "🌱"
    20 -> "🚀"
    else -> "⚡"
}

private fun levelIcon(index: Int): String = listOf("🐣", "🐥", "🐦", "🦜", "🦅", "🦉").getOrElse(index) { "⭐" }

private fun goalLabel(goal: Int): Int = when (goal) {
    5 -> CoreR.string.onboarding_goal_5
    20 -> CoreR.string.onboarding_goal_20
    else -> CoreR.string.onboarding_goal_10
}
