package com.mea.core_ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Semantic colors that Material 3's ColorScheme does not model. */
@Immutable
data class LexiconColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val danger: Color,
    val onDanger: Color,
    val dangerContainer: Color,
    val streak: Color,
    val streakContainer: Color,
    val cardTints: List<Color>,
)

internal val LightLexiconColors = LexiconColors(
    success = Sage,
    onSuccess = Color.White,
    successContainer = SageContainer,
    danger = Coral,
    onDanger = Color.White,
    dangerContainer = CoralContainer,
    streak = GoldDeep,
    streakContainer = GoldContainer,
    cardTints = CardTintsLight,
)

internal val DarkLexiconColors = LexiconColors(
    success = SageDark,
    onSuccess = InkDeep,
    successContainer = SageContainerDark,
    danger = CoralDark,
    onDanger = InkDeep,
    dangerContainer = CoralContainerDark,
    streak = Gold,
    streakContainer = Color(0xFF4A4126),
    cardTints = CardTintsDark,
)

val LocalLexiconColors = staticCompositionLocalOf { LightLexiconColors }
