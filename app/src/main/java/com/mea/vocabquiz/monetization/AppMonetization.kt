package com.mea.vocabquiz.monetization

import android.app.Activity
import com.mea.core_data.Analytics
import com.mea.core_data.energy.EnergyRepository
import com.mea.core_data.monetization.ProRepository
import com.mea.core_data.monetization.XpBonus
import com.mea.core_ui.components.Monetization
import com.revenuecat.purchases.CustomerInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppMonetization @Inject constructor(
    private val pro: ProRepository,
    private val ads: AdsManager,
    val purchases: PurchasesManager,
    private val analytics: Analytics,
    private val energyStore: EnergyRepository,
) : Monetization {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _paywallOpen = MutableStateFlow(false)
    val paywallOpen: StateFlow<Boolean> = _paywallOpen.asStateFlow()

    private val _energyOpen = MutableStateFlow(false)
    val energyOpen: StateFlow<Boolean> = _energyOpen.asStateFlow()

    private val _customerCenterOpen = MutableStateFlow(false)
    val customerCenterOpen: StateFlow<Boolean> = _customerCenterOpen.asStateFlow()

    override val energy = energyStore.energy
    override val isPro = pro.isPro
    override val rewardedReady = ads.rewardedReady
    override val adPrivacyOptions = ads.privacyOptions

    init {
        scope.launch {
            pro.isPro.collect {
                ads.setPro(it)
                energyStore.refresh()
            }
        }
    }

    /** Signed in and on the tabs: find out about Pro, then get ads ready for everyone else. */
    fun onHome(activity: Activity) {
        energyStore.refresh()
        scope.launch {
            purchases.sync()
            pro.refresh()
            if (!pro.isPro.value) ads.prepare(activity)
        }
    }

    fun onLessonClosed(activity: Activity) = ads.onLessonClosed(activity)

    override fun showRewarded(activity: Activity, onEarned: () -> Unit) = ads.showRewarded(activity, onEarned)
    override suspend fun doubleXp(sessionId: String): XpBonus? = pro.doubleXp(sessionId)
    override suspend fun claimFreeze(): Int? = pro.claimFreeze()
    override fun showAdPrivacyOptions(activity: Activity) = ads.showPrivacyOptions(activity)

    /** True when a lesson may start; otherwise the energy sheet opens instead. */
    fun startLesson(): Boolean {
        if (energyStore.refresh().canStartLesson) return true
        analytics.log("energy_empty")
        openEnergy()
        return false
    }

    override fun refreshEnergy() {
        energyStore.refresh()
    }

    override fun openEnergy() {
        energyStore.refresh()
        _energyOpen.value = true
    }

    fun closeEnergy() {
        _energyOpen.value = false
    }

    fun prepareAds(activity: Activity) {
        if (!pro.isPro.value) ads.prepare(activity)
    }

    fun watchAdForEnergy(activity: Activity) = ads.showRewarded(activity) { energyStore.addFromAd() }

    override fun openPaywall() {
        analytics.log("paywall_view")
        _paywallOpen.value = true
    }

    fun closePaywall() {
        _paywallOpen.value = false
    }

    /** A purchase or restore went through: unlock now, then let the server check it for itself. */
    fun onPurchased(info: CustomerInfo) {
        purchases.accept(info)
        scope.launch { pro.refresh() }
    }

    override fun openCustomerCenter() {
        _customerCenterOpen.value = true
    }

    fun closeCustomerCenter() {
        _customerCenterOpen.value = false
    }
}
