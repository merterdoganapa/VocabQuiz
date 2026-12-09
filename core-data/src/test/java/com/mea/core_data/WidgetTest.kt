package com.mea.core_data

import com.mea.core_data.widget.widgetPercent
import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetTest {
    @Test
    fun percentIsClampedAndSafeForAZeroGoal() {
        assertEquals(0, widgetPercent(3, 0))
        assertEquals(30, widgetPercent(3, 10))
        assertEquals(100, widgetPercent(25, 10))
    }
}
