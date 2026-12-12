package com.mea.core_data.avatar

import android.content.Context
import com.mea.core_data.data.UserManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Keeps each account's wardrobe on this device. */
@Singleton
class WardrobeRepository @Inject constructor(
    @ApplicationContext context: Context,
    private val userManager: UserManager,
) {
    private val prefs = context.getSharedPreferences("vocabquiz_wardrobe", Context.MODE_PRIVATE)
    private val userId get() = userManager.getUserData()?.userId.orEmpty()

    private val _wardrobe = MutableStateFlow(read())
    val wardrobe: StateFlow<Wardrobe> = _wardrobe.asStateFlow()

    /** Call when the signed-in account may have changed. */
    fun refresh() {
        _wardrobe.value = read()
    }

    fun buy(item: Accessory, totalXp: Int): Boolean {
        refresh()
        val next = _wardrobe.value.buy(item, totalXp)
        if (next == _wardrobe.value) return false
        save(next)
        return true
    }

    fun wear(item: Accessory) = save(_wardrobe.value.wear(item))

    fun takeOff(slot: AccessorySlot) = save(_wardrobe.value.takeOff(slot))

    private fun read(): Wardrobe {
        val id = userId
        val owned = prefs.getStringSet("owned_$id", null).orEmpty().mapNotNull(Accessory::fromWire).toSet()
        val worn = prefs.getStringSet("worn_$id", null).orEmpty().mapNotNull(Accessory::fromWire)
            .filter { it in owned }.associateBy { it.slot }
        return Wardrobe(owned, worn, prefs.getInt("spent_$id", 0))
    }

    private fun save(next: Wardrobe) {
        val id = userId
        prefs.edit()
            .putStringSet("owned_$id", next.owned.map { it.wire }.toSet())
            .putStringSet("worn_$id", next.worn.values.map { it.wire }.toSet())
            .putInt("spent_$id", next.spent)
            .apply()
        _wardrobe.value = next
    }
}
