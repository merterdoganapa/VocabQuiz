package com.mea.core_ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mea.core_ui.theme.WordFontFamily

/** Compact dictionary-entry card for lists (recommended words, My Words). */
@Composable
fun WordEntryCard(
    word: String,
    translation: String,
    partOfSpeech: String,
    level: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    onClick: (() -> Unit)? = null,
) {
    LexiconCard(modifier = modifier, containerColor = containerColor, onClick = onClick) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PartOfSpeechChip(partOfSpeech)
            LevelBadge(level)
        }
        Spacer(Modifier.height(10.dp))
        Text(word, style = MaterialTheme.typography.headlineMedium.copy(fontFamily = WordFontFamily), color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(2.dp))
        Text(translation, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
