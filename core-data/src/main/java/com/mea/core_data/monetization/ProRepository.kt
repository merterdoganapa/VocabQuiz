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
 * Pro access and ad rewards. The server decides both; the last answer is remembered for the signed-in user so
 * Pro also holds offline until the paid period ends.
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

    private fun stored(): Boolean = prefs.getLong(EXPIRES, 0) > System.currentTimeMillis()

    private fun remember(entitlement: EntitlementDto) {
        prefs.edit().putString(OWNER, userId).putLong(EXPIRES, if (entitlement.pro) entitlement.expiresAt else 0).apply()
        _isPro.value = entitlement.pro
    }

    /** Asks the server; on failure keeps what was known, unless it belonged to someone else. */
    suspend fun refresh() {
        if (userId.isEmpty()) return
        if (prefs.getString(OWNER, userId) != userId) remember(EntitlementDto())
        quietly { entitlement("/api/get-entitlement", emptyMap()) }?.let(::remember)
    }

    /** True when the server accepted the purchase. */
    suspend fun verify(purchaseToken: String): Boolean {
        val result = quietly { entitlement("/api/verify-purchase", mapOf("purchaseToken" to purchaseToken)) } ?: return false
        if (result.pro) remember(result)
        return result.pro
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

    private suspend fun entitlement(endpoint: String, body: Map<String, String>): EntitlementDto? = network.request(
        endpoint = endpoint,
        method = HttpMethod.POST,
        body = body,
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
    }
}
