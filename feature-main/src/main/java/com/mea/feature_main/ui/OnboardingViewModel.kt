package com.mea.feature_main.ui

import androidx.lifecycle.ViewModel
import com.mea.core_data.Analytics
import com.mea.core_data.NoAnalytics
import com.mea.core_data.settings.Reminder
import com.mea.core_data.settings.ReminderApplier
import com.mea.core_data.settings.SettingsStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

private const val TOUR_KEY = "app_tour"
private const val TOUR_VERSION = "1"

/** First-run setup: daily goal, starting level and the reminder. Skipping keeps the defaults. */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val settings: SettingsStore,
    private val reminderApplier: ReminderApplier,
    private val analytics: Analytics = NoAnalytics,
) : ViewModel() {

    private val _done = MutableStateFlow(settings.onboardingDone)
    val done: StateFlow<Boolean> = _done.asStateFlow()

    /** The guided tour runs once, on the first visit to the tabs. */
    val tourSeen: Boolean get() = settings.wasTipShown(TOUR_KEY, TOUR_VERSION)

    fun markTourSeen() {
        settings.markTipShown(TOUR_KEY, TOUR_VERSION)
        // The tour already said hello.
        settings.markTipShown("home_welcome", "once")
    }

    fun onStep(step: Int) = analytics.log("onboarding_step", mapOf("step" to step))

    val defaultGoal: Int get() = settings.dailyGoal.value

    /** The companion is saved as it is picked, so skipping the rest keeps it. */
    val mascot: StateFlow<String> = settings.mascot
    val mascotName: String get() = settings.mascotName.value
    fun setMascot(mascot: String) = settings.setMascot(mascot)
    fun setMascotName(name: String) = settings.setMascotName(name)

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
        // A null goal means the learner skipped the rest.
        analytics.log("onboarding_done", mapOf("skipped" to (goal == null).toString()))
        _done.value = true
    }
}
