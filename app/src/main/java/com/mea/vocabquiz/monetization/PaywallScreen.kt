package com.mea.vocabquiz.monetization

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mea.core_data.avatar.Accessory
import com.mea.core_data.avatar.AccessorySlot
import com.mea.core_ui.components.LexiconButton
import com.mea.core_ui.components.Mascot
import com.mea.core_ui.components.MascotMood
import com.mea.core_ui.components.TactileBox
import com.mea.core_ui.theme.Spacing
import com.revenuecat.purchases.ui.revenuecatui.customercenter.CustomerCenter
import kotlinx.coroutines.launch
import com.mea.core_data.R as CoreR

/** What the mascot wears to show what Pro's wardrobe looks like. */
private val ShowOff = mapOf(
    AccessorySlot.Head to Accessory.DiamondCrown,
    AccessorySlot.Neck to Accessory.GoldChain,
    AccessorySlot.Back to Accessory.AngelWings,
)

private val HeroTop = Color(0xFF4F46E5)
private val HeroBottom = Color(0xFF2A2383)

/** The Pro offer. Plans and prices come from the store through RevenueCat. */
@Composable
fun PaywallScreen(money: AppMonetization) {
    val pro by money.isPro.collectAsState()
    BackHandler(onBack = money::closePaywall)
    LaunchedEffect(pro) { if (pro) money.closePaywall() }

    if (!money.purchases.prepareScreens()) {
        Unavailable(money::closePaywall)
        return
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var attempt by remember { mutableIntStateOf(0) }
    var plans by remember { mutableStateOf<List<ProPlan>?>(null) }
    var chosen by remember { mutableStateOf(PlanLength.Yearly) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(attempt) {
        plans = null
        plans = money.purchases.plans()
    }
    val plan = plans?.let { all -> all.firstOrNull { it.length == chosen } ?: all.firstOrNull() }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Spacing.md)) {
                Hero(money::closePaywall)
                Spacer(Modifier.height(Spacing.md))
                Benefit(Icons.Rounded.Bolt, CoreR.string.pro_offer_energy_title, stringResource(CoreR.string.pro_offer_energy_text))
                Benefit(Icons.Rounded.Block, CoreR.string.pro_offer_ads_title, stringResource(CoreR.string.pro_offer_ads_text))
                Benefit(
                    Icons.Rounded.Checkroom,
                    CoreR.string.pro_offer_outfits_title,
                    stringResource(CoreR.string.pro_offer_outfits_text, Accessory.entries.count { it.pro }),
                )
                Spacer(Modifier.height(Spacing.md))
                val list = plans
                when {
                    list == null -> Box(Modifier.fillMaxWidth().padding(Spacing.lg), Alignment.Center) { CircularProgressIndicator() }
                    list.isEmpty() -> Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(CoreR.string.pro_unavailable), textAlign = TextAlign.Center)
                        TextButton(onClick = { attempt++ }) { Text(stringResource(CoreR.string.pro_offer_retry)) }
                    }
                    else -> Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        list.forEach { PlanRow(it, it == plan) { chosen = it.length; message = null } }
                    }
                }
                Spacer(Modifier.height(Spacing.md))
            }

            Column(Modifier.padding(horizontal = Spacing.md), horizontalAlignment = Alignment.CenterHorizontally) {
                message?.let {
                    Text(
                        stringResource(it),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = Spacing.xs),
                    )
                }
                LexiconButton(
                    text = stringResource(if (plan?.trialDays != null) CoreR.string.pro_offer_start_trial else CoreR.string.pro_offer_continue),
                    onClick = {
                        val activity = context.activity() ?: return@LexiconButton
                        val picked = plan ?: return@LexiconButton
                        busy = true
                        message = null
                        scope.launch {
                            message = when (money.purchases.buy(activity, picked)) {
                                PurchaseOutcome.Pending -> CoreR.string.pro_offer_pending
                                PurchaseOutcome.Failed -> CoreR.string.pro_offer_failed
                                else -> null
                            }
                            busy = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = plan != null && !busy,
                    loading = busy,
                )
                Text(
                    stringResource(CoreR.string.pro_offer_renews),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = Spacing.xs),
                )
                val uriHandler = LocalUriHandler.current
                val privacy = stringResource(CoreR.string.privacy_policy_url)
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    TextButton(
                        enabled = !busy,
                        onClick = {
                            busy = true
                            message = null
                            scope.launch {
                                message = when (money.purchases.restore()) {
                                    PurchaseOutcome.Cancelled -> CoreR.string.pro_offer_nothing_to_restore
                                    PurchaseOutcome.Failed -> CoreR.string.pro_offer_failed
                                    else -> null
                                }
                                busy = false
                            }
                        },
                    ) { Text(stringResource(CoreR.string.pro_offer_restore), style = MaterialTheme.typography.labelMedium) }
                    TextButton(onClick = { uriHandler.openUri(privacy) }) {
                        Text(stringResource(CoreR.string.privacy_policy), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun Hero(onClose: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().padding(top = Spacing.xs)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(listOf(HeroTop, HeroBottom))),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(start = Spacing.md, end = Spacing.md, top = Spacing.xl, bottom = Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Mascot(MascotMood.Cheer, size = 132.dp, outfit = ShowOff)
            Text(
                stringResource(CoreR.string.pro_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
            )
            Text(
                stringResource(CoreR.string.pro_offer_headline),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
            )
        }
        IconButton(onClick = onClose, modifier = Modifier.align(Alignment.TopStart)) {
            Icon(Icons.Rounded.Close, stringResource(CoreR.string.pro_close), tint = Color.White)
        }
    }
}

@Composable
private fun Benefit(icon: ImageVector, @StringRes title: Int, text: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer),
            Alignment.Center,
        ) { Icon(icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer) }
        Column(Modifier.padding(start = Spacing.sm)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PlanRow(plan: ProPlan, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    TactileBox(
        modifier = Modifier.fillMaxWidth().semantics { this.selected = selected },
        shape = RoundedCornerShape(20.dp),
        container = if (selected) scheme.primaryContainer else scheme.surface,
        edgeColor = if (selected) scheme.primary else scheme.outlineVariant,
        borderWidth = if (selected) 2.dp else 1.dp,
        onClick = onClick,
        role = Role.RadioButton,
    ) {
        Row(Modifier.fillMaxWidth().padding(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(24.dp).clip(CircleShape).background(if (selected) scheme.primary else scheme.outlineVariant),
                Alignment.Center,
            ) { if (selected) Icon(Icons.Rounded.Check, null, tint = scheme.onPrimary, modifier = Modifier.size(16.dp)) }
            Column(Modifier.weight(1f).padding(horizontal = Spacing.sm)) {
                Text(stringResource(plan.length.label()), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                val note = plan.trialDays?.let { stringResource(CoreR.string.pro_plan_trial, it) }
                    ?: plan.perMonth?.let { stringResource(CoreR.string.pro_plan_per_month, it) }
                note?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant) }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(plan.price, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                plan.savedPercent?.let {
                    Text(
                        stringResource(CoreR.string.pro_plan_save, it),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onPrimary,
                        modifier = Modifier.clip(CircleShape).background(scheme.primary).padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

@StringRes
private fun PlanLength.label(): Int = when (this) {
    PlanLength.Yearly -> CoreR.string.pro_plan_yearly
    PlanLength.Monthly -> CoreR.string.pro_plan_monthly
    PlanLength.Weekly -> CoreR.string.pro_plan_weekly
}

private tailrec fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}

/** RevenueCat's screen for managing, cancelling and restoring a subscription. */
@Composable
fun CustomerCenterScreen(money: AppMonetization) {
    BackHandler(onBack = money::closeCustomerCenter)
    if (!money.purchases.prepareScreens()) {
        Unavailable(money::closeCustomerCenter)
        return
    }
    CustomerCenter(modifier = Modifier.fillMaxSize(), onDismiss = money::closeCustomerCenter)
}

/** For a build without a store key: says so instead of opening an empty screen. */
@Composable
private fun Unavailable(onClose: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.CenterVertically),
        ) {
            Mascot(MascotMood.Sleepy)
            Text(stringResource(CoreR.string.pro_unavailable), textAlign = TextAlign.Center)
            TextButton(onClick = onClose) { Text(stringResource(CoreR.string.pro_close)) }
        }
    }
}
