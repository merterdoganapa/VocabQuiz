package com.mea.core_ui.components

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Space at the bottom of the screen taken by a floating bar. Scrolling screens add it to their content padding so
 * the last item can be scrolled clear of the bar.
 */
val LocalBottomBarInset = compositionLocalOf<Dp> { 0.dp }
