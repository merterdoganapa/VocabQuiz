package com.mea.feature_main.ui

import androidx.lifecycle.ViewModel
import com.mea.core_data.settings.Reminder
import com.mea.core_data.settings.ReminderApplier
import com.mea.core_data.settings.SettingsStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/** First-run setup: daily goal, starting level and the reminder. Skipping keeps the defaults. */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val settings: SettingsStore,
    private val reminderApplier: ReminderApplier,
) : ViewModel() {

    private val _done = MutableStateFlow(settings.onboardingDone)
    val done: StateFlow<Boolean> = _done.asStateFlow()

    val defaultGoal: Int get() = settings.dailyGoal.value

    /** Saves the choices that were made (null goal means "leave it") and ends onboarding. */
    fun finish(goal: Int?, level: String?, reminderOn: Boolean, hour: Int, minute: Int) {
        if (goal != null) {
            settings.setDailyGoal(goal)
            settings.setFlashcardLevel(level)
        }
        if (reminderOn) {
            val reminder = Reminder(enabled = true, hour = hour, minute = minute)
            settings.setReminder(reminder)
            reminderApplier.apply(reminder)
        }
        settings.onboardingDone = true
        _done.value = true
    }
}
