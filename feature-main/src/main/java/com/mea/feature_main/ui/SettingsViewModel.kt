package com.mea.feature_main.ui

import androidx.lifecycle.ViewModel
import com.mea.core_data.settings.Reminder
import com.mea.core_data.settings.ReminderApplier
import com.mea.core_data.settings.SettingsStore
import com.mea.core_data.settings.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsStore,
    private val reminderApplier: ReminderApplier,
) : ViewModel() {

    val dailyGoal: StateFlow<Int> = settings.dailyGoal
    val reminder: StateFlow<Reminder> = settings.reminder
    val themeMode: StateFlow<ThemeMode> = settings.themeMode
    val soundEffects: StateFlow<Boolean> = settings.soundEffects
    fun setSoundEffects(enabled: Boolean) = settings.setSoundEffects(enabled)
    val flashcardLevel: StateFlow<String?> = settings.flashcardLevel
    val flashcardCategory: StateFlow<String?> = settings.flashcardCategory
    val flashcardTopic: StateFlow<String?> = settings.flashcardTopic

    val mascot: StateFlow<String> = settings.mascot
    val mascotName: StateFlow<String> = settings.mascotName

    fun setMascot(mascot: String) = settings.setMascot(mascot)
    fun setMascotName(name: String) = settings.setMascotName(name)

    fun setFlashcardLevel(level: String?) = settings.setFlashcardLevel(level)
    fun setFlashcardCategory(category: String?) = settings.setFlashcardCategory(category)
    fun setFlashcardTopic(topic: String?) = settings.setFlashcardTopic(topic)

    fun setThemeMode(mode: ThemeMode) = settings.setThemeMode(mode)

    fun setDailyGoal(goal: Int) = settings.setDailyGoal(goal)

    fun setReminderEnabled(enabled: Boolean) = update(settings.reminder.value.copy(enabled = enabled))

    fun setReminderTime(hour: Int, minute: Int) = update(settings.reminder.value.copy(hour = hour, minute = minute))

    private fun update(reminder: Reminder) {
        settings.setReminder(reminder)
        reminderApplier.apply(reminder)
    }
}
