package com.mea.feature_auth.ui

import android.content.Intent
import android.content.IntentSender
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mea.core_data.data.TokenCleaner
import com.mea.core_data.data.UserManager
import com.mea.feature_auth.AuthClient
import com.mea.feature_auth.ConnectivityInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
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

    /** Starts One Tap; [launch] is called with the sender the UI has to launch. */
    fun onGoogleSignInClick(launch: (IntentSender) -> Unit) {
        viewModelScope.launch {
            try {
                val sender = authClient.signIn() ?: return@launch
                launch(sender)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = if (!connectivity.isOnline()) {
                    LoginUiState.Error(connectivity.offlineMessage())
                } else {
                    LoginUiState.Error(e.localizedMessage ?: "An unexpected error occurred")
                }
            }
        }
    }

    fun onSignInResult(intent: Intent?) {
        if (intent == null) return
        viewModelScope.launch {
            val signInResult = try {
                authClient.signInWithIntent(intent)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = LoginUiState.Error(e.localizedMessage ?: "Sign-in failed")
                return@launch
            }
            val userData = signInResult.data
            _uiState.value = if (userData != null) {
                LoginUiState.Success(userData.idToken)
            } else {
                LoginUiState.Error(signInResult.errorMessage ?: "Sign-in failed")
            }
        }
    }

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
