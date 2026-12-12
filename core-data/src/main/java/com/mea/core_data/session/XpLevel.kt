package com.mea.core_data.session

/** Where a total XP sits on the level ladder; mirrors the server's rule so the app can draw progress offline. */
data class XpLevel(val level: Int, val xpIntoLevel: Int, val xpForNext: Int) {
    val ratio: Float get() = if (xpForNext == 0) 0f else (xpIntoLevel.toFloat() / xpForNext).coerceIn(0f, 1f)

    companion object {
        /** XP needed to climb from [level] to the next one. */
        fun xpToNext(level: Int): Int = 100 + 25 * level

        /** The total XP at which [level] is reached. */
        fun totalFor(level: Int): Int = (1 until level).sumOf(::xpToNext)

        fun forXp(totalXp: Int): XpLevel {
            var level = 1
            var rest = totalXp.coerceAtLeast(0)
            while (rest >= xpToNext(level)) {
                rest -= xpToNext(level)
                level++
            }
            return XpLevel(level, rest, xpToNext(level))
        }
    }
}
