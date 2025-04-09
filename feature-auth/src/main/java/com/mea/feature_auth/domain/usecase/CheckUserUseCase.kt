package com.mea.feature_auth.domain.usecase

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class CheckUserUseCase @Inject constructor() {
    suspend operator fun invoke(): Result<String> {
        val currentUser = FirebaseAuth.getInstance().currentUser
        currentUser?.let {
            val idToken = it.getIdToken(true).await().token
            if (idToken != null) {
                return Result.success(idToken)
            }
        }
        return Result.failure(Exception("User not found"))
    }
}