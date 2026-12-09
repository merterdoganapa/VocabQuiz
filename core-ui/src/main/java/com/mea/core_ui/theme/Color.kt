package com.mea.core_ui.theme

import androidx.compose.ui.graphics.Color

// Clean palette: cool neutrals with a single indigo accent. Semantic colors (success, danger, streak) are kept apart.

// Light neutrals
internal val Mist = Color(0xFFF5F6F9)
internal val White = Color(0xFFFFFFFF)
internal val MistVariant = Color(0xFFEDEFF4)
internal val MistOutline = Color(0xFFD9DDE5)
internal val MistOutlineSoft = Color(0xFFE6E9EF)
internal val Graphite = Color(0xFF111827)
internal val GraphiteSoft = Color(0xFF596273)

// Dark neutrals
internal val Night = Color(0xFF0E1015)
internal val NightSurface = Color(0xFF161920)
internal val NightVariant = Color(0xFF1F232C)
internal val NightOutline = Color(0xFF303644)
internal val NightOutlineSoft = Color(0xFF252A35)
internal val Snow = Color(0xFFF3F4F7)
internal val SnowSoft = Color(0xFFA1A9B8)

// Accent
internal val Indigo = Color(0xFF4F46E5)
internal val IndigoContainer = Color(0xFFE9E8FD)
internal val IndigoOnContainer = Color(0xFF2B2780)
internal val IndigoDark = Color(0xFF8C94FF)
internal val IndigoContainerDark = Color(0xFF2A2D5E)
internal val IndigoOnContainerDark = Color(0xFFE2E4FF)

// Semantic
internal val Green = Color(0xFF15A34A)
internal val GreenContainer = Color(0xFFDDF6E6)
internal val GreenDark = Color(0xFF4ADE80)
internal val GreenContainerDark = Color(0xFF12301F)

internal val Red = Color(0xFFE5484D)
internal val RedContainer = Color(0xFFFDE5E6)
internal val RedDark = Color(0xFFFF868B)
internal val RedContainerDark = Color(0xFF3A1719)

internal val Amber = Color(0xFFD97706)
internal val AmberContainer = Color(0xFFFEF1D6)
internal val AmberDark = Color(0xFFFBBF24)
internal val AmberContainerDark = Color(0xFF362B10)

/** Very soft tints that vary flashcard backgrounds without competing with the accent. */
internal val CardTintsLight = listOf(
    Color(0xFFF0EFFE),
    Color(0xFFE9F6EF),
    Color(0xFFE8F3FA),
    Color(0xFFFDEEEF),
    Color(0xFFFFF5E1),
)

internal val CardTintsDark = listOf(
    Color(0xFF1F2040),
    Color(0xFF172B22),
    Color(0xFF16282F),
    Color(0xFF2E1C1E),
    Color(0xFF2D2615),
)
