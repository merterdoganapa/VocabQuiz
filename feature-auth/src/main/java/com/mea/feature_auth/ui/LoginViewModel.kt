package com.mea.feature_auth.ui

import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.lifecycle.viewModelScope
import com.mea.core_data.data.TokenManager
import com.mea.core_data.data.UserManager
import com.mea.core_data.base.BaseViewModel
import com.mea.feature_auth.GoogleAuthUiClient
import com.mea.feature_auth.domain.usecase.CheckUserUseCase
import com.mea.feature_auth.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val checkUserUseCase: CheckUserUseCase,
    private val tokenManager: TokenManager,
    private val userManager: UserManager,
    private val googleAuthUiClient: GoogleAuthUiClient
) : BaseViewModel() {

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

    fun login(email: String, password: String) {
//        viewModelScope.launch {
//            _uiState.value = LoginUiState.Loading
//            try {
//                loginUseCase(email, password)
//                    .onSuccess {
//                        _uiState.value = LoginUiState.Success(it)
//                    }
//                    .onFailure {
//                        _uiState.value = LoginUiState.Error(it.message ?: "Unknown error occurred")
//                    }
//            } catch (e: Exception) {
//                _uiState.value = LoginUiState.Error(e.message ?: "Unknown error occurred")
//            }
//        }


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
                println(e)
//                if (!context.isInternetAvailable()) {
//                    _loginState.value =
//                        LoginState.Error(context.getString(R.string.internet_connection_error))
//                } else {
//                    _loginState.value =
//                        LoginState.Error(e.localizedMessage ?: "An unexpected error occurred")
//                }
            }
        }
    }

    fun onSignInResult(intent: Intent?) {
        viewModelScope.launch {
            val signInResult = googleAuthUiClient.signInWithIntent(
                intent = intent ?: return@launch
            )
            _uiState.value = LoginUiState.Success(signInResult.data?.idToken ?: "")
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