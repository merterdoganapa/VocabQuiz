package com.mea.core_data.monetization

import android.content.Context
import com.google.gson.reflect.TypeToken
import com.mea.core_data.data.UserManager
import com.mea.core_network.HttpMethod
import com.mea.core_network.NetworkRequestable
import com.mea.core_network.Response
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** XP added by a rewarded ad. */
data class XpBonus(val bonusXp: Int = 0, val totalXp: Int = 0)

private data class EntitlementDto(val pro: Boolean = false, val expiresAt: Long = 0)
private data class FreezeDto(val freezes: Int = 0)
private class EntitlementResponse : Response<EntitlementDto>()
private class BonusResponse : Response<XpBonus>()
private class FreezeResponse : Response<FreezeDto>()

/**
 * Pro access and ad rewards. Pro holds when either the store (RevenueCat, on this device) or the server says so:
 * the store knows about a purchase at once, the server about one made elsewhere. What unlocks server content is
 * the server's own check. Both answers are remembered for the signed-in user until the paid period ends.
 */
@Singleton
class ProRepository @Inject constructor(
    @ApplicationContext context: Context,
    private val network: NetworkRequestable,
    private val userManager: UserManager,
) {
    private val prefs = context.getSharedPreferences("vocabquiz_pro", Context.MODE_PRIVATE)
    private val _isPro = MutableStateFlow(stored())
    val isPro: StateFlow<Boolean> = _isPro.asStateFlow()

    private val userId get() = userManager.getUserData()?.userId.orEmpty()

    private fun stored(): Boolean =
        maxOf(prefs.getLong(EXPIRES, 0), prefs.getLong(STORE_EXPIRES, 0)) > System.currentTimeMillis()

    /** Forgets what was known about another account before anything is written for this one. */
    private fun claim() {
        if (prefs.getString(OWNER, userId) != userId) prefs.edit().clear().apply()
        prefs.edit().putString(OWNER, userId).apply()
    }

    private fun remember(key: String, expiresAt: Long) {
        claim()
        prefs.edit().putLong(key, expiresAt).apply()
        _isPro.value = stored()
    }

    /** What the store says this user owns: when it ends, or 0 for nothing. */
    fun fromStore(expiresAt: Long) {
        if (userId.isNotEmpty()) remember(STORE_EXPIRES, expiresAt)
    }

    /** Asks the server; on failure keeps what was known, unless it belonged to someone else. */
    suspend fun refresh() {
        if (userId.isEmpty()) return
        claim()
        _isPro.value = stored()
        val answer = quietly { entitlement() } ?: return
        remember(EXPIRES, if (answer.pro) answer.expiresAt else 0)
    }

    suspend fun doubleXp(sessionId: String): XpBonus? = quietly {
        network.request(
            endpoint = "/api/claim-reward",
            method = HttpMethod.POST,
            body = mapOf("type" to "double_xp", "sessionId" to sessionId),
            responseType = object : TypeToken<BonusResponse>() {},
        ).data
    }

    /** The new number of streak freezes, or null when none could be added. */
    suspend fun claimFreeze(): Int? = quietly {
        network.request(
            endpoint = "/api/claim-reward",
            method = HttpMethod.POST,
            body = mapOf("type" to "freeze"),
            responseType = object : TypeToken<FreezeResponse>() {},
        ).data?.freezes
    }

    private suspend fun entitlement(): EntitlementDto? = network.request(
        endpoint = "/api/get-entitlement",
        method = HttpMethod.POST,
        body = emptyMap<String, String>(),
        responseType = object : TypeToken<EntitlementResponse>() {},
    ).data

    private suspend fun <T> quietly(call: suspend () -> T): T? = try {
        call()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

    private companion object {
        const val OWNER = "owner"
        const val EXPIRES = "expires_at"
        const val STORE_EXPIRES = "store_expires_at"
    }
}
