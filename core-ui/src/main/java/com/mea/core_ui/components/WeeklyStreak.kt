package com.mea.core_ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.mea.core_ui.theme.LexiconTheme
import com.mea.core_ui.theme.Spacing

/**
 * Streak summary ([title] e.g. "5-day streak", with [subtitle] and a [status] pill) and a Sun..Sat row. [activity] is the
 * 7-item array the backend returns (index 0 = Sunday); [dayLabels] uses the same order. [todayIndex] marks today; if
 * it is not done yet it shows a dashed star as the day still to earn.
 */
@Composable
fun WeeklyStreak(
    title: String,
    activity: List<Boolean>,
    dayLabels: List<String>,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    status: String? = null,
    todayIndex: Int? = null,
) {
    val lexicon = LexiconTheme.colors
    LexiconCard(modifier = modifier, contentPadding = 20.dp) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Box(
                Modifier.size(44.dp).background(lexicon.streakContainer, MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.LocalFireDepartment, null, tint = lexicon.streak, modifier = Modifier.size(28.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (status != null) {
                LexiconChip(status, containerColor = lexicon.streakContainer, contentColor = lexicon.streak)
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(top = Spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            dayLabels.forEachIndexed { index, label ->
                val done = activity.getOrElse(index) { false }
                DayDot(label = label, checked = done, pending = index == todayIndex && !done, today = index == todayIndex)
            }
        }
    }
}

@Composable
private fun DayDot(label: String, checked: Boolean, pending: Boolean, today: Boolean) {
    val lexicon = LexiconTheme.colors
    val scheme = MaterialTheme.colorScheme
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        when {
            checked -> TactileBox(
                Modifier.size(38.dp),
                shape = CircleShape,
                container = scheme.primary,
                edgeColor = scheme.primary.edge(),
                borderColor = null,
                edge = 2.dp,
            ) {
                Icon(Icons.Rounded.Check, null, tint = scheme.onPrimary, modifier = Modifier.align(Alignment.Center).size(20.dp))
            }
            pending -> Box(
                Modifier
                    .size(36.dp)
                    .background(scheme.primaryContainer.copy(alpha = 0.4f), CircleShape)
                    .drawBehind {
                        drawCircle(
                            scheme.primary,
                            style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Star, null, tint = scheme.primary, modifier = Modifier.size(16.dp))
            }
            else -> Box(
                Modifier
                    .size(36.dp)
                    .background(scheme.surfaceContainerLow, CircleShape)
                    .border(2.dp, scheme.outlineVariant, CircleShape),
            )
        }
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = when {
                checked && today -> lexicon.streak
                checked -> lexicon.streak
                pending -> scheme.primary
                else -> scheme.onSurfaceVariant
            },
        )
    }
}
