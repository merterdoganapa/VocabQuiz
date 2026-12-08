package com.mea.core_data

import com.mea.core_data.settings.delayUntilNext
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class ReminderTest {
    private val hour = 3_600_000L

    @Test
    fun `later today when the time is still ahead`() {
        assertEquals(2 * hour, delayUntilNext(LocalDateTime.of(2026, 12, 9, 18, 0), 20, 0))
    }

    @Test
    fun `tomorrow when the time has passed or is now`() {
        assertEquals(22 * hour, delayUntilNext(LocalDateTime.of(2026, 12, 9, 22, 0), 20, 0))
        assertEquals(24 * hour, delayUntilNext(LocalDateTime.of(2026, 12, 9, 20, 0), 20, 0))
    }
}
