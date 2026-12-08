package com.mea.core_ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mea.core_ui.theme.LexiconTheme

enum class AnswerState { Idle, Correct, Wrong, Dimmed }

/** One selectable quiz answer with built-in correct / wrong feedback. */
@Composable
fun AnswerOption(
    text: String,
    state: AnswerState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val lexicon = LexiconTheme.colors
    val scheme = MaterialTheme.colorScheme
    val container by animateColorAsState(
        when (state) {
            AnswerState.Correct -> lexicon.successContainer
            AnswerState.Wrong -> lexicon.dangerContainer
            else -> scheme.surface
        },
        label = "answerContainer",
    )
    val borderColor by animateColorAsState(
        when (state) {
            AnswerState.Correct -> lexicon.success
            AnswerState.Wrong -> lexicon.danger
            else -> scheme.outline
        },
        label = "answerBorder",
    )
    val alpha = if (state == AnswerState.Dimmed) 0.5f else 1f

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 60.dp),
        shape = MaterialTheme.shapes.medium,
        color = container,
        border = BorderStroke(if (state == AnswerState.Idle || state == AnswerState.Dimmed) 1.dp else 2.dp, borderColor),
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurface.copy(alpha = alpha),
                modifier = Modifier.weight(1f),
            )
            when (state) {
                AnswerState.Correct -> Icon(Icons.Rounded.Check, null, tint = lexicon.success, modifier = Modifier.size(22.dp))
                AnswerState.Wrong -> Icon(Icons.Rounded.Close, null, tint = lexicon.danger, modifier = Modifier.size(22.dp))
                else -> Unit
            }
        }
    }
}
