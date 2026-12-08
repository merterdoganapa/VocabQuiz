package com.mea.feature_auth.ui

import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mea.core_data.data.TokenManager
import com.mea.core_data.data.UserManager
import com.mea.core_data.isInternetAvailable
import com.mea.feature_auth.GoogleAuthUiClient
import com.mea.feature_auth.domain.usecase.CheckUserUseCase
import com.mea.feature_auth.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val checkUserUseCase: CheckUserUseCase,
    private val tokenManager: TokenManager,
    private val userManager: UserManager,
    private val googleAuthUiClient: GoogleAuthUiClient,
    @ApplicationContext val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Initial)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun checkExistingSession() {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            try {
                checkUserUseCase()
                    .onSuccess {
                        userManager.setUserData(it)
                        _uiState.value = LoginUiState.Success(it.idToken)
                    }
                    .onFailure {
                        _uiState.value = LoginUiState.Error(it.message ?: "Unknown error occurred")
                    }
            } catch (e: Exception) {
                _uiState.value = LoginUiState.Error(e.message ?: "Unknown error occurred")
            }
        }
    }

    fun onGoogleSignInClick(launcher: ActivityResultLauncher<IntentSenderRequest>) {
        viewModelScope.launch {
            try {
                val signInIntentSender = googleAuthUiClient.signIn()
                launcher.launch(
                    IntentSenderRequest.Builder(
                        signInIntentSender ?: return@launch
                    ).build()
                )
            } catch (e: Exception) {
                if (!context.isInternetAvailable()) {
                    _uiState.value = LoginUiState.Error(
                        context.getString(com.mea.core_data.R.string.check_internet_connection)
                            ?: "Unknown error occurred"
                    )
                } else {
                    _uiState.value =
                        LoginUiState.Error(e.localizedMessage ?: "An unexpected error occurred")
                }
            }
        }
    }

    fun onSignInResult(intent: Intent?) {
        viewModelScope.launch {
            val signInResult = googleAuthUiClient.signInWithIntent(
                intent = intent ?: return@launch
            )
            val userData = signInResult.data
            _uiState.value = if (userData != null) {
                LoginUiState.Success(userData.idToken)
            } else {
                LoginUiState.Error(signInResult.errorMessage ?: "Sign-in failed")
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            try {
                googleAuthUiClient.signOut()
                tokenManager.clearTokens()
                userManager.clearUserData()
            } catch (e: Exception) {
                println(e)
            }
        }
    }


} 