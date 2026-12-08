package com.mea.feature_splash

import androidx.compose.ui.test.junit4.createComposeRule
import com.mea.core_ui.theme.LexiconTheme
import com.mea.feature_splash.ui.SplashScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SplashScreenTest {
    @get:Rule val rule = createComposeRule()

    @Test
    fun finishesExactlyOnceAfterTheSplashDuration() {
        var finished = 0
        rule.mainClock.autoAdvance = false
        rule.setContent { LexiconTheme { SplashScreen(onFinished = { finished++ }) } }

        rule.mainClock.advanceTimeBy(500)
        assertEquals(0, finished)

        rule.mainClock.advanceTimeBy(3_000)
        rule.waitForIdle()
        assertEquals(1, finished)
    }
}
