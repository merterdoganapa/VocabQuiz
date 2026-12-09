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
    success = Green,
    onSuccess = Color.White,
    successContainer = GreenContainer,
    danger = Red,
    onDanger = Color.White,
    dangerContainer = RedContainer,
    streak = Amber,
    streakContainer = AmberContainer,
    cardTints = CardTintsLight,
)

internal val DarkLexiconColors = LexiconColors(
    success = GreenDark,
    onSuccess = Night,
    successContainer = GreenContainerDark,
    danger = RedDark,
    onDanger = Night,
    dangerContainer = RedContainerDark,
    streak = AmberDark,
    streakContainer = AmberContainerDark,
    cardTints = CardTintsDark,
)

val LocalLexiconColors = staticCompositionLocalOf { LightLexiconColors }
