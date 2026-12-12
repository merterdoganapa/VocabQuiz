package com.mea.vocabquiz.monetization

import android.content.Context
import android.util.Log
import com.mea.core_data.Analytics
import com.mea.core_data.data.UserManager
import com.mea.core_data.monetization.ProRepository
import com.mea.core_network.AppLanguage
import com.mea.vocabquiz.BuildConfig
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.LogLevel
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration
import com.revenuecat.purchases.PurchasesException
import com.revenuecat.purchases.awaitCustomerInfo
import com.revenuecat.purchases.awaitLogIn
import com.revenuecat.purchases.interfaces.UpdatedCustomerInfoListener
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** The RevenueCat entitlement that unlocks Pro. Its products are yearly, monthly and weekly. */
const val PRO_ENTITLEMENT = "vocabquiz_pro"

/**
 * Subscriptions through RevenueCat. Customers are identified by the signed-in user's id, so Pro follows the
 * account and the server can ask RevenueCat about the same person.
 */
@Singleton
class PurchasesManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userManager: UserManager,
    private val pro: ProRepository,
    private val analytics: Analytics,
) {
    /** False without an API key; then nothing can be bought and the SDK is never touched. */
    val available: Boolean = BuildConfig.REVENUECAT_API_KEY.isNotEmpty()

    private val userId get() = userManager.getUserData()?.userId.orEmpty()

    private fun purchases(): Purchases? {
        if (!available) return null
        if (!Purchases.isConfigured) {
            Purchases.logLevel = if (BuildConfig.DEBUG) LogLevel.DEBUG else LogLevel.WARN
            Purchases.configure(
                PurchasesConfiguration.Builder(context, BuildConfig.REVENUECAT_API_KEY)
                    .appUserID(userId.ifEmpty { null })
                    .build(),
            )
            Purchases.sharedInstance.updatedCustomerInfoListener = UpdatedCustomerInfoListener(::accept)
        }
        return Purchases.sharedInstance
    }

    /** Matches RevenueCat to the signed-in account and reads what it owns. Offline, the SDK answers from its cache. */
    suspend fun sync() {
        val purchases = purchases() ?: return
        val id = userId
        if (id.isEmpty()) return
        try {
            val info = if (purchases.appUserID == id) purchases.awaitCustomerInfo() else purchases.awaitLogIn(id).customerInfo
            accept(info)
        } catch (e: PurchasesException) {
            Log.w(TAG, "Could not read customer info: ${e.code} ${e.underlyingErrorMessage.orEmpty()}")
        }
    }

    /** Readies the SDK for a paywall or the Customer Center, in the language the app is shown in. */
    fun prepareScreens(): Boolean {
        val purchases = purchases() ?: return false
        purchases.overridePreferredUILocale(AppLanguage.current(context))
        return true
    }

    /** Also called by the SDK whenever a purchase, renewal or restore changes what the customer owns. */
    fun accept(info: CustomerInfo) {
        // An answer about anyone but the signed-in user says nothing about them.
        if (Purchases.sharedInstance.appUserID != userId) return
        val entitlement = info.entitlements.active[PRO_ENTITLEMENT]
        // No expiry date means it never runs out.
        pro.fromStore(if (entitlement == null) 0 else entitlement.expirationDate?.time ?: Long.MAX_VALUE)
    }

    fun purchaseStarted(productId: String) = analytics.log("purchase_start", mapOf("product" to productId))
    fun purchaseCompleted() = analytics.log("purchase_success")
    fun purchaseFailed(code: String) = analytics.log("purchase_error", mapOf("code" to code))

    private companion object {
        const val TAG = "Purchases"
    }
}
