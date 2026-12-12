package com.mea.feature_main.ui

import com.mea.core_ui.components.LexiconTimePickerDialog
import android.Manifest
import android.os.Build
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
import com.mea.core_ui.components.LexiconChip
import com.mea.core_ui.theme.Spacing

private const val STEPS = 3

@Composable
fun OnboardingRoute(viewModel: OnboardingViewModel = hiltViewModel()) {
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
    if (pickingTime) {
        LexiconTimePickerDialog(
            title = stringResource(CoreR.string.reminder_time),
            hour = hour,
            minute = minute,
            onConfirm = { h, m -> hour = h; minute = m; pickingTime = false },
            onDismiss = { pickingTime = false },
        )
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(Spacing.lg), verticalArrangement = Arrangement.SpaceBetween) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(CoreR.string.onboarding_step, step + 1, STEPS),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = { viewModel.finish(null, null, false, hour, minute) }) {
                    Text(stringResource(CoreR.string.onboarding_skip))
                }
            }
            Spacer(Modifier.height(Spacing.md))
            when (step) {
                0 -> {
                    Title(CoreR.string.onboarding_goal_title)
                    DAILY_GOAL_OPTIONS.forEach { option ->
                        ChoiceCard(
                            text = stringResource(goalLabel(option)),
                            selected = goal == option,
                            onClick = { goal = option },
                        )
                    }
                }
                1 -> {
                    Title(CoreR.string.onboarding_level_title)
                    ChoiceCard(stringResource(CoreR.string.onboarding_level_all), selected = level == null, onClick = { level = null })
                    FLASHCARD_LEVELS.forEach { option ->
                        ChoiceCard(option, selected = level == option, onClick = { level = option })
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
                    LexiconCard(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(stringResource(CoreR.string.reminder_setting), style = MaterialTheme.typography.titleMedium)
                            Switch(checked = reminderOn, onCheckedChange = { reminderOn = it })
                        }
                        if (reminderOn) {
                            Row(Modifier.fillMaxWidth().padding(top = Spacing.sm), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(stringResource(CoreR.string.reminder_time), style = MaterialTheme.typography.bodyLarge)
                                TextButton(onClick = {
                                    pickingTime = true
                                }) { Text("%02d:%02d".format(hour, minute)) }
                            }
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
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

@Composable
private fun Title(res: Int) {
    Text(stringResource(res), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
}

@Composable
private fun ChoiceCard(text: String, selected: Boolean, onClick: () -> Unit) {
    LexiconCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            if (selected) {
                LexiconChip("✓", containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
    }
}

private fun goalLabel(goal: Int): Int = when (goal) {
    5 -> CoreR.string.onboarding_goal_5
    20 -> CoreR.string.onboarding_goal_20
    else -> CoreR.string.onboarding_goal_10
}
