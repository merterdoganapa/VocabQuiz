package com.mea.feature_auth.domain.usecase

import com.google.firebase.auth.FirebaseAuth
import com.mea.core_data.data.UserData
import kotlinx.coroutines.tasks.await
import com.mea.feature_auth.ui.SessionChecker
import javax.inject.Inject

class CheckUserUseCase @Inject constructor() : SessionChecker {
    override suspend operator fun invoke(): Result<UserData> {
        val currentUser = FirebaseAuth.getInstance().currentUser
        currentUser?.let {
            val idToken = it.getIdToken(true).await().token
            if (idToken != null) {
                val userData = UserData(
                    userId = it.uid,
                    username = it.displayName,
                    profilePictureUrl = it.photoUrl?.toString(),
                    idToken = idToken
                )
                return Result.success(userData)
            }
        }
        return Result.failure(Exception("User not found"))
    }
}