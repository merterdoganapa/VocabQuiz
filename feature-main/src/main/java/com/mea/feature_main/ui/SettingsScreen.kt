package com.mea.feature_main.ui

import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pets
import com.mea.core_data.settings.DEFAULT_MASCOT_NAME
import com.mea.core_ui.components.MascotPicker
import com.mea.core_ui.components.MascotKind
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.graphics.vector.ImageVector
import com.mea.core_ui.theme.LexiconTheme
import com.mea.core_ui.components.floatY
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.ui.graphics.Color
import com.mea.core_ui.components.LexiconTimePickerDialog
import com.mea.core_ui.components.staggeredEntrance
import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.material.icons.rounded.Language
import androidx.compose.ui.platform.LocalContext
import com.mea.core_network.AppLanguage
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mea.core_data.R as CoreR
import com.mea.core_data.settings.DAILY_GOAL_OPTIONS
import com.mea.core_data.settings.Reminder
import com.mea.core_data.settings.ThemeMode
import com.mea.core_ui.components.LexiconCard
import com.mea.core_ui.components.TactileChip
import com.mea.core_ui.theme.Spacing

@Composable
fun SettingsRoute(onBack: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val goal by viewModel.dailyGoal.collectAsStateWithLifecycle()
    val reminder by viewModel.reminder.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val soundEffects by viewModel.soundEffects.collectAsStateWithLifecycle()
    val level by viewModel.flashcardLevel.collectAsStateWithLifecycle()
    val category by viewModel.flashcardCategory.collectAsStateWithLifecycle()
    val topic by viewModel.flashcardTopic.collectAsStateWithLifecycle()
    val mascot by viewModel.mascot.collectAsStateWithLifecycle()
    val mascotName by viewModel.mascotName.collectAsStateWithLifecycle()
    var permissionDenied by remember { mutableStateOf(false) }

    // Android 13+ needs the notification permission before the first reminder can show.
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionDenied = !granted
        viewModel.setReminderEnabled(true)
    }

    SettingsScreen(
        goal = goal,
        reminder = reminder,
        permissionDenied = permissionDenied,
        onBack = onBack,
        onGoalChange = viewModel::setDailyGoal,
        mascot = MascotKind.fromWire(mascot),
        mascotName = mascotName,
        onMascotChange = { viewModel.setMascot(it.wire) },
        onMascotNameChange = viewModel::setMascotName,
        themeMode = themeMode,
        onThemeChange = viewModel::setThemeMode,
        soundEffects = soundEffects,
        onSoundEffectsChange = viewModel::setSoundEffects,
        level = level, category = category, topic = topic,
        onLevelChange = viewModel::setFlashcardLevel,
        onCategoryChange = viewModel::setFlashcardCategory,
        onTopicChange = viewModel::setFlashcardTopic,
        onReminderToggle = { enabled ->
            if (enabled && Build.VERSION.SDK_INT >= 33) {
                permission.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                permissionDenied = false
                viewModel.setReminderEnabled(enabled)
            }
        },
        onReminderTime = viewModel::setReminderTime,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    goal: Int,
    reminder: Reminder,
    permissionDenied: Boolean,
    onBack: () -> Unit,
    onGoalChange: (Int) -> Unit,
    onReminderToggle: (Boolean) -> Unit,
    onReminderTime: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    themeMode: ThemeMode = ThemeMode.System,
    onThemeChange: (ThemeMode) -> Unit = {},
    soundEffects: Boolean = true,
    onSoundEffectsChange: (Boolean) -> Unit = {},
    level: String? = null,
    category: String? = null,
    topic: String? = null,
    onLevelChange: (String?) -> Unit = {},
    onCategoryChange: (String?) -> Unit = {},
    onTopicChange: (String?) -> Unit = {},
    mascot: MascotKind = MascotKind.Bird,
    mascotName: String = DEFAULT_MASCOT_NAME,
    onMascotChange: (MascotKind) -> Unit = {},
    onMascotNameChange: (String) -> Unit = {},
) {
    var pickingTime by remember { mutableStateOf(false) }
    if (pickingTime) {
        LexiconTimePickerDialog(
            title = stringResource(CoreR.string.reminder_time),
            hour = reminder.hour,
            minute = reminder.minute,
            onConfirm = { h, m -> pickingTime = false; onReminderTime(h, m) },
            onDismiss = { pickingTime = false },
        )
    }
    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(CoreR.string.settings), style = MaterialTheme.typography.headlineSmall) },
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
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            GroupTitle(stringResource(CoreR.string.profile_group_learning))
            LexiconCard(Modifier.fillMaxWidth().staggeredEntrance(0, "settings0")) {
                SectionTitle(Icons.Rounded.Flag, LexiconTheme.colors.accentLearn, stringResource(CoreR.string.daily_goal))
                Row(
                    Modifier.padding(top = Spacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    DAILY_GOAL_OPTIONS.forEach { option ->
                        TactileChip(stringResource(CoreR.string.daily_goal_option, option), goal == option, { onGoalChange(option) })
                    }
                }
            }
            LexiconCard(Modifier.fillMaxWidth().staggeredEntrance(1, "settings1")) {
                SectionTitle(Icons.Rounded.Tune, LexiconTheme.colors.accentMatch, stringResource(CoreR.string.new_words_setting))
                Text(
                    stringResource(CoreR.string.new_words_setting_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(Modifier.padding(top = Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    LevelFilter(level, onLevelChange)
                    CategoryFilter(category, onCategoryChange)
                    TopicFilter(topic, onTopicChange)
                }
            }
            GroupTitle(stringResource(CoreR.string.profile_group_app))
            LanguageCard(Modifier.fillMaxWidth().staggeredEntrance(2, "settings-language"))
            LexiconCard(Modifier.fillMaxWidth().staggeredEntrance(2, "settings2")) {
                SectionTitle(Icons.Rounded.Palette, LexiconTheme.colors.accentSpell, stringResource(CoreR.string.theme_setting))
                Row(
                    Modifier.padding(top = Spacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    ThemeMode.entries.forEach { mode ->
                        TactileChip(stringResource(themeLabel(mode)), themeMode == mode, { onThemeChange(mode) })
                    }
                }
            }
            LexiconCard(Modifier.fillMaxWidth().staggeredEntrance(3, "settings3")) {
                SectionTitle(Icons.Rounded.Notifications, LexiconTheme.colors.streak, stringResource(CoreR.string.reminder_setting))
                Row(Modifier.padding(top = Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(CoreR.string.reminder_setting_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = reminder.enabled, onCheckedChange = onReminderToggle)
                }
                if (reminder.enabled) {
                    Row(Modifier.padding(top = Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(CoreR.string.reminder_time),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = {
                            pickingTime = true
                        }) {
                            Text("%02d:%02d".format(reminder.hour, reminder.minute))
                        }
                    }
                }
                if (permissionDenied) {
                    Text(
                        stringResource(CoreR.string.reminder_permission_denied),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = Spacing.xs),
                    )
                }
            }
            LexiconCard(Modifier.fillMaxWidth().staggeredEntrance(4, "settings-sound")) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        SectionTitle(Icons.Rounded.VolumeUp, LexiconTheme.colors.accentMatch, stringResource(CoreR.string.sound_setting))
                        Text(
                            stringResource(CoreR.string.sound_setting_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = soundEffects, onCheckedChange = onSoundEffectsChange)
                }
            }
            LexiconCard(Modifier.fillMaxWidth().staggeredEntrance(4, "settings4")) {
                SectionTitle(Icons.Rounded.Pets, LexiconTheme.colors.accentQuiz, stringResource(CoreR.string.mascot_setting))
                MascotPicker(mascot, mascotName, onMascotChange, onMascotNameChange, Modifier.padding(top = Spacing.sm))
            }
        }
    }
}

@Composable
private fun LanguageCard(modifier: Modifier) {
    val context = LocalContext.current
    val current = AppLanguage.current(context)
    LexiconCard(modifier) {
        SectionTitle(Icons.Rounded.Language, LexiconTheme.colors.accentLearn, stringResource(CoreR.string.language_setting))
        Row(
            Modifier.padding(top = Spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            AppLanguage.supported.forEach { (code, name) ->
                TactileChip(name, current == code, {
                    if (code != current) {
                        AppLanguage.choose(context, code)
                        if (Build.VERSION.SDK_INT < 33) context.findActivity()?.recreate()
                    }
                })
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun GroupTitle(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = Spacing.xs),
    )
}

@Composable
private fun SectionTitle(icon: ImageVector, tint: Color, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Box(Modifier.floatY(amplitude = 2f).size(36.dp).background(tint, MaterialTheme.shapes.medium), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

private fun themeLabel(mode: ThemeMode): Int = when (mode) {
    ThemeMode.System -> CoreR.string.theme_system
    ThemeMode.Light -> CoreR.string.theme_light
    ThemeMode.Dark -> CoreR.string.theme_dark
}
