package com.mea.core_data.avatar

enum class AccessorySlot { Head, Face, Neck, Back }

/** Everything the shop sells. [wire] is what gets saved on the device; prices are in XP. */
enum class Accessory(val wire: String, val slot: AccessorySlot, val price: Int) {
    BowTie("bow_tie", AccessorySlot.Neck, 50),
    RoundGlasses("round_glasses", AccessorySlot.Face, 80),
    PartyHat("party_hat", AccessorySlot.Head, 100),
    Scarf("scarf", AccessorySlot.Neck, 150),
    Sunglasses("sunglasses", AccessorySlot.Face, 200),
    Cap("cap", AccessorySlot.Head, 250),
    Headphones("headphones", AccessorySlot.Head, 400),
    StarGlasses("star_glasses", AccessorySlot.Face, 450),
    TopHat("top_hat", AccessorySlot.Head, 600),
    GraduationCap("graduation_cap", AccessorySlot.Head, 800),
    Cape("cape", AccessorySlot.Back, 1000),
    Crown("crown", AccessorySlot.Head, 1500);

    companion object {
        fun fromWire(value: String?): Accessory? = entries.firstOrNull { it.wire == value }
    }
}

/**
 * What the learner owns and wears. Buying spends from a balance of its own, so the XP that makes up the level
 * is never taken away: balance = XP earned - XP spent here.
 */
data class Wardrobe(
    val owned: Set<Accessory> = emptySet(),
    val worn: Map<AccessorySlot, Accessory> = emptyMap(),
    val spent: Int = 0,
) {
    fun balance(totalXp: Int): Int = (totalXp - spent).coerceAtLeast(0)

    /** Bought items are put on straight away. Unchanged when already owned or too expensive. */
    fun buy(item: Accessory, totalXp: Int): Wardrobe =
        if (item in owned || balance(totalXp) < item.price) this
        else copy(owned = owned + item, spent = spent + item.price).wear(item)

    /** One item per slot; only owned ones. */
    fun wear(item: Accessory): Wardrobe = if (item in owned) copy(worn = worn + (item.slot to item)) else this

    fun takeOff(slot: AccessorySlot): Wardrobe = copy(worn = worn - slot)
}
