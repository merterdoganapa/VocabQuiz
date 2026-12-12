package com.mea.vocabquiz.monetization

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.mea.core_data.Analytics
import com.mea.core_data.monetization.AdPolicy
import com.mea.core_data.settings.SettingsStore
import com.mea.core_data.today
import com.mea.vocabquiz.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Loads and shows ads. Nothing starts before the consent check allows it, and nothing at all for Pro.
 * `ads_rewarded_enabled` and `ads_interstitial_enabled` in Remote Config switch the two kinds without a release.
 */
@Singleton
class AdsManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settings: SettingsStore,
    private val analytics: Analytics,
) {
    private val prefs = context.getSharedPreferences("vocabquiz_ads", Context.MODE_PRIVATE)
    private val config = FirebaseRemoteConfig.getInstance()

    private val _rewardedReady = MutableStateFlow(false)
    val rewardedReady: StateFlow<Boolean> = _rewardedReady.asStateFlow()
    private val _privacyOptions = MutableStateFlow(false)
    val privacyOptions: StateFlow<Boolean> = _privacyOptions.asStateFlow()

    private var rewarded: RewardedAd? = null
    private var interstitial: InterstitialAd? = null
    private var started = false
    private var asked = false
    private var isPro = false

    init {
        // Full-screen ads stay off until the numbers say people come back; rewarded ones are opt-in anyway.
        config.setDefaultsAsync(mapOf(REWARDED_SWITCH to true, INTERSTITIAL_SWITCH to BuildConfig.DEBUG))
        config.fetchAndActivate()
    }

    fun setPro(pro: Boolean) {
        isPro = pro
        if (pro) {
            rewarded = null
            interstitial = null
            _rewardedReady.value = false
        } else {
            load()
        }
    }

    /** Asks for consent where the law wants it, then starts the SDK. Safe to call on every visit home. */
    fun prepare(activity: Activity) {
        if (isPro || asked) return load()
        asked = true
        val consent = UserMessagingPlatform.getConsentInformation(context)
        consent.requestConsentInfoUpdate(
            activity, ConsentRequestParameters.Builder().build(),
            { UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { start(consent) } },
            { asked = false },
        )
        // An answer from an earlier run is enough to begin while the check above is in flight.
        start(consent)
    }

    private fun start(consent: ConsentInformation) {
        _privacyOptions.value =
            consent.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        if (started || !consent.canRequestAds()) return
        started = true
        MobileAds.initialize(context) { load() }
    }

    fun showPrivacyOptions(activity: Activity) = UserMessagingPlatform.showPrivacyOptionsForm(activity) {}

    private fun load() {
        if (!started || isPro) return
        if (rewarded == null && BuildConfig.ADMOB_REWARDED_ID.isNotEmpty() && config.getBoolean(REWARDED_SWITCH)) {
            RewardedAd.load(context, BuildConfig.ADMOB_REWARDED_ID, AdRequest.Builder().build(), object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    if (isPro) return
                    rewarded = ad
                    _rewardedReady.value = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) = Unit
            })
        }
        if (interstitial == null && BuildConfig.ADMOB_INTERSTITIAL_ID.isNotEmpty() && config.getBoolean(INTERSTITIAL_SWITCH)) {
            InterstitialAd.load(context, BuildConfig.ADMOB_INTERSTITIAL_ID, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    if (!isPro) interstitial = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) = Unit
            })
        }
    }

    fun showRewarded(activity: Activity, onEarned: () -> Unit) {
        val ad = rewarded ?: return
        rewarded = null
        _rewardedReady.value = false
        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            // The reward is applied once the ad is gone, so its result is seen.
            override fun onAdDismissedFullScreenContent() {
                if (earned) onEarned()
                load()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) = load()
        }
        analytics.log("ad_offered", mapOf("kind" to "rewarded"))
        ad.show(activity) {
            earned = true
            analytics.log("ad_watched", mapOf("kind" to "rewarded"))
        }
    }

    /** Called when the learner is back home after finishing a lesson. */
    fun onLessonClosed(activity: Activity) {
        val ad = interstitial ?: return
        if (isPro || !config.getBoolean(INTERSTITIAL_SWITCH)) return
        val now = System.currentTimeMillis()
        val today = Date().today()
        val shownToday = if (prefs.getString(DAY, null) == today) prefs.getInt(COUNT, 0) else 0
        val installed = context.packageManager.getPackageInfo(context.packageName, 0).firstInstallTime
        val since = settings.lessonsFinished - prefs.getInt(LESSONS_AT_AD, 0)
        if (!AdPolicy.interstitialAllowed(now, installed, since, prefs.getLong(LAST_AD, 0), shownToday)) return

        interstitial = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() = load()
            override fun onAdFailedToShowFullScreenContent(error: AdError) = load()
        }
        prefs.edit().putLong(LAST_AD, now).putString(DAY, today).putInt(COUNT, shownToday + 1)
            .putInt(LESSONS_AT_AD, settings.lessonsFinished).apply()
        analytics.log("ad_watched", mapOf("kind" to "interstitial"))
        ad.show(activity)
    }

    private companion object {
        const val REWARDED_SWITCH = "ads_rewarded_enabled"
        const val INTERSTITIAL_SWITCH = "ads_interstitial_enabled"
        const val LAST_AD = "last_ad_at"
        const val DAY = "day"
        const val COUNT = "count"
        const val LESSONS_AT_AD = "lessons_at_ad"
    }
}
