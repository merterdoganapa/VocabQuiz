package com.mea.core_data

import com.mea.core_data.monetization.AdPolicy
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdPolicyTest {
    private val now = 100 * 24 * 60 * 60 * 1000L

    private fun allowed(lessons: Int = 2, lastAd: Long = 0, today: Int = 0) =
        AdPolicy.interstitialAllowed(now, lessons, lastAd, today)

    @Test
    fun afterTwoLessons() = assertTrue(allowed())

    @Test
    fun notAfterEveryLessonNorTooSoonNorTooOften() {
        assertFalse(allowed(lessons = 1))
        assertFalse(allowed(lastAd = now - 60_000))
        assertFalse(allowed(today = AdPolicy.MAX_PER_DAY))
    }
}
