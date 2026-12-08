package com.mea.feature_auth

import android.content.Intent
import android.content.IntentSender

/** What [com.mea.feature_auth.ui.LoginViewModel] needs from Google/Firebase sign-in. */
interface AuthClient {
    /** Starts One Tap; returns the sender to launch, or null when there is nothing to show. */
    suspend fun signIn(): IntentSender?
    suspend fun signInWithIntent(intent: Intent): SignInResult
    suspend fun signOut()
}

/** Tells whether the device is online and the user-facing message to show when it is not. */
interface ConnectivityInfo {
    fun isOnline(): Boolean
    fun offlineMessage(): String
}
