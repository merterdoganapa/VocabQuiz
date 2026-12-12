package com.mea.feature_quiz.ui

import com.mea.core_ui.components.confettiRain
import com.mea.core_ui.components.ResultMascot
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.mea.core_data.R as CoreR
import com.mea.core_data.session.SessionResult
import com.mea.core_ui.components.LexiconButton
import com.mea.core_ui.components.NewBadgesSection
import com.mea.core_ui.components.ScoreRing
import com.mea.core_ui.components.staggeredEntrance
import com.mea.core_ui.components.SessionCelebrations
import com.mea.core_ui.components.SessionRewardsCard
import com.mea.core_ui.theme.LexiconTheme
import com.mea.core_ui.theme.Spacing

/** Shared end-of-game page: score ring, one summary line, the save status, rewards and new badges. */
@Composable
internal fun GameResultScreen(
    title: String,
    summary: String,
    ratio: Float,
    session: SessionResult?,
    progressSaved: Boolean,
    onDone: () -> Unit,
) {
    SessionCelebrations(session)
    Column(Modifier.fillMaxSize().confettiRain(ratio >= 0.8f)) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Spacer(Modifier.height(Spacing.lg))
            ResultMascot(ratio)
            ScoreRing(ratio)
            Text(title, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center, modifier = Modifier.staggeredEntrance(3, "gr-title"))
            Text(summary, modifier = Modifier.staggeredEntrance(4, "gr-sum"), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            if (session?.savedOffline == true) {
                Text(stringResource(CoreR.string.progress_saved_offline), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            } else if (!progressSaved) {
                Text(stringResource(CoreR.string.progress_not_saved), style = MaterialTheme.typography.bodyMedium, color = LexiconTheme.colors.danger, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(Spacing.sm))
            session?.takeIf { !it.savedOffline }?.let {
                Box(Modifier.staggeredEntrance(6, "gr-rewards")) { SessionRewardsCard(it) }
                it.newBadges.takeIf { b -> b.isNotEmpty() }?.let { b -> Box(Modifier.staggeredEntrance(8, "gr-badges")) { NewBadgesSection(b) } }
            }
        }
        Box(Modifier.fillMaxWidth().padding(Spacing.md)) {
            LexiconButton(text = stringResource(CoreR.string.done), onClick = onDone, modifier = Modifier.fillMaxWidth())
        }
    }
}
