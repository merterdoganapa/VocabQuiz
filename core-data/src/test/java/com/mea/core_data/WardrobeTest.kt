package com.mea.core_data

import com.mea.core_data.avatar.Accessory
import com.mea.core_data.avatar.AccessorySlot
import com.mea.core_data.avatar.Look
import com.mea.core_data.avatar.Wardrobe
import com.mea.core_data.avatar.shouldPushLook
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Test

class WardrobeTest {

    @Test
    fun `buying spends the balance and puts the item on`() {
        val after = Wardrobe().buy(Accessory.PartyHat, totalXp = 135)
        assertEquals(35, after.balance(135))
        assertEquals(Accessory.PartyHat, after.worn[AccessorySlot.Head])
    }

    @Test
    fun `nothing happens without enough balance`() {
        val start = Wardrobe().buy(Accessory.PartyHat, totalXp = 135)
        assertEquals(start, start.buy(Accessory.BowTie, totalXp = 135))
    }

    @Test
    fun `an owned item is not paid for twice`() {
        val once = Wardrobe().buy(Accessory.BowTie, totalXp = 500)
        assertEquals(once, once.buy(Accessory.BowTie, totalXp = 500))
    }

    @Test
    fun `one item per slot and taking off keeps ownership`() {
        val two = Wardrobe().buy(Accessory.PartyHat, 500).buy(Accessory.Cap, 500)
        assertEquals(Accessory.Cap, two.worn[AccessorySlot.Head])
        val off = two.takeOff(AccessorySlot.Head)
        assertNull(off.worn[AccessorySlot.Head])
        assertEquals(Accessory.PartyHat, off.wear(Accessory.PartyHat).worn[AccessorySlot.Head])
    }

    @Test
    fun `only owned items can be worn`() {
        assertEquals(Wardrobe(), Wardrobe().wear(Accessory.Crown))
    }

    @Test
    fun `Pro items need Pro to buy and stay wearable afterwards`() {
        assertEquals(Wardrobe(), Wardrobe().buy(Accessory.Halo, totalXp = 5000))
        val bought = Wardrobe().buy(Accessory.Halo, totalXp = 5000, isPro = true)
        assertEquals(Accessory.Halo, bought.takeOff(AccessorySlot.Head).wear(Accessory.Halo).worn[AccessorySlot.Head])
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
