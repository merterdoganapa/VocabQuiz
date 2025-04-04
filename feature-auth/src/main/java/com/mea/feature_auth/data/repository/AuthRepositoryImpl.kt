package com.mea.feature_auth.data.repository
import com.mea.feature_auth.domain.model.User
import com.mea.feature_auth.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor() : AuthRepository {
    // TODO: Implement actual authentication logic with backend
    override suspend fun login(email: String, password: String): Result<User> {
        return if (email == "test@test.com" && password == "password") {
            Result.success(
                User(
                    id = "1",
                    email = email,
                    name = "Test User"
                )
            )
        } else {
            Result.failure(IllegalArgumentException("Invalid credentials"))
        }
    }

    override suspend fun isLoggedIn(): Boolean {
        return false // TODO: Implement actual check
    }

    override suspend fun logout() {
        // TODO: Implement actual logout
    }
}