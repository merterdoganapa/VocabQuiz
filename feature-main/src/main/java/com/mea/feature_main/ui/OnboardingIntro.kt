package com.mea.feature_main.ui

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mea.core_ui.components.LexiconCard
import com.mea.core_ui.components.Mascot
import com.mea.core_ui.components.MascotMood
import com.mea.core_ui.components.TactileBox
import com.mea.core_ui.components.edge
import com.mea.core_ui.components.floatY
import com.mea.core_ui.components.staggeredEntrance
import com.mea.core_ui.theme.LexiconTheme
import com.mea.core_ui.theme.Spacing
import com.mea.core_ui.theme.WordFontFamily
import com.mea.core_data.R as CoreR

/** How many feature pages open the first run. */
internal const val INTRO_PAGES = 3

/** One feature page: a small live picture of the feature, a headline and one sentence. */
@Composable
internal fun IntroPage(page: Int) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        Box(Modifier.fillMaxWidth().height(320.dp), contentAlignment = Alignment.Center) {
            when (page) {
                0 -> CardsPicture()
                1 -> GamesPicture()
                else -> ProgressPicture()
            }
        }
        val (title, text) = when (page) {
            0 -> CoreR.string.intro_cards_title to CoreR.string.intro_cards_text
            1 -> CoreR.string.intro_games_title to CoreR.string.intro_games_text
            else -> CoreR.string.intro_progress_title to CoreR.string.intro_progress_text
        }
        Text(
            stringResource(title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.staggeredEntrance(2, "intro-title-$page"),
        )
        Text(
            stringResource(text),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = Spacing.sm).staggeredEntrance(3, "intro-text-$page"),
        )
    }
}

/** A word card on top of the deck, with the two answers under it. */
@Composable
private fun CardsPicture() {
    val lexicon = LexiconTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        Box(contentAlignment = Alignment.Center) {
            Box(Modifier.size(width = 190.dp, height = 210.dp).rotate(-8f).background(lexicon.accentMatch.copy(alpha = 0.35f), MaterialTheme.shapes.extraLarge))
            Box(Modifier.size(width = 190.dp, height = 210.dp).rotate(6f).background(lexicon.accentQuiz.copy(alpha = 0.35f), MaterialTheme.shapes.extraLarge))
            LexiconCard(Modifier.size(width = 200.dp, height = 220.dp).floatY(amplitude = 5f).staggeredEntrance(0, "intro-card")) {
                Column(Modifier.fillMaxWidth().padding(top = Spacing.xl), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("journey", style = MaterialTheme.typography.displaySmall.copy(fontFamily = WordFontFamily), color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(Spacing.xs))
                    Text("yolculuk", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xl)) {
            RoundIcon(Icons.Rounded.ThumbDown, lexicon.dangerContainer, lexicon.danger, 1)
            RoundIcon(Icons.Rounded.ThumbUp, lexicon.successContainer, lexicon.success, 2)
        }
    }
}

@Composable
private fun RoundIcon(icon: ImageVector, container: Color, tint: Color, index: Int) {
    Box(
        Modifier.staggeredEntrance(index + 1, "intro-thumb-$index").size(56.dp).background(container, CircleShape),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = tint, modifier = Modifier.size(28.dp)) }
}

/** The practice modes as a grid of their tiles. */
@Composable
private fun GamesPicture() {
    val lexicon = LexiconTheme.colors
    val tiles = listOf(
        Triple(Icons.Rounded.Quiz, lexicon.accentQuiz, CoreR.string.start_quiz),
        Triple(Icons.Rounded.SwapHoriz, lexicon.accentMatch, CoreR.string.match_title),
        Triple(Icons.Rounded.Speed, lexicon.accentSpeed, CoreR.string.speed_title),
        Triple(Icons.Rounded.SortByAlpha, lexicon.accentSpell, CoreR.string.spell_title),
    )
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm), horizontalAlignment = Alignment.CenterHorizontally) {
        tiles.chunked(2).forEachIndexed { row, pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                pair.forEachIndexed { column, (icon, color, label) ->
                    val index = row * 2 + column
                    TactileBox(
                        modifier = Modifier.size(140.dp).floatY(amplitude = 4f, phase = index * 0.25f).staggeredEntrance(index, "intro-tile-$index"),
                        shape = MaterialTheme.shapes.extraLarge,
                        container = color,
                        edgeColor = color.edge(0.35f),
                        borderColor = null,
                    ) {
                        Column(
                            Modifier.align(Alignment.Center).padding(Spacing.xs),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                        ) {
                            Icon(icon, null, tint = Color.White, modifier = Modifier.size(44.dp))
                            Text(stringResource(label), style = MaterialTheme.typography.titleSmall, color = Color.White, textAlign = TextAlign.Center, maxLines = 2)
                        }
                    }
                }
            }
        }
    }
}

/** The companion with the three things that grow: streak, points and badges. */
@Composable
private fun ProgressPicture() {
    val lexicon = LexiconTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        Mascot(MascotMood.Cheer, Modifier.staggeredEntrance(0, "intro-mascot"), size = 180.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.lg)) {
            RoundIcon(Icons.Rounded.LocalFireDepartment, lexicon.streakContainer, lexicon.streak, 1)
            RoundIcon(Icons.Rounded.Bolt, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, 2)
            RoundIcon(Icons.Rounded.WorkspacePremium, lexicon.successContainer, lexicon.success, 3)
            RoundIcon(Icons.Rounded.Refresh, lexicon.dangerContainer, lexicon.danger, 4)
        }
    }
}
