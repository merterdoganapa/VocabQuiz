package com.mea.feature_auth.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mea.core_data.Analytics
import com.mea.core_data.NoAnalytics
import com.mea.core_data.data.TokenCleaner
import com.mea.core_data.data.UserManager
import com.mea.feature_auth.AuthClient
import com.mea.feature_auth.ConnectivityInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val sessionChecker: SessionChecker,
    private val tokenCleaner: TokenCleaner,
    private val userManager: UserManager,
    private val authClient: AuthClient,
    private val connectivity: ConnectivityInfo,
    private val analytics: Analytics = NoAnalytics,
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Initial)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun checkExistingSession() {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            try {
                sessionChecker()
                    .onSuccess {
                        userManager.setUserData(it)
                        _uiState.value = LoginUiState.Success(it.idToken)
                    }
                    // No saved session is the normal state of a new or signed-out user, not an error to report.
                    .onFailure { _uiState.value = LoginUiState.Initial }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = LoginUiState.Error(e.message ?: "Unknown error occurred")
            }
        }
    }

    private var signInJob: Job? = null

    /** [activityContext] is only used to show Google's picker and is not kept. */
    fun onGoogleSignInClick(activityContext: Context) {
        if (signInJob?.isActive == true) return
        signInJob = viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            try {
                val result = authClient.signIn(activityContext)
                val userData = result?.data
                _uiState.value = when {
                    result == null -> LoginUiState.Initial
                    userData != null -> LoginUiState.Success(userData.idToken).also { analytics.log("login_success") }
                    else -> error(result.errorMessage)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = error(e.localizedMessage)
            }
        }
    }

    private fun error(message: String?) = LoginUiState.Error(
        if (!connectivity.isOnline()) connectivity.offlineMessage() else message ?: "Sign-in failed",
    )

    /** Local state is always cleared, even when the remote sign-out fails. */
    fun signOut() {
        viewModelScope.launch {
            try {
                authClient.signOut()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
            tokenCleaner.clearTokens()
            userManager.clearUserData()
        }
    }
}
