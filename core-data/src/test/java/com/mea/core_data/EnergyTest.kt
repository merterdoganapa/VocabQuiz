package com.mea.core_data

import com.mea.core_data.energy.EnergyRules.CAPACITY
import com.mea.core_data.energy.EnergyRules.REFILL_MS
import com.mea.core_data.energy.EnergyState
import org.junit.Assert.assertEquals
import org.junit.Test

class EnergyTest {
    private val now = 1_000 * REFILL_MS

    @Test
    fun aLessonCostsOneAndStartsTheWait() {
        val state = EnergyState(CAPACITY, 0).spend(now)
        assertEquals(EnergyState(CAPACITY - 1, now), state)
    }

    @Test
    fun energyComesBackOnePerRefillKeepingTheRemainder() {
        val state = EnergyState(1, now).at(now + 2 * REFILL_MS + 500)
        assertEquals(EnergyState(3, now + 2 * REFILL_MS), state)
        assertEquals(CAPACITY, EnergyState(0, now).at(now + 100 * REFILL_MS).energy)
    }

    @Test
    fun spendingDoesNotRestartARunningWait() {
        assertEquals(EnergyState(1, now), EnergyState(2, now).spend(now + 500))
    }

    @Test
    fun neverBelowZeroNorAboveCapacity() {
        assertEquals(0, EnergyState(0, now).spend(now).energy)
        assertEquals(CAPACITY, EnergyState(4, now).add(2, now).energy)
    }

    @Test
    fun turningTheClockBackGivesNothing() {
        val later = EnergyState(2, now).at(now - 10 * REFILL_MS)
        assertEquals(EnergyState(2, now - 10 * REFILL_MS), later)
    }
}
