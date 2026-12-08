package com.mea.core_data.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.gson.reflect.TypeToken
import com.mea.core_network.HttpMethod
import com.mea.core_network.NetworkError
import com.mea.core_network.NetworkRequestable
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenManager @Inject constructor(
    private val context: Context,
    private val dataStore: DataStore<Preferences>
) : TokenCleaner {
    companion object {
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
    }

    suspend fun getValidToken(): String {
        val token = getAccessToken()
        return token ?: throw NetworkError.Unauthorized
    }

    suspend fun refreshToken(networkManager: NetworkRequestable) {
        val refreshToken = getRefreshToken() ?: throw NetworkError.Unauthorized

        val response: RefreshTokenResponse = networkManager.request(
            "/auth/refresh",
            HttpMethod.POST,
            mapOf("refreshToken" to refreshToken),
            emptyMap(),
            object : TypeToken<RefreshTokenResponse>() {}
        )

        saveTokens(response.accessToken, response.refreshToken)
    }

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = accessToken
            preferences[REFRESH_TOKEN_KEY] = refreshToken
        }
    }

    private suspend fun getAccessToken(): String? {
        return dataStore.data.first()[ACCESS_TOKEN_KEY]
    }

    suspend fun getRefreshToken(): String? {
        return dataStore.data.first()[REFRESH_TOKEN_KEY]
    }

    override suspend fun clearTokens() {
        dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN_KEY)
            preferences.remove(REFRESH_TOKEN_KEY)
        }
    }
}

data class RefreshTokenResponse(
    val accessToken: String,
    val refreshToken: String
)

/** The part of [TokenManager] that sign-out needs. */
interface TokenCleaner {
    suspend fun clearTokens()
}
