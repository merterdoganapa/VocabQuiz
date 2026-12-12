package com.mea.core_data.avatar

enum class AccessorySlot { Head, Face, Neck, Back }

/**
 * Everything the shop sells. [wire] is what gets saved; prices are in XP and must match the server's list.
 * [pro] items can only be bought with Pro, and stay owned after it ends.
 */
enum class Accessory(val wire: String, val slot: AccessorySlot, val price: Int, val pro: Boolean = false) {
    BowTie("bow_tie", AccessorySlot.Neck, 50),
    RoundGlasses("round_glasses", AccessorySlot.Face, 80),
    PartyHat("party_hat", AccessorySlot.Head, 100),
    Tie("tie", AccessorySlot.Neck, 120),
    Scarf("scarf", AccessorySlot.Neck, 150),
    Beanie("beanie", AccessorySlot.Head, 180),
    Sunglasses("sunglasses", AccessorySlot.Face, 200),
    FlowerLei("flower_lei", AccessorySlot.Neck, 220),
    Cap("cap", AccessorySlot.Head, 250),
    HeartGlasses("heart_glasses", AccessorySlot.Face, 300),
    FlowerCrown("flower_crown", AccessorySlot.Head, 320),
    Monocle("monocle", AccessorySlot.Face, 350),
    Headphones("headphones", AccessorySlot.Head, 400),
    StarGlasses("star_glasses", AccessorySlot.Face, 450),
    Backpack("backpack", AccessorySlot.Back, 500),
    CowboyHat("cowboy_hat", AccessorySlot.Head, 550),
    TopHat("top_hat", AccessorySlot.Head, 600),
    PirateHat("pirate_hat", AccessorySlot.Head, 700),
    GraduationCap("graduation_cap", AccessorySlot.Head, 800),
    Cape("cape", AccessorySlot.Back, 1000),
    Crown("crown", AccessorySlot.Head, 1500),
    NeonVisor("neon_visor", AccessorySlot.Face, 400, pro = true),
    GoldChain("gold_chain", AccessorySlot.Neck, 500, pro = true),
    Halo("halo", AccessorySlot.Head, 600, pro = true),
    WizardHat("wizard_hat", AccessorySlot.Head, 700, pro = true),
    AngelWings("angel_wings", AccessorySlot.Back, 900, pro = true),
    DiamondCrown("diamond_crown", AccessorySlot.Head, 1200, pro = true);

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

    /** Bought items are put on straight away. Unchanged when already owned, too expensive or Pro is missing. */
    fun buy(item: Accessory, totalXp: Int, isPro: Boolean = false): Wardrobe =
        if (item in owned || (item.pro && !isPro) || balance(totalXp) < item.price) this
        else copy(owned = owned + item, spent = spent + item.price).wear(item)

    /** One item per slot; only owned ones. */
    fun wear(item: Accessory): Wardrobe = if (item in owned) copy(worn = worn + (item.slot to item)) else this

    fun takeOff(slot: AccessorySlot): Wardrobe = copy(worn = worn - slot)
}

/** How the mascot looks, as it travels between devices. */
data class Look(val worn: Set<String>, val mascot: String, val mascotName: String)

/**
 * Whether this device's look should replace the account's. It does when it changed here since the last sync,
 * or when the account has none yet; otherwise the account's look comes down.
 */
fun shouldPushLook(local: Look, lastSynced: Look?, serverHasLook: Boolean): Boolean =
    !serverHasLook || (lastSynced != null && local != lastSynced)
