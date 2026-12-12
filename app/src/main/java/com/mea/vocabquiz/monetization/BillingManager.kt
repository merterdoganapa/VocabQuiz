package com.mea.vocabquiz.monetization

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.mea.core_data.Analytics
import com.mea.core_data.monetization.ProRepository
import com.mea.vocabquiz.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/** One plan as Play offers it to this user. */
data class Plan(val productId: String, val price: String, val hasTrial: Boolean, val details: ProductDetails, val offerToken: String)

/** Google Play subscriptions. A purchase counts only after the server has verified it. */
@Singleton
class BillingManager @Inject constructor(
    @ApplicationContext context: Context,
    private val pro: ProRepository,
    private val analytics: Analytics,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _plans = MutableStateFlow<List<Plan>>(emptyList())
    val plans: StateFlow<List<Plan>> = _plans.asStateFlow()
    private val _failed = MutableStateFlow(false)
    val failed: StateFlow<Boolean> = _failed.asStateFlow()

    private val client = BillingClient.newBuilder(context)
        .setListener { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) purchases.orEmpty().forEach(::accept)
        }
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .enableAutoServiceReconnection()
        .build()

    private fun whenConnected(action: () -> Unit) {
        if (client.isReady) return action()
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) action()
            }

            override fun onBillingServiceDisconnected() = Unit
        })
    }

    fun loadPlans() = whenConnected {
        _failed.value = false
        val products = listOf(BuildConfig.PRO_YEARLY_ID, BuildConfig.PRO_MONTHLY_ID).map {
            QueryProductDetailsParams.Product.newBuilder().setProductId(it).setProductType(BillingClient.ProductType.SUBS).build()
        }
        client.queryProductDetailsAsync(QueryProductDetailsParams.newBuilder().setProductList(products).build()) { _, result ->
            _plans.value = result.productDetailsList.mapNotNull(::plan).sortedBy { it.productId != BuildConfig.PRO_YEARLY_ID }
        }
    }

    /** The trial offer when this user is still eligible for one, otherwise the plain plan. */
    private fun plan(details: ProductDetails): Plan? {
        val offers = details.subscriptionOfferDetails.orEmpty()
        val trial = offers.firstOrNull { offer -> offer.pricingPhases.pricingPhaseList.any { it.priceAmountMicros == 0L } }
        val offer = trial ?: offers.firstOrNull() ?: return null
        val price = offer.pricingPhases.pricingPhaseList.lastOrNull()?.formattedPrice ?: return null
        return Plan(details.productId, price, trial != null, details, offer.offerToken)
    }

    fun buy(activity: Activity, plan: Plan) = whenConnected {
        _failed.value = false
        analytics.log("purchase_start", mapOf("product" to plan.productId))
        val item = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(plan.details).setOfferToken(plan.offerToken).build()
        client.launchBillingFlow(activity, BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(item)).build())
    }

    /** Picks up purchases made earlier or on another device. */
    fun restore() = whenConnected {
        _failed.value = false
        val params = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()
        client.queryPurchasesAsync(params) { _, purchases -> purchases.forEach(::accept) }
    }

    private fun accept(purchase: Purchase) {
        if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) return
        scope.launch {
            if (!pro.verify(purchase.purchaseToken)) {
                _failed.value = true
                return@launch
            }
            if (!purchase.isAcknowledged) {
                // Unacknowledged purchases are refunded by Play after three days.
                analytics.log("purchase_success")
                val params = AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchase.purchaseToken).build()
                client.acknowledgePurchase(params) {}
            }
        }
    }
}
