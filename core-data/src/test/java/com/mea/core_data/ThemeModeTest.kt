package com.mea.core_data

import com.mea.core_data.settings.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {
    @Test
    fun unknownOrMissingValueFollowsTheSystem() {
        assertEquals(ThemeMode.System, ThemeMode.fromWire(null))
        assertEquals(ThemeMode.System, ThemeMode.fromWire("sepia"))
    }

    @Test
    fun savedValuesRoundTrip() {
        ThemeMode.entries.forEach { assertEquals(it, ThemeMode.fromWire(it.wire)) }
    }
}
