package com.mea.feature_auth

import android.content.Context

/** What [com.mea.feature_auth.ui.LoginViewModel] needs from Google/Firebase sign-in. */
interface AuthClient {
    /**
     * Shows Google's account picker over [activityContext] and signs in to Firebase with the choice.
     * Returns null when the user closes the picker.
     */
    suspend fun signIn(activityContext: Context): SignInResult?
    suspend fun signOut()
}

/** Tells whether the device is online and the user-facing message to show when it is not. */
interface ConnectivityInfo {
    fun isOnline(): Boolean
    fun offlineMessage(): String
}
