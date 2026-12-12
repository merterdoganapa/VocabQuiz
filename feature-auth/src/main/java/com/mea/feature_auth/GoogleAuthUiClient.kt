package com.mea.feature_auth

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.mea.core_data.data.TokenManager
import com.mea.core_data.data.UserData
import com.mea.core_data.data.UserManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton
import com.mea.core_data.R as CoreR

/** The OAuth web client of the Firebase project; Google issues the ID token for it. */
private const val SERVER_CLIENT_ID = "714699711276-m28a8k7vo4jt0jft1fujrme9fh4vhh8t.apps.googleusercontent.com"

@Singleton
class GoogleAuthUiClient @Inject constructor(
    private val credentialManager: CredentialManager,
    private val tokenManager: TokenManager,
    private val userManager: UserManager
) : AuthClient {
    private val auth = Firebase.auth

    override suspend fun signIn(activityContext: Context): SignInResult? {
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(SERVER_CLIENT_ID).build())
            .build()
        val credential = try {
            credentialManager.getCredential(activityContext, request).credential
        } catch (e: GetCredentialCancellationException) {
            return null
        } catch (e: NoCredentialException) {
            return SignInResult(null, activityContext.getString(CoreR.string.no_google_account))
        }
        if (credential !is CustomCredential) return SignInResult(null, null)

        return try {
            val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
            val user = auth.signInWithCredential(GoogleAuthProvider.getCredential(googleIdToken, null)).await().user
            user?.getIdToken(false)?.await()?.token?.let { tokenManager.saveTokens(it, it) }
            val userData = user?.run {
                UserData(
                    userId = uid,
                    username = displayName,
                    profilePictureUrl = photoUrl?.toString(),
                    idToken = googleIdToken
                )
            }
            userManager.setUserData(userData)
            SignInResult(data = userData, errorMessage = null)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            SignInResult(data = null, errorMessage = e.message)
        }
    }

    override suspend fun signOut() {
        // Firebase first: the app is signed out even if the credential providers cannot be told.
        auth.signOut()
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
    }
}

data class SignInResult(
    val data: UserData?,
    val errorMessage: String?
)
