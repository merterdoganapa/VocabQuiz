package com.mea.feature_splash.ui

sealed class SplashUiState {
    data object Initial : SplashUiState()
    data object Loading : SplashUiState()
    data object Success : SplashUiState()
    data class Error(val message: String) : SplashUiState()
}