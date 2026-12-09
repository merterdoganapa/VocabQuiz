package com.mea.core_data.notifications

/** The reasons the app may nudge the user, most important first. */
enum class ReminderKind { StreakAtRisk, ReviewDue, GoalAlmost, Daily }

/** What the device last knew about the user's day; the reminder worker has no network access of its own. */
data class StudySnapshot(
    val studiedToday: Boolean,
    /** Streak that is still alive today (0 once a day was skipped). */
    val streak: Int,
    val reviewDue: Int,
    val todayStudied: Int,
    val dailyGoal: Int,
)

object NotificationPlanner {
    const val QUIET_START_HOUR = 22
    const val QUIET_END_HOUR = 8
    const val REVIEW_DUE_MIN = 10
    const val STREAK_RISK_MIN = 2

    /** No notification between 22:00 and 08:00. */
    fun isQuietHour(hour: Int): Boolean = hour >= QUIET_START_HOUR || hour < QUIET_END_HOUR

    /**
     * The single most useful nudge for [s], or null when there is nothing worth saying. A user who already
     * studied today only hears about a goal that is within reach.
     */
    fun choose(s: StudySnapshot): ReminderKind? {
        if (s.studiedToday) {
            val half = s.dailyGoal / 2
            return if (s.todayStudied in half until s.dailyGoal && s.todayStudied > 0) ReminderKind.GoalAlmost else null
        }
        return when {
            s.streak >= STREAK_RISK_MIN -> ReminderKind.StreakAtRisk
            s.reviewDue >= REVIEW_DUE_MIN -> ReminderKind.ReviewDue
            else -> ReminderKind.Daily
        }
    }
}
