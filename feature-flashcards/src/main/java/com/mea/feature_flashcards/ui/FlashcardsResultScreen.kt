package com.mea.feature_flashcards.ui

import com.mea.core_data.data.model.learnerEntries
import com.mea.core_ui.components.confettiRain
import com.mea.core_ui.components.ResultMascot
import androidx.compose.foundation.lazy.itemsIndexed
import com.mea.core_ui.components.staggeredEntrance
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
import com.mea.core_ui.components.NewBadgesSection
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
    Column(modifier.fillMaxSize().confettiRain(ratio >= EXCELLENT_THRESHOLD)) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            item {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(Spacing.lg))
                    ResultMascot(ratio)
                    ScoreRing(ratio)
                    Spacer(Modifier.height(Spacing.md))
                    Text(
                        stringResource(headline),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.staggeredEntrance(3, "fr-title"),
                    )
                    Text(
                        modifier = Modifier.staggeredEntrance(4, "fr-sum"),
                        text = stringResource(CoreR.string.flashcards_score_text, known, total),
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
                item { Box(Modifier.staggeredEntrance(6, "fr-rewards")) { SessionRewardsCard(session) } }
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
                itemsIndexed(state.responses.sortedBy { it.answer == FlashcardAnswer.Know }, key = { _, r -> r.flashcard.id }) { n, response ->
                    LexiconCard(Modifier.fillMaxWidth().staggeredEntrance(n, "fr-w-${response.flashcard.id}")) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    response.flashcard.word,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = WordFontFamily),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    response.flashcard.translations.learnerEntries().firstOrNull()?.translation.orEmpty(),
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

