package com.mea.feature_flashcards.ui

import com.mea.core_data.data.model.learnerLanguage
import com.mea.core_data.data.model.learnerEntries
import com.mea.core_ui.components.MascotSessionMoment
import com.mea.core_ui.components.MascotGuide
import com.mea.core_ui.components.pressScale
import com.mea.core_ui.components.floatY
import com.mea.core_ui.components.staggeredEntrance
import com.mea.core_ui.components.ambientBackground
import androidx.compose.foundation.border
import com.mea.core_ui.components.LexiconLoading
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cached
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mea.core_data.R as CoreR
import com.mea.core_data.data.model.primaryTranslation
import com.mea.core_ui.components.ConfirmDialog
import com.mea.core_ui.components.LevelBadge
import com.mea.core_ui.components.LexiconProgressBar
import com.mea.core_ui.components.MessageState
import com.mea.core_ui.components.PartOfSpeechChip
import com.mea.core_ui.components.tactile
import com.mea.core_ui.components.TactileIconButton
import com.mea.core_ui.components.SuccessChip
import com.mea.core_ui.components.SwipeCardStack
import com.mea.core_ui.components.rememberSpeaker
import com.mea.core_ui.components.SwipeDirection
import com.mea.core_ui.components.rememberSwipeCardState
import com.mea.core_ui.theme.LexiconTheme
import com.mea.core_ui.theme.Spacing
import com.mea.core_ui.theme.WordFontFamily
import com.mea.feature_flashcards.domain.model.Flashcard
import kotlinx.coroutines.launch
import java.util.Locale

const val FLASHCARDS_ROUTE = "flashcards?$REVIEW_ARG=false&$HARD_ARG=false"
const val REVIEW_ROUTE = "flashcards?$REVIEW_ARG=true&$HARD_ARG=false"
const val HARD_ROUTE = "flashcards?$REVIEW_ARG=false&$HARD_ARG=true"

fun NavGraphBuilder.flashcardsScreen(onExit: () -> Unit) {
    composable(
        route = "flashcards?$REVIEW_ARG={$REVIEW_ARG}&$HARD_ARG={$HARD_ARG}",
        arguments = listOf(
            navArgument(REVIEW_ARG) { type = NavType.BoolType; defaultValue = false },
            navArgument(HARD_ARG) { type = NavType.BoolType; defaultValue = false },
        ),
    ) { FlashcardsRoute(onExit = onExit) }
}

@Composable
fun FlashcardsRoute(onExit: () -> Unit, viewModel: FlashcardsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    FlashcardsScreen(
        state = state,
        onAnswer = viewModel::answer,
        onFlip = viewModel::flip,
        onRetry = viewModel::load,
        onExit = onExit,
    )
    MascotGuide("cards", CoreR.string.guide_cards_title, CoreR.string.guide_cards_text, ready = state.current != null && !state.isFinished)
    if (state.isFinished) {
        val total = state.responses.size
        MascotSessionMoment(
            ratio = if (total > 0) state.responses.count { it.answer == FlashcardAnswer.Know }.toFloat() / total else 0f,
            savedOffline = state.session?.savedOffline == true,
            progressSaved = state.progressSaved,
            xpGained = state.session?.xpGained ?: 0,
        )
    }
}

@Composable
fun FlashcardsScreen(
    state: FlashcardsUiState,
    onAnswer: (FlashcardAnswer) -> Unit,
    onFlip: () -> Unit,
    onRetry: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize().ambientBackground().systemBarsPadding()) {
        when {
            state.isFinished -> FlashcardsResultScreen(state, onDone = onExit)

            state.isLoading || state.isSubmitting -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LexiconLoading(color = MaterialTheme.colorScheme.secondary, mascot = true)
            }

            state.hasError -> MessageState(
                message = stringResource(CoreR.string.error_generic),
                actionText = stringResource(CoreR.string.retry),
                onAction = onRetry,
            )

            state.isEmpty -> MessageState(
                message = stringResource(if (state.isReview) CoreR.string.no_review_available else CoreR.string.no_flashcards_available),
                actionText = stringResource(CoreR.string.back),
                onAction = onExit,
            )

            else -> CardsContent(state, onAnswer, onFlip, onExit)
        }
    }
}

@Composable
private fun CardsContent(
    state: FlashcardsUiState,
    onAnswer: (FlashcardAnswer) -> Unit,
    onFlip: () -> Unit,
    onExit: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val swipeState = rememberSwipeCardState()
    val speaker = rememberSpeaker()
    var confirmExit by remember { mutableStateOf(false) }
    BackHandler { confirmExit = true }

    if (confirmExit) {
        ConfirmDialog(
            title = stringResource(CoreR.string.warning),
            message = stringResource(CoreR.string.exit_confirmation),
            confirmText = stringResource(CoreR.string.leave),
            dismissText = stringResource(CoreR.string.keep_going),
            onConfirm = onExit,
            onDismiss = { confirmExit = false },
        )
    }

    val total = state.cards.size
    val onSwiped: (SwipeDirection) -> Unit = {
        onAnswer(if (it == SwipeDirection.Right) FlashcardAnswer.Know else FlashcardAnswer.DontKnow)
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(horizontal = Spacing.md), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { confirmExit = true }) {
                Icon(Icons.Rounded.Close, stringResource(CoreR.string.exit_session), modifier = Modifier.size(28.dp))
            }
            LexiconProgressBar(
                progress = state.currentIndex.toFloat() / total,
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.primary,
                height = 16.dp,
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = Spacing.md).padding(top = Spacing.xs),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                "${state.currentIndex + 1} / $total ${stringResource(CoreR.string.words)}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                stringResource(if (state.isReview) CoreR.string.review else CoreR.string.flash_session),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        SwipeCardStack(
            items = state.cards,
            currentIndex = state.currentIndex,
            state = swipeState,
            onSwiped = onSwiped,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = Spacing.md, vertical = Spacing.md)
                .staggeredEntrance(1, "fc-deck"),
        ) { card, index, dragRatio ->
            FlashcardFace(
                card = card,
                tint = LexiconTheme.colors.cardTints[index % LexiconTheme.colors.cardTints.size],
                isFlipped = index == state.currentIndex && state.isFlipped,
                dragRatio = dragRatio,
                onClick = onFlip,
            )
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnswerButton(
                icon = Icons.Rounded.ThumbDown,
                label = stringResource(CoreR.string.i_dont_know),
                container = LexiconTheme.colors.dangerContainer,
                content = LexiconTheme.colors.danger,
                onClick = { scope.launch { swipeState.swipe(SwipeDirection.Left) } },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                SmallRoundButton(Icons.Rounded.Cached, stringResource(CoreR.string.flip_card), onClick = onFlip)
                SmallRoundButton(Icons.Rounded.VolumeUp, stringResource(CoreR.string.speak_word)) {
                    val card = state.current ?: return@SmallRoundButton
                    if (state.isFlipped) speaker.speak(card.meaning(), Locale(card.translations.learnerLanguage()))
                    else speaker.speak(card.word, Locale.ENGLISH)
                }
            }
            AnswerButton(
                icon = Icons.Rounded.ThumbUp,
                label = stringResource(CoreR.string.i_know),
                container = LexiconTheme.colors.successContainer,
                content = LexiconTheme.colors.success,
                onClick = { scope.launch { swipeState.swipe(SwipeDirection.Right) } },
            )
        }
    }
}

private fun Flashcard.meaning(): String = translations.learnerEntries().firstOrNull()?.translation.orEmpty()

@Composable
private fun AnswerButton(
    icon: ImageVector,
    label: String,
    container: Color,
    content: Color,
    onClick: () -> Unit,
) {
    // The label is part of the tap target, not just the circle.
    val press = remember { MutableInteractionSource() }
    Column(
        // Padding sits inside the clip so the rounded corners do not cut the wider label.
        modifier = Modifier
            .staggeredEntrance(4, "fc-$label")
            .pressScale(press)
            .clip(MaterialTheme.shapes.medium)
            .clickable(interactionSource = press, indication = null, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier.size(width = 64.dp, height = 68.dp).tactile(CircleShape, container, androidx.compose.ui.graphics.lerp(container, content, 0.35f), borderColor = null),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = content, modifier = Modifier.size(28.dp))
        }
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SmallRoundButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    TactileIconButton(icon, description, onClick, size = 48.dp)
}

/** One card: front shows the English word, back the Turkish meaning. Flips around the Y axis. */
@Composable
private fun FlashcardFace(
    card: Flashcard,
    tint: Color,
    isFlipped: Boolean,
    dragRatio: Float,
    onClick: () -> Unit,
) {
    val rotation by animateFloatAsState(if (isFlipped) 180f else 0f, tween(520, easing = androidx.compose.animation.core.FastOutSlowInEasing), label = "flip")
    val showBack = rotation > 90f
    val lexicon = LexiconTheme.colors
    // Hint colour grows as the card is dragged toward either side.
    val hintColor = if (dragRatio >= 0f) lexicon.success else lexicon.danger
    val hintAlpha = (kotlin.math.abs(dragRatio) * 2f).coerceIn(0f, 0.9f)

    val line = if (hintAlpha > 0f) hintColor.copy(alpha = hintAlpha) else MaterialTheme.colorScheme.outlineVariant
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
                // The card shrinks a little mid-flip, like lifting off the table.
                val squash = 1f - 0.11f * kotlin.math.sin(Math.toRadians(rotation.toDouble())).toFloat()
                scaleX = squash; scaleY = squash
            }
            .tactile(MaterialTheme.shapes.extraLarge, tint.compositeOver(MaterialTheme.colorScheme.surface), line, borderColor = line, borderWidth = 2.dp)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
    ) {
        // Counter-rotate the back so its text is not mirrored.
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { rotationY = if (showBack) 180f else 0f }
                .padding(Spacing.lg),
        ) {
            if (showBack) CardBack(card) else CardFront(card)
        }
        // A stamp fades in while dragging: green on the right ("I know"), red on the left.
        if (hintAlpha > 0.05f) {
            val know = dragRatio >= 0f
            Text(
                stringResource(if (know) CoreR.string.i_know else CoreR.string.i_dont_know).uppercase(),
                style = MaterialTheme.typography.titleLarge,
                color = hintColor,
                modifier = Modifier
                    .align(if (know) Alignment.TopStart else Alignment.TopEnd)
                    .padding(Spacing.lg)
                    .graphicsLayer {
                        rotationZ = if (know) -12f else 12f
                        alpha = hintAlpha
                        scaleX = 1.6f - 0.65f * hintAlpha
                        scaleY = scaleX
                    }
                    .border(3.dp, hintColor, MaterialTheme.shapes.small)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun CardFront(card: Flashcard) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            PartOfSpeechChip(card.partOfSpeech)
            LevelBadge(card.level)
        }
        Column(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                card.word,
                modifier = Modifier.floatY(amplitude = 4f, periodMs = 3200),
                style = MaterialTheme.typography.displayMedium.copy(fontFamily = WordFontFamily),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            val example = card.translations.learnerEntries().firstNotNullOfOrNull { it.examples.firstOrNull() }
            if (example != null) {
                Spacer(Modifier.height(Spacing.md))
                Text(
                    example.sentence,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Text(
            stringResource(CoreR.string.tap_to_flip),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.alpha(0.8f),
        )
    }
}

@Composable
private fun CardBack(card: Flashcard) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        SuccessChip(stringResource(CoreR.string.flash_turkish_meaning))
        Column(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                card.meaning().ifEmpty { "—" },
                style = MaterialTheme.typography.displaySmall.copy(fontFamily = WordFontFamily),
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
            val example = card.translations.learnerEntries().firstNotNullOfOrNull { it.examples.firstOrNull() }
            if (example != null) {
                Spacer(Modifier.height(Spacing.md))
                Text(
                    example.translation,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Text(
            stringResource(CoreR.string.tap_to_flip),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.alpha(0.8f),
        )
    }
}
