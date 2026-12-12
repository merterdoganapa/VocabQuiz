package com.mea.core_data.avatar

enum class AccessorySlot { Head, Face, Neck, Back }

/**
 * Every outfit. [wire] is what gets saved. Free ones open when the learner reaches [level];
 * [pro] ones are open for as long as Pro lasts.
 */
enum class Accessory(val wire: String, val slot: AccessorySlot, val level: Int, val pro: Boolean = false) {
    BowTie("bow_tie", AccessorySlot.Neck, 2),
    RoundGlasses("round_glasses", AccessorySlot.Face, 3),
    PartyHat("party_hat", AccessorySlot.Head, 4),
    Tie("tie", AccessorySlot.Neck, 5),
    Scarf("scarf", AccessorySlot.Neck, 6),
    Beanie("beanie", AccessorySlot.Head, 7),
    Sunglasses("sunglasses", AccessorySlot.Face, 8),
    FlowerLei("flower_lei", AccessorySlot.Neck, 9),
    Cap("cap", AccessorySlot.Head, 10),
    HeartGlasses("heart_glasses", AccessorySlot.Face, 11),
    FlowerCrown("flower_crown", AccessorySlot.Head, 12),
    Monocle("monocle", AccessorySlot.Face, 13),
    Headphones("headphones", AccessorySlot.Head, 14),
    StarGlasses("star_glasses", AccessorySlot.Face, 15),
    Backpack("backpack", AccessorySlot.Back, 16),
    CowboyHat("cowboy_hat", AccessorySlot.Head, 17),
    TopHat("top_hat", AccessorySlot.Head, 18),
    PirateHat("pirate_hat", AccessorySlot.Head, 19),
    GraduationCap("graduation_cap", AccessorySlot.Head, 20),
    Cape("cape", AccessorySlot.Back, 21),
    Crown("crown", AccessorySlot.Head, 22),
    NeonVisor("neon_visor", AccessorySlot.Face, 0, pro = true),
    GoldChain("gold_chain", AccessorySlot.Neck, 0, pro = true),
    Halo("halo", AccessorySlot.Head, 0, pro = true),
    WizardHat("wizard_hat", AccessorySlot.Head, 0, pro = true),
    AngelWings("angel_wings", AccessorySlot.Back, 0, pro = true),
    DiamondCrown("diamond_crown", AccessorySlot.Head, 0, pro = true);

    fun unlocked(playerLevel: Int, isPro: Boolean): Boolean = if (pro) isPro else playerLevel >= level

    companion object {
        /** What climbing from [previous] to [now] opened, lowest first. */
        fun unlockedBetween(previous: Int, now: Int): List<Accessory> =
            entries.filter { !it.pro && it.level > previous && it.level <= now }

        fun fromWire(value: String?): Accessory? = entries.firstOrNull { it.wire == value }
    }
}

/** What the mascot has on: one item per slot. */
data class Wardrobe(val worn: Map<AccessorySlot, Accessory> = emptyMap()) {

    /** Unchanged when [item] is still locked. */
    fun wear(item: Accessory, playerLevel: Int, isPro: Boolean): Wardrobe =
        if (item.unlocked(playerLevel, isPro)) copy(worn = worn + (item.slot to item)) else this

    fun takeOff(slot: AccessorySlot): Wardrobe = copy(worn = worn - slot)

    /** Pro pieces are not shown while Pro is off, and come back with it. */
    fun visible(isPro: Boolean): Map<AccessorySlot, Accessory> = worn.filterValues { isPro || !it.pro }
}

/** How the mascot looks, as it travels between devices. */
data class Look(val worn: Set<String>, val mascot: String, val mascotName: String)

/**
 * Whether this device's look should replace the account's. It does when it changed here since the last sync,
 * or when the account has none yet; otherwise the account's look comes down.
 */
fun shouldPushLook(local: Look, lastSynced: Look?, serverHasLook: Boolean): Boolean =
    !serverHasLook || (lastSynced != null && local != lastSynced)
