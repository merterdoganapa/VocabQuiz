package com.mea.core_data.monetization

import android.content.Context
import com.google.gson.reflect.TypeToken
import com.mea.core_data.data.UserManager
import com.mea.core_data.session.Progress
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

private data class FreezeDto(val freezes: Int = 0)
private class BonusResponse : Response<XpBonus>()
private class FreezeResponse : Response<FreezeDto>()

/**
 * Pro access and ad rewards. Who is Pro is known from the store (RevenueCat) alone; the server keeps nothing
 * about it. The last answer is remembered for the signed-in user until the paid period ends. Ad rewards are
 * the server's to give.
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
        prefs.getString(OWNER, userId) == userId && prefs.getLong(EXPIRES, 0) > System.currentTimeMillis()

    /** What the store says this user owns: when it ends, or 0 for nothing. */
    fun fromStore(expiresAt: Long) {
        if (userId.isEmpty()) return
        prefs.edit().putString(OWNER, userId).putLong(EXPIRES, expiresAt).apply()
        _isPro.value = stored()
    }

    /** Re-reads what is remembered, as the signed-in user may have changed or the period ended. */
    fun refresh() {
        _isPro.value = stored()
    }

    suspend fun doubleXp(sessionId: String): XpBonus? = quietly {
        network.request(
            endpoint = "/api/claim-reward",
            method = HttpMethod.POST,
            body = mapOf("type" to "double_xp", "sessionId" to sessionId),
            responseType = object : TypeToken<BonusResponse>() {},
        ).data?.also { Progress.changed() }
    }

    /** The new number of streak freezes, or null when none could be added. */
    suspend fun claimFreeze(): Int? = quietly {
        network.request(
            endpoint = "/api/claim-reward",
            method = HttpMethod.POST,
            body = mapOf("type" to "freeze"),
            responseType = object : TypeToken<FreezeResponse>() {},
        ).data?.freezes?.also { Progress.changed() }
    }

    private suspend fun <T> quietly(call: suspend () -> T): T? = try {
        call()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

    private companion object {
        const val OWNER = "owner"
        const val EXPIRES = "store_expires_at"
    }
}
