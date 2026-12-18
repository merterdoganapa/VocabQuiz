package com.mea.core_ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.mea.core_data.R as CoreR
import androidx.compose.ui.unit.dp
import com.mea.core_ui.theme.LexiconTheme

/** Small pill, e.g. CEFR level ("A1") or part of speech ("noun"). */
@Composable
fun LexiconChip(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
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
    // The word list writes these in several ways ("v", "verb", "adj"); show one readable name each.
    val labels = partOfSpeech.split(',', '/').map { it.trim() }.filter { it.isNotEmpty() }
        .map { raw -> partOfSpeechRes(raw)?.let { stringResource(it) } ?: raw }
    LexiconChip(text = labels.distinct().joinToString(", "), modifier = modifier)
}

private fun partOfSpeechRes(raw: String): Int? {
    val pos = raw.lowercase().removeSuffix(".")
    return when {
        // Before verb: "modal v" and "modal verb" are a kind of their own.
        pos.startsWith("modal") -> CoreR.string.pos_modal_verb
        pos.startsWith("infinitive") -> CoreR.string.pos_infinitive_marker
        pos == "n" || pos.startsWith("noun") -> CoreR.string.pos_noun
        // Before verb: "adverb" also ends with "verb".
        pos.startsWith("adv") -> CoreR.string.pos_adverb
        pos.startsWith("adj") -> CoreR.string.pos_adjective
        pos == "v" || pos.endsWith("verb") -> CoreR.string.pos_verb
        pos.startsWith("pron") -> CoreR.string.pos_pronoun
        pos.startsWith("prep") -> CoreR.string.pos_preposition
        pos.startsWith("conj") -> CoreR.string.pos_conjunction
        pos.startsWith("det") -> CoreR.string.pos_determiner
        pos.endsWith("article") -> CoreR.string.pos_article
        pos.startsWith("excl") || pos.startsWith("interj") -> CoreR.string.pos_exclamation
        pos.startsWith("num") -> CoreR.string.pos_number
        else -> null
    }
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
