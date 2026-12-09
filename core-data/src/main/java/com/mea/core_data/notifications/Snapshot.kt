package com.mea.core_data.notifications

import com.mea.core_data.settings.SettingsStore
import java.time.LocalDate

/** Builds the day's [StudySnapshot] from what the device remembers; stale numbers count as "nothing yet today". */
fun SettingsStore.studySnapshot(today: LocalDate = LocalDate.now()): StudySnapshot {
    val todayText = today.toString()
    val yesterdayText = today.minusDays(1).toString()
    val studiedToday = lastStudyDate == todayText
    val alive = studiedToday || lastStudyDate == yesterdayText
    return StudySnapshot(
        studiedToday = studiedToday,
        streak = if (alive) knownStreak else 0,
        reviewDue = knownReviewDue,
        todayStudied = if (knownDate == todayText) knownTodayStudied else 0,
        dailyGoal = dailyGoal.value,
    )
}
