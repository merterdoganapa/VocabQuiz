package com.mea.vocabquiz

import com.mea.vocabquiz.monetization.savedPercent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProPlanTest {
    @Test
    fun `the yearly saving is never overstated`() {
        // 79.99 against twelve times 9.99 saves 33.3%.
        assertEquals(33, savedPercent(79_990_000, 9_990_000))
        assertNull(savedPercent(130_000_000, 9_990_000))
        assertNull(savedPercent(79_990_000, 0))
    }
}
