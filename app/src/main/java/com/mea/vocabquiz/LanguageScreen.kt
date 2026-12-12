package com.mea.vocabquiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mea.core_network.AppLanguage
import com.mea.core_ui.components.LexiconButton
import com.mea.core_ui.components.LexiconOutlinedButton
import com.mea.core_ui.components.Mascot
import com.mea.core_ui.components.MascotMood
import com.mea.core_ui.theme.Spacing
import com.mea.core_data.R as CoreR

/** First launch: which language to read meanings in. The device's language is already selected. */
@Composable
fun LanguageScreen(current: String, onContinue: (String) -> Unit) {
    var selected by rememberSaveable { mutableStateOf(current) }
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(Spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.CenterVertically),
    ) {
        Mascot(MascotMood.Happy, size = 128.dp)
        Text(
            stringResource(CoreR.string.language_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(CoreR.string.language_hint),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.padding(top = Spacing.xs))
        AppLanguage.supported.forEach { (code, name) ->
            if (code == selected) {
                LexiconButton(name, onClick = {}, modifier = Modifier.fillMaxWidth())
            } else {
                LexiconOutlinedButton(name, onClick = { selected = code }, modifier = Modifier.fillMaxWidth())
            }
        }
        Spacer(Modifier.padding(top = Spacing.md))
        LexiconButton(stringResource(CoreR.string.onboarding_next), onClick = { onContinue(selected) }, modifier = Modifier.fillMaxWidth())
    }
}
