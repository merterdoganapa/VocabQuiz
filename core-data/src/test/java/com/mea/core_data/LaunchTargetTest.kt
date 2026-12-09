package com.mea.core_data

import com.mea.core_data.notifications.LaunchDestination
import com.mea.core_data.notifications.LaunchTarget
import com.mea.core_data.notifications.ReminderKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LaunchTargetTest {
    @Test
    fun reviewNotificationsOpenReviewAndTheRestOpenLearning() {
        assertEquals(LaunchDestination.Review, LaunchTarget.forKind(ReminderKind.ReviewDue))
        assertEquals(LaunchDestination.Learn, LaunchTarget.forKind(ReminderKind.StreakAtRisk))
        assertEquals(LaunchDestination.Learn, LaunchTarget.forKind(ReminderKind.GoalAlmost))
        assertEquals(LaunchDestination.Learn, LaunchTarget.forKind(ReminderKind.Daily))
    }

    @Test
    fun unknownWireValuesAreIgnored() {
        assertNull(LaunchDestination.fromWire("nonsense"))
        assertNull(LaunchDestination.fromWire(null))
        assertEquals(LaunchDestination.Review, LaunchDestination.fromWire("review"))
    }

    @Test
    fun pendingTargetIsClearedWhenConsumed() {
        LaunchTarget.set(LaunchDestination.Learn)
        assertEquals(LaunchDestination.Learn, LaunchTarget.pending.value)
        LaunchTarget.consume()
        assertNull(LaunchTarget.pending.value)
    }
}
