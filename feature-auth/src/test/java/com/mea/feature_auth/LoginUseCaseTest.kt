package com.mea.feature_auth

import com.mea.feature_auth.domain.model.User
import com.mea.feature_auth.domain.repository.AuthRepository
import com.mea.feature_auth.domain.usecase.LoginUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginUseCaseTest {
    private class FakeAuthRepository : AuthRepository {
        var calls = 0
        override suspend fun login(email: String, password: String): Result<User> {
            calls++
            return Result.failure(IllegalStateException("backend"))
        }

        override suspend fun isLoggedIn() = false
        override suspend fun logout() = Unit
    }

    @Test
    fun `blank credentials are rejected without calling the repository`() = runBlocking {
        val repo = FakeAuthRepository()
        val useCase = LoginUseCase(repo)

        assertTrue(useCase("", "pw").exceptionOrNull() is IllegalArgumentException)
        assertTrue(useCase("a@b.c", "  ").exceptionOrNull() is IllegalArgumentException)
        assertEquals(0, repo.calls)
    }

    @Test
    fun `valid credentials are forwarded to the repository`() = runBlocking {
        val repo = FakeAuthRepository()

        val result = LoginUseCase(repo)("a@b.c", "pw")

        assertEquals(1, repo.calls)
        assertTrue(result.exceptionOrNull() is IllegalStateException)
    }
}
