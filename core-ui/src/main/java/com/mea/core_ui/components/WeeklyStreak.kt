package com.mea.core_ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mea.core_ui.theme.LexiconTheme
import com.mea.core_ui.theme.Spacing

/**
 * Streak summary ([title] e.g. "5-day streak") with a Sun..Sat row. [activity] is the 7-item array the backend returns
 * (index 0 = Sunday); [dayLabels] must use the same order.
 */
@Composable
fun WeeklyStreak(
    title: String,
    activity: List<Boolean>,
    dayLabels: List<String>,
    modifier: Modifier = Modifier,
) {
    val lexicon = LexiconTheme.colors
    LexiconCard(modifier = modifier, containerColor = lexicon.streakContainer) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Icon(Icons.Rounded.LocalFireDepartment, null, tint = lexicon.streak, modifier = Modifier.size(32.dp))
            Text(title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
        }
        Row(
            Modifier.fillMaxWidth().padding(top = Spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            dayLabels.forEachIndexed { index, label ->
                DayDot(label = label, checked = activity.getOrElse(index) { false })
            }
        }
    }
}

@Composable
private fun DayDot(label: String, checked: Boolean) {
    val lexicon = LexiconTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            Modifier
                .size(34.dp)
                .then(
                    if (checked) Modifier.background(MaterialTheme.colorScheme.secondary, CircleShape)
                    else Modifier.border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape),
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.onSecondary, modifier = Modifier.size(18.dp))
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = if (checked) lexicon.streak else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
