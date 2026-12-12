package com.mea.feature_main

import com.mea.feature_main.domain.model.DailyCount
import com.mea.feature_main.ui.axisTop
import com.mea.feature_main.ui.busiestWeekday
import com.mea.feature_main.ui.weekOverWeek
import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StatsInsightsTest {
    private val start = LocalDate.parse("2026-11-02") // a Monday

    private fun days(vararg studied: Int) =
        studied.mapIndexed { i, n -> DailyCount(start.plusDays(i.toLong()).toString(), n, correct = n) }

    @Test
    fun `compares the last seven days with the seven before`() {
        val (week, before) = weekOverWeek(days(1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 5, 5))
        assertEquals(10, week.studied)
        assertEquals(2, week.activeDays)
        assertEquals(7, before.studied)
        assertEquals(100, week.accuracy)
    }

    @Test
    fun `accuracy is null without answers`() {
        assertNull(weekOverWeek(days(0, 0)).first.accuracy)
    }

    @Test
    fun `the busiest weekday needs three study days`() {
        assertNull(busiestWeekday(days(5, 9)))
        assertEquals(DayOfWeek.TUESDAY, busiestWeekday(days(5, 9, 2)))
    }

    @Test
    fun `the chart axis rounds up to a readable number`() {
        assertEquals(10, axisTop(0))
        assertEquals(40, axisTop(34))
        assertEquals(2000, axisTop(1200))
    }
}
