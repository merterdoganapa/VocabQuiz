package com.mea.core_data

import com.mea.core_data.avatar.Accessory
import com.mea.core_data.avatar.AccessorySlot
import com.mea.core_data.avatar.Look
import com.mea.core_data.avatar.Wardrobe
import com.mea.core_data.avatar.shouldPushLook
import com.mea.core_data.session.XpLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WardrobeTest {

    @Test
    fun `every level from 2 to 22 opens exactly one outfit`() {
        assertEquals((2..22).toList(), Accessory.entries.filter { !it.pro }.map { it.level }.sorted())
    }

    @Test
    fun `a level is reached at the XP the ladder says`() {
        for (level in 1..25) {
            val xp = XpLevel.totalFor(level)
            assertEquals(level, XpLevel.forXp(xp).level)
            if (level > 1) assertEquals(level - 1, XpLevel.forXp(xp - 1).level)
        }
    }

    @Test
    fun `a locked outfit cannot be worn`() {
        assertEquals(Wardrobe(), Wardrobe().wear(Accessory.Crown, playerLevel = 2, isPro = false))
        val worn = Wardrobe().wear(Accessory.BowTie, playerLevel = 2, isPro = false)
        assertEquals(Accessory.BowTie, worn.worn[AccessorySlot.Neck])
        assertNull(worn.takeOff(AccessorySlot.Neck).worn[AccessorySlot.Neck])
    }

    @Test
    fun `Pro outfits hide when Pro ends and return with it`() {
        val worn = Wardrobe().wear(Accessory.Halo, playerLevel = 1, isPro = true)
        assertTrue(worn.visible(isPro = false).isEmpty())
        assertEquals(Accessory.Halo, worn.visible(isPro = true)[AccessorySlot.Head])
    }

    @Test
    fun `climbing levels reports what opened`() {
        assertEquals(listOf(Accessory.RoundGlasses, Accessory.PartyHat), Accessory.unlockedBetween(2, 4))
        assertTrue(Accessory.unlockedBetween(30, 31).isEmpty())
    }

    @Test
    fun `a fresh device takes the account's look instead of overwriting it`() {
        val local = Look(emptySet(), "fox", "Lexi")
        assertFalse(shouldPushLook(local, lastSynced = null, serverHasLook = true))
        assertTrue(shouldPushLook(local, lastSynced = null, serverHasLook = false))
    }

    @Test
    fun `a change made here goes up, an untouched device follows the account`() {
        val synced = Look(emptySet(), "fox", "Lexi")
        assertTrue(shouldPushLook(synced.copy(mascot = "cat"), synced, serverHasLook = true))
        assertFalse(shouldPushLook(synced, synced, serverHasLook = true))
    }
}
