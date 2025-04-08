package com.mea.feature_auth.ui

import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.mea.core_data.TokenManager
import com.mea.core_navigation.Navigator
import com.mea.feature_auth.GoogleAuthUiClient
import com.mea.feature_auth.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val tokenManager: TokenManager,
    private val googleAuthUiClient: GoogleAuthUiClient,
    private val navigator: Navigator
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Initial)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()
    private val auth = FirebaseAuth.getInstance()

    init {
        checkExistingSession()
    }

    private fun checkExistingSession() {
        viewModelScope.launch {
            try {
                val currentUser = auth.currentUser
                if (currentUser != null) {
                    val idToken = currentUser.getIdToken(true).await().token
                    if (idToken != null) {
                        tokenManager.saveTokens(idToken, idToken)
                        _uiState.value = LoginUiState.Success(idToken)
                        return@launch
                    }
                } else {
                    _uiState.value = LoginUiState.Error("Not found any user")
                }
            } catch (e: Exception) {
                _uiState.value = LoginUiState.Error(e.message ?: "Kimlik doğrulama başarısız")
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
            signInResult.let {
                //_loginState.value = LoginState.Success(signInResult.data?.idToken ?: "")
            } ?: run {
                println("Sign In Result Data is null")
            }
        }
    }


} 