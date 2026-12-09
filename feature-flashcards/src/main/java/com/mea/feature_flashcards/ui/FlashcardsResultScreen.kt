package com.mea.feature_flashcards.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.mea.core_data.R as CoreR
import com.mea.core_ui.components.LexiconButton
import com.mea.core_data.badges.BadgeCatalog
import com.mea.core_data.session.EarnedBadge
import com.mea.core_ui.components.LexiconCard
import com.mea.core_ui.components.NewBadgesCard
import com.mea.core_ui.components.LexiconChip
import com.mea.core_ui.components.ScoreRing
import com.mea.core_ui.components.SessionCelebrations
import com.mea.core_ui.components.SessionRewardsCard
import com.mea.core_ui.theme.LexiconTheme
import com.mea.core_ui.theme.Spacing
import com.mea.core_ui.theme.WordFontFamily

private const val EXCELLENT_THRESHOLD = 0.8f
private const val GOOD_THRESHOLD = 0.5f

@Composable
fun FlashcardsResultScreen(state: FlashcardsUiState, onDone: () -> Unit, modifier: Modifier = Modifier) {
    val total = state.responses.size
    val known = state.responses.count { it.answer == FlashcardAnswer.Know }
    val ratio = if (total > 0) known.toFloat() / total else 0f
    val headline = when {
        ratio >= EXCELLENT_THRESHOLD -> CoreR.string.motivation_excellent
        ratio >= GOOD_THRESHOLD -> CoreR.string.motivation_good
        else -> CoreR.string.motivation_keep_going
    }
    val lexicon = LexiconTheme.colors

    SessionCelebrations(state.session)
    Column(modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            item {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(Spacing.lg))
                    ScoreRing(ratio)
                    Spacer(Modifier.height(Spacing.md))
                    Text(
                        stringResource(headline),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        stringResource(CoreR.string.flashcards_score_text, known, total),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    if (state.session?.savedOffline == true) {
                        Text(
                            stringResource(CoreR.string.progress_saved_offline),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = Spacing.xs),
                        )
                    } else if (!state.progressSaved) {
                        Text(
                            stringResource(CoreR.string.progress_not_saved),
                            style = MaterialTheme.typography.bodyMedium,
                            color = lexicon.danger,
                            modifier = Modifier.padding(top = Spacing.xs),
                        )
                    }
                    Spacer(Modifier.height(Spacing.lg))
                }
            }
            state.session?.takeIf { !it.savedOffline }?.let { session ->
                item { SessionRewardsCard(session) }
                session.newBadges.takeIf { it.isNotEmpty() }?.let { badges -> item { NewBadgesSection(badges) } }
            }
            if (state.responses.isNotEmpty()) {
                item {
                    Text(
                        stringResource(CoreR.string.words_review),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                items(state.responses, key = { it.flashcard.id }) { response ->
                    LexiconCard(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    response.flashcard.word,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = WordFontFamily),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    response.flashcard.translations["tr"]?.firstOrNull()?.translation.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (response.answer == FlashcardAnswer.Know) {
                                LexiconChip(
                                    stringResource(CoreR.string.known),
                                    containerColor = lexicon.successContainer,
                                    contentColor = lexicon.success,
                                )
                            } else {
                                LexiconChip(
                                    stringResource(CoreR.string.need_practice),
                                    containerColor = lexicon.dangerContainer,
                                    contentColor = lexicon.danger,
                                )
                            }
                        }
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().padding(Spacing.md)) {
            LexiconButton(
                text = stringResource(CoreR.string.done),
                onClick = onDone,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** Names of newly earned badges this app knows, as a card; null when there is nothing to show. */
@Composable
private fun NewBadgesSection(newBadges: List<EarnedBadge>) {
    val defs = newBadges.mapNotNull { BadgeCatalog.find(it.id) }
    if (defs.isEmpty()) return
    val shown = defs.take(3).map { stringResource(it.nameRes) }
    val extra = defs.size - shown.size
    val detail = shown.joinToString(", ") + if (extra > 0) " " + stringResource(CoreR.string.new_badges_more, extra) else ""
    NewBadgesCard(
        title = if (defs.size == 1) stringResource(CoreR.string.new_badge_title) else stringResource(CoreR.string.new_badges_title, defs.size),
        detail = detail,
    )
}
