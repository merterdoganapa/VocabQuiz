package com.mea.vocabquiz.monetization

import android.app.Activity
import com.mea.core_data.Analytics
import com.mea.core_data.monetization.ProRepository
import com.mea.core_data.monetization.XpBonus
import com.mea.core_ui.components.Monetization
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
    val billing: BillingManager,
    private val analytics: Analytics,
) : Monetization {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _paywallOpen = MutableStateFlow(false)
    val paywallOpen: StateFlow<Boolean> = _paywallOpen.asStateFlow()

    override val isPro = pro.isPro
    override val rewardedReady = ads.rewardedReady
    override val adPrivacyOptions = ads.privacyOptions

    init {
        scope.launch { pro.isPro.collect(ads::setPro) }
    }

    /** Signed in and on the tabs: find out about Pro, then get ads ready for everyone else. */
    fun onHome(activity: Activity) {
        scope.launch {
            pro.refresh()
            if (!pro.isPro.value) {
                billing.restore()
                ads.prepare(activity)
            }
        }
    }

    fun onLessonClosed(activity: Activity) = ads.onLessonClosed(activity)

    override fun showRewarded(activity: Activity, onEarned: () -> Unit) = ads.showRewarded(activity, onEarned)
    override suspend fun doubleXp(sessionId: String): XpBonus? = pro.doubleXp(sessionId)
    override suspend fun claimFreeze(): Int? = pro.claimFreeze()
    override fun showAdPrivacyOptions(activity: Activity) = ads.showPrivacyOptions(activity)

    override fun openPaywall() {
        analytics.log("paywall_view")
        billing.loadPlans()
        _paywallOpen.value = true
    }

    fun closePaywall() {
        _paywallOpen.value = false
    }
}
