package com.mea.feature_auth.ui

import com.mea.feature_auth.domain.model.User

sealed class LoginUiState {
    data object Initial : LoginUiState()
    data object Loading : LoginUiState()
    data class Success(val user: User) : LoginUiState()
    data class Error(val message: String) : LoginUiState()
} 