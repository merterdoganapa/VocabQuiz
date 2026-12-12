package com.mea.core_data

import com.mea.core_data.monetization.AdPolicy
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdPolicyTest {
    private val day = 24 * 60 * 60 * 1000L
    private val now = 100 * day

    private fun allowed(installed: Long = now - 10 * day, lessons: Int = 2, lastAd: Long = 0, today: Int = 0) =
        AdPolicy.interstitialAllowed(now, installed, lessons, lastAd, today)

    @Test
    fun afterTwoLessonsForASettledUser() = assertTrue(allowed())

    @Test
    fun neverInTheFirstThreeDays() = assertFalse(allowed(installed = now - 2 * day))

    @Test
    fun notAfterEveryLessonNorTooSoonNorTooOften() {
        assertFalse(allowed(lessons = 1))
        assertFalse(allowed(lastAd = now - 60_000))
        assertFalse(allowed(today = AdPolicy.MAX_PER_DAY))
    }
}
