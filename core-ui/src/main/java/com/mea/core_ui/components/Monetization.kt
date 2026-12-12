package com.mea.core_ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.mea.core_data.energy.Energy
import com.mea.core_data.monetization.XpBonus
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.mea.core_data.R as CoreR

/** What screens may ask about ads and Pro; the app module provides it. */
interface Monetization {
    val isPro: StateFlow<Boolean>
    /** A rewarded ad is loaded and may be offered. Always false for Pro. */
    val rewardedReady: StateFlow<Boolean>
    /** The law where the user is requires a way to change the ad consent. */
    val adPrivacyOptions: StateFlow<Boolean>

    val energy: StateFlow<Energy>

    fun refreshEnergy()
    fun openEnergy()
    fun showRewarded(activity: Activity, onEarned: () -> Unit)
    suspend fun doubleXp(sessionId: String): XpBonus?
    suspend fun claimFreeze(): Int?
    fun openPaywall()
    fun openCustomerCenter()
    fun showAdPrivacyOptions(activity: Activity)
}

/** Null in previews and tests: screens then show no offers at all. */
val LocalMonetization = staticCompositionLocalOf<Monetization?> { null }

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** "Watch an ad to double this session's XP"; nothing when there is no ad to offer. */
@Composable
internal fun DoubleXpOffer(sessionId: String, xp: Int) {
    val money = LocalMonetization.current ?: return
    var bonus by rememberSaveable(sessionId) { mutableStateOf(0) }
    if (bonus > 0) {
        Text(stringResource(CoreR.string.reward_xp_added, bonus), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        return
    }
    var failed by rememberSaveable(sessionId) { mutableStateOf(false) }
    if (failed) {
        RewardFailed()
        return
    }
    val ready by money.rewardedReady.collectAsState()
    val activity = LocalContext.current.findActivity()
    val scope = rememberCoroutineScope()
    if (!ready || sessionId.isEmpty() || xp <= 0 || activity == null) return
    LexiconOutlinedButton(
        stringResource(CoreR.string.reward_double_xp),
        onClick = { money.showRewarded(activity) { scope.launch {
            bonus = money.doubleXp(sessionId)?.bonusXp ?: 0
            failed = bonus == 0
        } } },
        modifier = Modifier.fillMaxWidth(),
    )
}

/** Offers a streak freeze for watching an ad, while there is a streak to protect and room for another. */
@Composable
fun FreezeOffer(streak: Int, freezes: Int, modifier: Modifier = Modifier) {
    val money = LocalMonetization.current ?: return
    var added by rememberSaveable { mutableStateOf(false) }
    var failed by rememberSaveable { mutableStateOf(false) }
    val ready by money.rewardedReady.collectAsState()
    val activity = LocalContext.current.findActivity()
    val scope = rememberCoroutineScope()
    Column(modifier) {
        if (added) {
            Text(stringResource(CoreR.string.reward_freeze_added), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        } else if (failed) {
            RewardFailed()
        } else if (ready && streak > 0 && freezes < FREE_FREEZES && activity != null) {
            LexiconOutlinedButton(
                stringResource(CoreR.string.reward_freeze_offer),
                onClick = { money.showRewarded(activity) { scope.launch {
                    added = money.claimFreeze() != null
                    failed = !added
                } } },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun RewardFailed() {
    Text(stringResource(CoreR.string.reward_failed), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
}

private const val FREE_FREEZES = 2
