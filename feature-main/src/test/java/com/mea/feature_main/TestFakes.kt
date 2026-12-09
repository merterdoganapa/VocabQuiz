package com.mea.feature_main

import com.mea.core_data.settings.Reminder
import com.mea.core_data.settings.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeSettings(goal: Int = 10) : SettingsStore {
    override val dailyGoal = MutableStateFlow(goal)
    override val reminder = MutableStateFlow(Reminder())
    override val flashcardLevel = MutableStateFlow<String?>(null)
    override fun setFlashcardLevel(level: String?) { flashcardLevel.value = level }
    override val flashcardCategory = MutableStateFlow<String?>(null)
    override fun setFlashcardCategory(category: String?) { flashcardCategory.value = category }
    override var lastStudyDate: String? = null
    override fun setDailyGoal(goal: Int) { dailyGoal.value = goal }
    override fun setReminder(reminder: Reminder) { this.reminder.value = reminder }
}
