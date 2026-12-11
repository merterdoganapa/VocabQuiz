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
    val navy: Color,
    /** One identity colour per activity so the home screen reads at a glance. */
    val accentLearn: Color,
    val accentQuiz: Color,
    val accentMatch: Color,
    val accentReview: Color,
    val accentSpeed: Color,
    val accentSpell: Color,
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
    navy = Graphite,
    accentLearn = Color(0xFF4F46E5),
    accentQuiz = Color(0xFFE0457B),
    accentMatch = Color(0xFF0E9F8E),
    accentReview = Color(0xFFEA7A12),
    accentSpeed = Color(0xFF0284C7),
    accentSpell = Color(0xFF9333EA),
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
    navy = Color(0xFF283056),
    accentLearn = Color(0xFF6C63F0),
    accentQuiz = Color(0xFFD2406F),
    accentMatch = Color(0xFF14B8A6),
    accentReview = Color(0xFFE08A2E),
    accentSpeed = Color(0xFF0EA5E9),
    accentSpell = Color(0xFFA855F7),
    cardTints = CardTintsDark,
)

val LocalLexiconColors = staticCompositionLocalOf { LightLexiconColors }
