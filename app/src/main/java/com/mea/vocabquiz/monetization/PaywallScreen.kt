package com.mea.vocabquiz.monetization

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mea.core_ui.components.LexiconButton
import com.mea.core_ui.components.LexiconOutlinedButton
import com.mea.core_ui.components.Mascot
import com.mea.core_ui.components.MascotMood
import com.mea.core_ui.components.findActivity
import com.mea.core_ui.theme.LexiconTheme
import com.mea.core_ui.theme.Spacing
import com.mea.core_data.R as CoreR

/** The Pro offer. Closing it is always one tap away, and prices come from Play. */
@Composable
fun PaywallScreen(money: AppMonetization) {
    val plans by money.billing.plans.collectAsState()
    val failed by money.billing.failed.collectAsState()
    val pro by money.isPro.collectAsState()
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val activity = LocalContext.current.findActivity()
    val uriHandler = LocalUriHandler.current
    val privacyUrl = stringResource(CoreR.string.privacy_policy_url)

    BackHandler(onBack = money::closePaywall)
    LaunchedEffect(pro) { if (pro) money.closePaywall() }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            TextButton(onClick = money::closePaywall, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(CoreR.string.pro_close))
            }
            Mascot(MascotMood.Cheer, size = 110.dp)
            Text(stringResource(CoreR.string.pro_title), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Text(stringResource(CoreR.string.pro_headline), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Column(Modifier.fillMaxWidth().padding(vertical = Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                listOf(CoreR.string.pro_benefit_energy, CoreR.string.pro_benefit_outfits, CoreR.string.pro_benefit_no_ads, CoreR.string.pro_benefit_academic, CoreR.string.pro_benefit_freezes).forEach {
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = LexiconTheme.colors.success)
                        Text(stringResource(it), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            val chosen = plans.firstOrNull { it.productId == selected } ?: plans.firstOrNull()
            if (chosen == null) {
                Text(
                    stringResource(CoreR.string.pro_unavailable),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            } else {
                plans.forEach { plan ->
                    val label = stringResource(
                        if (plan.productId == com.mea.vocabquiz.BuildConfig.PRO_YEARLY_ID) CoreR.string.pro_yearly else CoreR.string.pro_monthly,
                        plan.price,
                    )
                    if (plan == chosen) LexiconButton(label, onClick = {}, modifier = Modifier.fillMaxWidth())
                    else LexiconOutlinedButton(label, onClick = { selected = plan.productId }, modifier = Modifier.fillMaxWidth())
                }
                if (chosen.hasTrial) Text(stringResource(CoreR.string.pro_trial_note), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                LexiconButton(
                    stringResource(CoreR.string.pro_continue),
                    onClick = { activity?.let { money.billing.buy(it, chosen) } },
                    modifier = Modifier.fillMaxWidth().padding(top = Spacing.sm),
                )
                Text(
                    stringResource(CoreR.string.pro_cancel_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            if (failed) Text(stringResource(CoreR.string.pro_failed), color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
            TextButton(onClick = money.billing::restore) { Text(stringResource(CoreR.string.pro_restore)) }
            TextButton(onClick = { uriHandler.openUri(privacyUrl) }) { Text(stringResource(CoreR.string.pro_terms)) }
        }
    }
}
