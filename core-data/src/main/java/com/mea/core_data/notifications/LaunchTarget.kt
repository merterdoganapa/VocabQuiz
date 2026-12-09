package com.mea.core_data.notifications

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Where a tapped notification should land once the app is open. */
enum class LaunchDestination(val wire: String) {
    Learn("learn"),
    Review("review"),
    ;

    companion object {
        fun fromWire(value: String?): LaunchDestination? = entries.firstOrNull { it.wire == value }
    }
}

/** Holds a pending notification destination until the main screen is shown (it may need a login first). */
object LaunchTarget {
    const val EXTRA = "launch_destination"

    private val _pending = MutableStateFlow<LaunchDestination?>(null)
    val pending: StateFlow<LaunchDestination?> = _pending.asStateFlow()

    fun set(destination: LaunchDestination?) {
        _pending.value = destination
    }

    fun consume() {
        _pending.value = null
    }

    /** The screen a notification of this kind should open. */
    fun forKind(kind: ReminderKind): LaunchDestination? = when (kind) {
        ReminderKind.ReviewDue -> LaunchDestination.Review
        ReminderKind.StreakAtRisk, ReminderKind.GoalAlmost, ReminderKind.Daily -> LaunchDestination.Learn
    }
}
