package com.mea.vocabquiz.monetization

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mea.core_data.energy.EnergyRules
import com.mea.core_ui.components.EnergyCells
import com.mea.core_ui.components.LexiconButton
import com.mea.core_ui.components.LexiconOutlinedButton
import com.mea.core_ui.components.Mascot
import com.mea.core_ui.components.MascotMood
import com.mea.core_ui.components.findActivity
import com.mea.core_ui.theme.Spacing
import kotlinx.coroutines.delay
import com.mea.core_data.R as CoreR

/** Energy at a glance with the ways to get more: wait, watch an ad, go Pro, or review for free. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnergySheet(money: AppMonetization, onReview: () -> Unit) {
    val open by money.energyOpen.collectAsState()
    if (!open) return
    val energy by money.energy.collectAsState()
    val adReady by money.rewardedReady.collectAsState()
    val activity = LocalContext.current.findActivity()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        activity?.let(money::prepareAds)
        while (true) {
            money.refreshEnergy()
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    val empty = !energy.canStartLesson
    val full = energy.unlimited || energy.count >= EnergyRules.CAPACITY

    ModalBottomSheet(
        onDismissRequest = money::closeEnergy,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = Spacing.lg).padding(bottom = Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Mascot(if (empty) MascotMood.Sleepy else if (full) MascotMood.Cheer else MascotMood.Happy, size = 110.dp)
            Text(
                stringResource(
                    when {
                        energy.unlimited -> CoreR.string.energy_unlimited
                        empty -> CoreR.string.energy_empty
                        full -> CoreR.string.energy_full
                        else -> CoreR.string.energy_title
                    },
                ),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            EnergyCells(energy, now, Modifier.padding(vertical = Spacing.xs))
            if (energy.nextAtMs > 0) {
                Text(
                    stringResource(CoreR.string.energy_next, countdown(energy.nextAtMs - now)),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (!energy.unlimited) {
                Text(
                    stringResource(CoreR.string.energy_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                if (!full) {
                    LexiconButton(
                        if (adReady) stringResource(CoreR.string.energy_watch_ad, EnergyRules.AD_REFILL)
                        else stringResource(CoreR.string.energy_ad_loading),
                        onClick = { activity?.let(money::watchAdForEnergy) },
                        enabled = adReady,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                LexiconOutlinedButton(
                    stringResource(CoreR.string.energy_go_pro),
                    onClick = { money.closeEnergy(); money.openPaywall() },
                    modifier = Modifier.fillMaxWidth(),
                )
                TextButton(onClick = { money.closeEnergy(); onReview() }) {
                    Text(stringResource(CoreR.string.energy_review))
                }
            }
        }
    }
}

/** 3:05:09 */
private fun countdown(ms: Long): String {
    val seconds = (ms / 1000).coerceAtLeast(0)
    return "%d:%02d:%02d".format(seconds / 3600, seconds % 3600 / 60, seconds % 60)
}
