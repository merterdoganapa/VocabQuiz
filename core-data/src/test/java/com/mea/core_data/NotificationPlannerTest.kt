package com.mea.core_data

import com.mea.core_data.notifications.NotificationPlanner
import com.mea.core_data.notifications.ReminderKind
import com.mea.core_data.notifications.StudySnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationPlannerTest {
    private fun snap(
        studied: Boolean = false, streak: Int = 0, review: Int = 0, today: Int = 0, goal: Int = 10,
    ) = StudySnapshot(studied, streak, review, today, goal)

    @Test
    fun streakInDangerBeatsEverythingElse() {
        assertEquals(ReminderKind.StreakAtRisk, NotificationPlanner.choose(snap(streak = 5, review = 30)))
    }

    @Test
    fun manyDueReviewsComeBeforeTheGenericReminder() {
        assertEquals(ReminderKind.ReviewDue, NotificationPlanner.choose(snap(review = 12)))
        assertEquals(ReminderKind.Daily, NotificationPlanner.choose(snap(review = 3)))
    }

    @Test
    fun aOneDayStreakIsNotYetWorthAlarming() {
        assertEquals(ReminderKind.Daily, NotificationPlanner.choose(snap(streak = 1)))
    }

    @Test
    fun someoneWhoStudiedOnlyHearsAboutAGoalWithinReach() {
        assertEquals(ReminderKind.GoalAlmost, NotificationPlanner.choose(snap(studied = true, today = 7)))
        assertNull(NotificationPlanner.choose(snap(studied = true, today = 10)))
        assertNull(NotificationPlanner.choose(snap(studied = true, today = 2)))
    }

    @Test
    fun quietHoursCoverTheNight() {
        assertTrue(NotificationPlanner.isQuietHour(23))
        assertTrue(NotificationPlanner.isQuietHour(3))
        assertFalse(NotificationPlanner.isQuietHour(8))
        assertFalse(NotificationPlanner.isQuietHour(21))
    }
}
