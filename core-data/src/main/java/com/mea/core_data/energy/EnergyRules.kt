package com.mea.core_data.energy

/** Free learners have a few lessons' worth of energy that comes back with time. Kept free of Android so it can be tested. */
object EnergyRules {
    const val CAPACITY = 5
    const val REFILL_MS = 4 * 60 * 60 * 1000L
    const val AD_REFILL = 2
}

/** [energy] as it was at [anchorMs], the moment the refill now running began. */
data class EnergyState(val energy: Int, val anchorMs: Long) {

    /** The state after the refills that are due by [nowMs]. */
    fun at(nowMs: Long): EnergyState {
        if (energy >= EnergyRules.CAPACITY) return EnergyState(EnergyRules.CAPACITY, nowMs)
        // The phone's clock was moved back: start the wait again rather than owe or give anything.
        if (nowMs < anchorMs) return EnergyState(energy, nowMs)
        val gained = (nowMs - anchorMs) / EnergyRules.REFILL_MS
        if (energy + gained >= EnergyRules.CAPACITY) return EnergyState(EnergyRules.CAPACITY, nowMs)
        return EnergyState(energy + gained.toInt(), anchorMs + gained * EnergyRules.REFILL_MS)
    }

    fun spend(nowMs: Long): EnergyState = at(nowMs).let { it.copy(energy = (it.energy - 1).coerceAtLeast(0)) }

    fun add(amount: Int, nowMs: Long): EnergyState =
        at(nowMs).let { it.copy(energy = (it.energy + amount).coerceAtMost(EnergyRules.CAPACITY)) }
}

/** What the screens show. [nextAtMs] is when the next point arrives, 0 when none is coming. */
data class Energy(
    /** False where no energy limit applies at all, so nothing about it is shown. */
    val active: Boolean = false,
    val unlimited: Boolean = false,
    val count: Int = EnergyRules.CAPACITY,
    val nextAtMs: Long = 0,
) {
    val canStartLesson: Boolean get() = !active || unlimited || count > 0
}
