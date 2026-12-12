package com.mea.feature_main.ui

import com.mea.core_data.badges.BadgeCatalog
import org.junit.Assert.assertEquals
import org.junit.Test

class BadgeLooksTest {
    @Test
    fun everyBadgeHasItsOwnPicture() {
        assertEquals(BadgeCatalog.all.map { it.id }.toSet(), badgeLooks.keys)
        assertEquals(badgeLooks.size, badgeLooks.values.map { it.icon.name }.toSet().size)
    }
}
