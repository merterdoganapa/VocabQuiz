package com.mea.feature_auth.domain.repository

import com.mea.feature_auth.domain.model.User

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<User>
    suspend fun isLoggedIn(): Boolean
    suspend fun logout()
} 