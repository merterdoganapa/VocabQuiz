package com.mea.core_ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val LightScheme = lightColorScheme(
    primary = Ink,
    onPrimary = Paper,
    primaryContainer = PaperVariant,
    onPrimaryContainer = Ink,
    secondary = Gold,
    onSecondary = Ink,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = Ink,
    tertiary = Sage,
    onTertiary = Color.White,
    tertiaryContainer = SageContainer,
    onTertiaryContainer = Ink,
    error = Coral,
    onError = Color.White,
    errorContainer = CoralContainer,
    onErrorContainer = Ink,
    background = Paper,
    onBackground = Ink,
    surface = PaperSurface,
    onSurface = Ink,
    surfaceVariant = PaperVariant,
    onSurfaceVariant = InkSoft,
    outline = PaperOutline,
    outlineVariant = PaperVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = PaperSurface,
    surfaceContainer = PaperSurface,
    surfaceContainerHigh = PaperVariant,
    surfaceContainerHighest = PaperVariant,
)

private val DarkScheme = darkColorScheme(
    primary = Gold,
    onPrimary = InkDeep,
    primaryContainer = InkContainer,
    onPrimaryContainer = Paper,
    secondary = Gold,
    onSecondary = InkDeep,
    secondaryContainer = Color(0xFF4A4126),
    onSecondaryContainer = Gold,
    tertiary = SageDark,
    onTertiary = InkDeep,
    tertiaryContainer = SageContainerDark,
    onTertiaryContainer = Paper,
    error = CoralDark,
    onError = InkDeep,
    errorContainer = CoralContainerDark,
    onErrorContainer = Paper,
    background = InkDeep,
    onBackground = Paper,
    surface = InkSurface,
    onSurface = Paper,
    surfaceVariant = InkContainer,
    onSurfaceVariant = Color(0xFFC9CCD6),
    outline = Color(0xFF4A5578),
    outlineVariant = InkContainer,
    surfaceContainerLowest = InkDeep,
    surfaceContainerLow = InkSurface,
    surfaceContainer = InkSurface,
    surfaceContainerHigh = InkContainer,
    surfaceContainerHighest = InkContainer,
)

@Composable
fun LexiconTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalLexiconColors provides if (darkTheme) DarkLexiconColors else LightLexiconColors,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = LexiconTypography,
            shapes = LexiconShapes,
            content = content,
        )
    }
}

/** Access to Lexicon-specific semantic colors: `LexiconTheme.colors.success`. */
object LexiconTheme {
    val colors: LexiconColors
        @Composable get() = LocalLexiconColors.current
}
