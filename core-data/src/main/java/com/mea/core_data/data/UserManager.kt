package com.mea.core_data.data

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserManager @Inject constructor() {
    private var userData: UserData? = null

    fun setUserData(userData: UserData?) {
        this.userData = userData
    }

    fun clearUserData() {
        this.userData = null
    }

    fun getUserData(): UserData? = userData

}

data class UserData(
    val idToken: String,
    val userId: String,
    val username: String?,
    val profilePictureUrl: String?
)