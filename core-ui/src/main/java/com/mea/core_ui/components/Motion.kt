package com.mea.core_ui.components

import androidx.compose.animation.core.CubicBezierEasing

/** The app's two movement curves: arrivals shoot in and settle softly, departures pick up speed and leave. */
object Motion {
    val Arrive = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val Leave = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
}
