package com.mea.feature_auth

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.mea.core_data.R as CoreR
import com.mea.core_ui.theme.LexiconTheme
import com.mea.feature_auth.ui.LoginScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class LoginScreenTest {
    @get:Rule val rule = createComposeRule()

    private fun str(id: Int) = InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

    private fun show(isLoading: Boolean = false, host: SnackbarHostState = SnackbarHostState(), onGoogle: () -> Unit = {}) {
        rule.setContent {
            LexiconTheme { LoginScreen(isLoading = isLoading, snackbarHostState = host, onGoogleSignIn = onGoogle) }
        }
    }

    @Test
    fun showsWelcomeTextAndBothSignInButtons() {
        show()

        rule.onNodeWithText(str(CoreR.string.welcome_to_vocabquiz)).assertIsDisplayed()
        rule.onNodeWithText(str(CoreR.string.sign_in_with_google)).assertIsDisplayed()
        rule.onNodeWithText(str(CoreR.string.sign_in_with_email)).assertIsDisplayed()
    }

    @Test
    fun googleButtonInvokesCallback() {
        var clicks = 0
        show(onGoogle = { clicks++ })

        rule.onNodeWithText(str(CoreR.string.sign_in_with_google)).performClick()

        assertEquals(1, clicks)
    }

    @Test
    fun googleButtonIsReplacedByProgressWhileLoading() {
        show(isLoading = true)

        rule.onNodeWithText(str(CoreR.string.sign_in_with_google)).assertDoesNotExist()
    }

    @Test
    fun errorMessageIsShownInSnackbar() {
        val host = SnackbarHostState()
        rule.setContent {
            LexiconTheme {
                LaunchedEffect(Unit) { host.showSnackbar("Network down") }
                LoginScreen(isLoading = false, snackbarHostState = host, onGoogleSignIn = {})
            }
        }

        rule.onNodeWithText("Network down").assertIsDisplayed()
    }
}
