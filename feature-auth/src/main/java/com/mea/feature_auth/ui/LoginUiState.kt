package com.mea.feature_auth.ui

sealed class LoginUiState {
    data object Initial : LoginUiState()
    data object Loading : LoginUiState()
    data class Success(val idToken: String) : LoginUiState()
    data class Error(val message: String) : LoginUiState()
} 