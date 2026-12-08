package com.mea.core_ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mea.core_ui.theme.LexiconTheme

/** Small pill, e.g. CEFR level ("A1") or part of speech ("noun"). */
@Composable
fun LexiconChip(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = contentColor,
        modifier = modifier
            .background(containerColor, MaterialTheme.shapes.small)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
fun LevelBadge(level: String, modifier: Modifier = Modifier) {
    if (level.isBlank()) return
    LexiconChip(
        text = level.uppercase(),
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    )
}

@Composable
fun PartOfSpeechChip(partOfSpeech: String, modifier: Modifier = Modifier) {
    if (partOfSpeech.isBlank()) return
    LexiconChip(text = partOfSpeech, modifier = modifier)
}

@Composable
fun SuccessChip(text: String, modifier: Modifier = Modifier) {
    LexiconChip(
        text = text,
        modifier = modifier,
        containerColor = LexiconTheme.colors.successContainer,
        contentColor = LexiconTheme.colors.success,
    )
}
