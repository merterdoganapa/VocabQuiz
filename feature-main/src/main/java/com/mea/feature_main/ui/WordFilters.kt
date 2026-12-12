package com.mea.feature_main.ui

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mea.core_data.R as CoreR
import com.mea.core_data.settings.FLASHCARD_CATEGORIES
import com.mea.core_data.settings.FLASHCARD_LEVELS
import com.mea.core_data.settings.FLASHCARD_TOPICS
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.mea.core_ui.components.LocalMonetization
import com.mea.core_ui.components.TactileChip
import com.mea.core_ui.theme.Spacing

// Pickers for which new words "Learn today" offers; they live in Settings, not on the home screen.

/** Limits the "Learn today" words to one CEFR level (or all). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LevelFilter(selected: String?, onChange: (String?) -> Unit) {
    Column {
        Text(
            stringResource(CoreR.string.level_filter_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            Modifier.padding(top = Spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            TactileChip(stringResource(CoreR.string.level_all), selected == null, { onChange(null) })
            FLASHCARD_LEVELS.forEach { level ->
                TactileChip(level, selected == level, { onChange(level) })
            }
        }
    }
}

/** Limits the "Learn today" words to one word type (noun, verb, ...). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CategoryFilter(selected: String?, onChange: (String?) -> Unit) {
    Column {
        Text(
            stringResource(CoreR.string.category_filter_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            Modifier.padding(top = Spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            TactileChip(stringResource(CoreR.string.level_all), selected == null, { onChange(null) })
            FLASHCARD_CATEGORIES.forEach { category ->
                TactileChip(stringResource(categoryLabel(category)), selected == category, { onChange(category) })
            }
        }
    }
}

private const val PRO_TOPIC = "academic"

/** Limits the "Learn today" words to a theme (food, travel, work, ...). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TopicFilter(selected: String?, onChange: (String?) -> Unit) {
    Column {
        Text(
            stringResource(CoreR.string.topic_filter_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            Modifier.padding(top = Spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            TactileChip(stringResource(CoreR.string.level_all), selected == null, { onChange(null) })
            // The academic list comes with Pro; without it the chip leads to the offer.
            LocalMonetization.current?.let { money ->
                val pro by money.isPro.collectAsState()
                val name = stringResource(CoreR.string.topic_academic)
                TactileChip(if (pro) name else "$name 🔒", pro && selected == PRO_TOPIC, { if (pro) onChange(PRO_TOPIC) else money.openPaywall() })
            }
            FLASHCARD_TOPICS.forEach { topic ->
                TactileChip(stringResource(topicLabel(topic)), selected == topic, { onChange(topic) })
            }
        }
    }
}

internal fun topicLabel(topic: String): Int = when (topic) {
    PRO_TOPIC -> CoreR.string.topic_academic
    "food" -> CoreR.string.topic_food
    "travel" -> CoreR.string.topic_travel
    "home" -> CoreR.string.topic_home
    "family" -> CoreR.string.topic_family
    "work" -> CoreR.string.topic_work
    "health" -> CoreR.string.topic_health
    "school" -> CoreR.string.topic_school
    "nature" -> CoreR.string.topic_nature
    "shopping" -> CoreR.string.topic_shopping
    "tech" -> CoreR.string.topic_tech
    "sports" -> CoreR.string.topic_sports
    else -> CoreR.string.topic_feelings
}

internal fun categoryLabel(category: String): Int = when (category) {
    "noun" -> CoreR.string.category_noun
    "verb" -> CoreR.string.category_verb
    "adjective" -> CoreR.string.category_adjective
    else -> CoreR.string.category_adverb
}

