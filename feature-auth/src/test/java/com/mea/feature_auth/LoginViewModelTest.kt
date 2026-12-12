package com.mea.feature_auth

import android.app.Activity
import android.content.Context
import com.mea.core_data.data.TokenCleaner
import com.mea.core_data.data.UserData
import com.mea.core_data.data.UserManager
import com.mea.feature_auth.ui.LoginUiState
import com.mea.feature_auth.ui.LoginViewModel
import com.mea.feature_auth.ui.SessionChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

/** The android.jar used by unit tests cannot build these framework classes, so skip their constructors. */
@Suppress("UNCHECKED_CAST")
private fun <T> blank(type: Class<T>): T {
    val unsafe = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe")
        .apply { isAccessible = true }.get(null)
    return unsafe.javaClass.getMethod("allocateInstance", Class::class.java).invoke(unsafe, type) as T
}

private val user = UserData(idToken = "id-token", userId = "uid", username = "Ada", profilePictureUrl = null)

private class FakeAuthClient : AuthClient {
    var result: () -> SignInResult? = { SignInResult(user, null) }
    var signInCalls = 0
    var signOutError: Exception? = null
    var signOutCalls = 0

    override suspend fun signIn(activityContext: Context): SignInResult? {
        signInCalls++
        return result()
    }

    override suspend fun signOut() {
        signOutCalls++
        signOutError?.let { throw it }
    }
}

private class FakeTokenCleaner : TokenCleaner {
    var clears = 0
    override suspend fun clearTokens() {
        clears++
    }
}

private class FakeConnectivity(var online: Boolean = true) : ConnectivityInfo {
    override fun isOnline() = online
    override fun offlineMessage() = "offline-message"
}

class LoginViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val auth = FakeAuthClient()
    private val activity = blank(Activity::class.java)
    private val tokens = FakeTokenCleaner()
    private val connectivity = FakeConnectivity()
    private val users = UserManager()
    private var session: SessionChecker = SessionChecker { Result.success(user) }

    private fun viewModel() = LoginViewModel(
        sessionChecker = { session() },
        tokenCleaner = tokens,
        userManager = users,
        authClient = auth,
        connectivity = connectivity,
    )

    @Test
    fun `starts in initial state`() {
        assertEquals(LoginUiState.Initial, viewModel().uiState.value)
    }

    @Test
    fun `existing session logs in and stores the user`() {
        val vm = viewModel()

        vm.checkExistingSession()

        assertEquals(LoginUiState.Success("id-token"), vm.uiState.value)
        assertEquals(user, users.getUserData())
    }

    @Test
    fun `missing session reports the failure message`() {
        session = SessionChecker { Result.failure(Exception("User not found")) }
        val vm = viewModel()

        vm.checkExistingSession()

        assertEquals(LoginUiState.Initial, vm.uiState.value)
        assertNull(users.getUserData())
    }

    @Test
    fun `session check that throws becomes an error state`() {
        session = SessionChecker { throw IllegalStateException("boom") }
        val vm = viewModel()

        vm.checkExistingSession()

        assertEquals(LoginUiState.Error("boom"), vm.uiState.value)
    }

    @Test
    fun `google sign in with a user succeeds`() {
        val vm = viewModel()

        vm.onGoogleSignInClick(activity)

        assertEquals(LoginUiState.Success("id-token"), vm.uiState.value)
    }

    @Test
    fun `closing the account picker changes nothing and shows no error`() {
        auth.result = { null }
        val vm = viewModel()

        vm.onGoogleSignInClick(activity)

        assertEquals(LoginUiState.Initial, vm.uiState.value)
    }

    @Test
    fun `a result without a user is an error, not a success`() {
        auth.result = { SignInResult(null, "token rejected") }
        val vm = viewModel()

        vm.onGoogleSignInClick(activity)

        assertEquals(LoginUiState.Error("token rejected"), vm.uiState.value)
    }

    @Test
    fun `a result without user or message uses the default message`() {
        auth.result = { SignInResult(null, null) }
        val vm = viewModel()

        vm.onGoogleSignInClick(activity)

        assertEquals(LoginUiState.Error("Sign-in failed"), vm.uiState.value)
    }

    @Test
    fun `a thrown sign in error shows its message`() {
        auth.result = { throw IllegalStateException("play services missing") }
        val vm = viewModel()

        vm.onGoogleSignInClick(activity)

        assertEquals(LoginUiState.Error("play services missing"), vm.uiState.value)
    }

    @Test
    fun `a sign in failure while offline shows the offline message`() {
        auth.result = { throw RuntimeException("network") }
        connectivity.online = false
        val vm = viewModel()

        vm.onGoogleSignInClick(activity)

        assertEquals(LoginUiState.Error("offline-message"), vm.uiState.value)
    }

    @Test
    fun `sign out clears tokens and user`() {
        users.setUserData(user)
        val vm = viewModel()

        vm.signOut()

        assertEquals(1, auth.signOutCalls)
        assertEquals(1, tokens.clears)
        assertNull(users.getUserData())
    }

    @Test
    fun `sign out clears local state even when remote sign out fails`() {
        users.setUserData(user)
        auth.signOutError = RuntimeException("offline")
        val vm = viewModel()

        vm.signOut()

        assertEquals(1, tokens.clears)
        assertNull(users.getUserData())
    }
}
