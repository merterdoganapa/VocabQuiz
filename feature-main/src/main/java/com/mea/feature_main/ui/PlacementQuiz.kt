package com.mea.feature_main.ui

import com.mea.feature_main.R
import androidx.compose.ui.res.stringArrayResource
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mea.core_ui.components.AnswerOption
import com.mea.core_ui.components.AnswerState
import com.mea.core_ui.components.LexiconCard
import com.mea.core_ui.components.LexiconProgressBar
import com.mea.core_ui.components.Mascot
import com.mea.core_ui.components.MascotMood
import com.mea.core_ui.components.ambientBackground
import com.mea.core_ui.theme.Spacing
import com.mea.core_ui.theme.WordFontFamily
import kotlinx.coroutines.delay
import com.mea.core_data.R as CoreR

/**
 * The placement check, one word at a time. Right and wrong are not shown: this measures, it does not teach.
 * [onResult] gets the level to start at.
 */
@Composable
internal fun PlacementQuiz(onResult: (String) -> Unit, onClose: () -> Unit) {
    var answers by rememberSaveable { mutableStateOf(emptyList<Boolean>()) }
    // The choice just tapped, shown selected for a beat before the next word.
    var picked by remember(answers.size) { mutableStateOf<Int?>(null) }
    BackHandler(onBack = onClose)

    LaunchedEffect(picked) {
        val choice = picked ?: return@LaunchedEffect
        delay(260)
        val next = answers + (choice == PLACEMENT_QUESTIONS[answers.size].correct)
        if (placementFinished(next)) onResult(placementLevel(next)) else answers = next
    }

    Column(
        Modifier.fillMaxSize().ambientBackground().statusBarsPadding().navigationBarsPadding().padding(Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, stringResource(CoreR.string.cancel)) }
            LexiconProgressBar((answers.size + 1f) / PLACEMENT_QUESTIONS.size, Modifier.weight(1f), color = MaterialTheme.colorScheme.primary, height = 14.dp)
        }
        AnimatedContent(
            targetState = answers.size.coerceAtMost(PLACEMENT_QUESTIONS.lastIndex),
            modifier = Modifier.weight(1f),
            transitionSpec = {
                (slideInHorizontally(tween(300)) { it / 3 } + fadeIn(tween(300)))
                    .togetherWith(slideOutHorizontally(tween(200)) { -it / 3 } + fadeOut(tween(160)))
            },
            label = "placement",
        ) { index ->
            val question = PLACEMENT_QUESTIONS[index]
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Mascot(MascotMood.Happy, size = 96.dp)
                }
                LexiconCard(Modifier.fillMaxWidth(), contentPadding = Spacing.lg) {
                    Text(
                        question.word,
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = WordFontFamily),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        stringResource(CoreR.string.placement_prompt),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                stringArrayResource(R.array.placement_options)[index].split("|").forEachIndexed { i, option ->
                    AnswerOption(
                        text = option,
                        letter = ('A' + i).toString(),
                        state = if (picked == i && index == answers.size) AnswerState.Selected else AnswerState.Idle,
                        enabled = picked == null && index == answers.size,
                        onClick = { picked = i },
                    )
                }
                TextButton(
                    onClick = { if (picked == null) picked = -1 },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) { Text(stringResource(CoreR.string.placement_dont_know)) }
            }
        }
    }
}
