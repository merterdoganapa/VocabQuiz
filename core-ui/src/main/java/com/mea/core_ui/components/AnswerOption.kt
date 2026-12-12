package com.mea.core_ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.mea.core_ui.theme.LexiconTheme

enum class AnswerState { Idle, Selected, Correct, Wrong, Dimmed }

/** One selectable quiz answer: a lettered tactile row that shows the picked, correct and wrong states. */
@Composable
fun AnswerOption(
    text: String,
    state: AnswerState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    letter: String? = null,
) {
    val lexicon = LexiconTheme.colors
    val scheme = MaterialTheme.colorScheme
    val container by animateColorAsState(
        when (state) {
            AnswerState.Correct -> lexicon.successContainer
            AnswerState.Wrong -> lexicon.dangerContainer
            AnswerState.Selected -> scheme.primaryContainer.copy(alpha = 0.3f).compositeOver(scheme.surface)
            else -> scheme.surface
        },
        label = "answerContainer",
    )
    val line by animateColorAsState(
        when (state) {
            AnswerState.Correct -> lexicon.success
            AnswerState.Wrong -> lexicon.danger
            AnswerState.Selected -> scheme.primary
            else -> scheme.outlineVariant
        },
        label = "answerBorder",
    )
    val alpha = if (state == AnswerState.Dimmed) 0.5f else 1f
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(state) {
        if (state == AnswerState.Wrong) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    TactileBox(
        modifier = modifier.fillMaxWidth().popWhen(state == AnswerState.Selected).shakeWhen(state == AnswerState.Wrong).popWhen(state == AnswerState.Correct).sparkleWhen(state == AnswerState.Correct, lexicon.success),
        shape = MaterialTheme.shapes.medium,
        container = container,
        edgeColor = line,
        borderColor = line,
        borderWidth = 2.dp,
        onClick = onClick,
        enabled = enabled,
        role = Role.RadioButton,
    ) {
        Row(
            Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (letter != null) {
                // The letter badge fills with the state colour, so the choice reads at a glance.
                val filled = state == AnswerState.Selected || state == AnswerState.Correct || state == AnswerState.Wrong
                val badge by animateColorAsState(if (filled) line else Color.Transparent, label = "answerBadge")
                val badgeText by animateColorAsState(if (filled) scheme.surface else scheme.onSurfaceVariant.copy(alpha = alpha), label = "answerBadgeText")
                Box(
                    Modifier.size(28.dp).background(badge, MaterialTheme.shapes.extraSmall).border(1.dp, line, MaterialTheme.shapes.extraSmall),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(letter, style = MaterialTheme.typography.labelMedium, color = badgeText)
                }
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurface.copy(alpha = alpha),
                modifier = Modifier.weight(1f),
            )
            when (state) {
                AnswerState.Correct -> Icon(Icons.Rounded.Check, null, tint = lexicon.success, modifier = Modifier.size(22.dp).popOnChange(Unit))
                AnswerState.Wrong -> Icon(Icons.Rounded.Close, null, tint = lexicon.danger, modifier = Modifier.size(22.dp).popOnChange(Unit))
                else -> Unit
            }
        }
    }
}
