package com.mea.core_ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val LightScheme = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    primaryContainer = IndigoContainer,
    onPrimaryContainer = IndigoOnContainer,
    // One accent: the secondary role reuses it so progress, dots and spinners all match.
    secondary = Indigo,
    onSecondary = Color.White,
    secondaryContainer = IndigoContainer,
    onSecondaryContainer = IndigoOnContainer,
    tertiary = Green,
    onTertiary = Color.White,
    tertiaryContainer = GreenContainer,
    onTertiaryContainer = Graphite,
    error = Red,
    onError = Color.White,
    errorContainer = RedContainer,
    onErrorContainer = Graphite,
    background = Mist,
    onBackground = Graphite,
    surface = White,
    onSurface = Graphite,
    surfaceVariant = MistVariant,
    onSurfaceVariant = GraphiteSoft,
    outline = MistOutline,
    outlineVariant = MistOutlineSoft,
    inverseSurface = Graphite,
    inverseOnSurface = Snow,
    inversePrimary = IndigoDark,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = White,
    surfaceContainer = White,
    surfaceContainerHigh = MistVariant,
    surfaceContainerHighest = MistVariant,
)

private val DarkScheme = darkColorScheme(
    primary = IndigoDark,
    onPrimary = Color(0xFF0B0D2E),
    primaryContainer = IndigoContainerDark,
    onPrimaryContainer = IndigoOnContainerDark,
    secondary = IndigoDark,
    onSecondary = Color(0xFF0B0D2E),
    secondaryContainer = IndigoContainerDark,
    onSecondaryContainer = IndigoOnContainerDark,
    tertiary = GreenDark,
    onTertiary = Night,
    tertiaryContainer = GreenContainerDark,
    onTertiaryContainer = Snow,
    error = RedDark,
    onError = Night,
    errorContainer = RedContainerDark,
    onErrorContainer = Snow,
    background = Night,
    onBackground = Snow,
    surface = NightSurface,
    onSurface = Snow,
    surfaceVariant = NightVariant,
    onSurfaceVariant = SnowSoft,
    outline = NightOutline,
    outlineVariant = NightOutlineSoft,
    inverseSurface = Color(0xFF262B36),
    inverseOnSurface = Snow,
    inversePrimary = Indigo,
    surfaceContainerLowest = Night,
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightVariant,
    surfaceContainerHighest = NightVariant,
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
