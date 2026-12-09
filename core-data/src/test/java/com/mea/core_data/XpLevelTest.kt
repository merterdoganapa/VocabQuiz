package com.mea.core_data

import com.mea.core_data.session.XpLevel
import org.junit.Assert.assertEquals
import org.junit.Test

class XpLevelTest {
    @Test
    fun levelsMatchTheServerRule() {
        assertEquals(XpLevel(1, 0, 125), XpLevel.forXp(0))
        assertEquals(XpLevel(1, 124, 125), XpLevel.forXp(124))
        assertEquals(XpLevel(2, 0, 150), XpLevel.forXp(125))
        assertEquals(XpLevel(1, 0, 125), XpLevel.forXp(-3))
    }

    @Test
    fun ratioIsClamped() {
        assertEquals(0.5f, XpLevel(2, 75, 150).ratio, 0.001f)
    }
}
