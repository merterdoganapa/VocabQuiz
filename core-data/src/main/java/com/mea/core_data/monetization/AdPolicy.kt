package com.mea.core_data.monetization

/** When a full-screen ad may follow a finished lesson. Kept free of Android so it can be tested. */
object AdPolicy {
    const val LESSONS_PER_AD = 2
    const val MIN_GAP_MS = 3 * 60 * 1000L
    const val MAX_PER_DAY = 4

    fun interstitialAllowed(
        nowMs: Long,
        lessonsSinceAd: Int,
        lastAdAtMs: Long,
        adsToday: Int,
    ): Boolean =
        lessonsSinceAd >= LESSONS_PER_AD &&
            nowMs - lastAdAtMs >= MIN_GAP_MS &&
            adsToday < MAX_PER_DAY
}
