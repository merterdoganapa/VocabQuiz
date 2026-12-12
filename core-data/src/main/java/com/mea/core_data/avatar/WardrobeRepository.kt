package com.mea.core_data.avatar

import android.content.Context
import com.google.gson.reflect.TypeToken
import com.mea.core_data.data.UserManager
import com.mea.core_data.settings.SettingsStore
import com.mea.core_network.HttpMethod
import com.mea.core_network.NetworkRequestable
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private data class WardrobeDto(
    val owned: List<String>? = null,
    val spent: Int = 0,
    val worn: List<String>? = null,
    val mascot: String? = null,
    val mascotName: String? = null,
    val hasLook: Boolean = false,
)

private data class WardrobeResponse(val data: WardrobeDto?)

/**
 * Each account's wardrobe. The server owns what was bought, so every phone shows the same and XP is spent once;
 * a copy stays on the device so the mascot is dressed offline.
 */
@Singleton
class WardrobeRepository @Inject constructor(
    @ApplicationContext context: Context,
    private val userManager: UserManager,
    private val network: NetworkRequestable,
    private val settings: SettingsStore,
) {
    private val prefs = context.getSharedPreferences("vocabquiz_wardrobe", Context.MODE_PRIVATE)
    private val userId get() = userManager.getUserData()?.userId.orEmpty()
    private val mutex = Mutex()

    private val _wardrobe = MutableStateFlow(read())
    val wardrobe: StateFlow<Wardrobe> = _wardrobe.asStateFlow()

    /** Call when the signed-in account may have changed. */
    fun refresh() {
        _wardrobe.value = read()
    }

    /** True when the server took the purchase; needs a connection, so the same XP cannot be spent twice. */
    suspend fun buy(item: Accessory): Boolean = mutex.withLock {
        val server = call("buy", "item" to item.wire) ?: return@withLock false
        save(owned(server).wear(item))
        true
    }

    fun wear(item: Accessory) = save(_wardrobe.value.wear(item))

    fun takeOff(slot: AccessorySlot) = save(_wardrobe.value.takeOff(slot))

    /** Brings the device and the account together. Does nothing without a connection; the next call retries. */
    suspend fun sync() = mutex.withLock {
        refresh()
        if (userId.isEmpty()) return@withLock
        var server = call("get") ?: return@withLock
        // Anything bought on this device before purchases were kept with the account.
        for (item in _wardrobe.value.owned.filter { it.wire !in server.owned.orEmpty() }) {
            server = call("buy", "item" to item.wire) ?: return@withLock
        }
        val local = look(_wardrobe.value)
        if (shouldPushLook(local, lastSynced(), server.hasLook)) {
            save(owned(server).copy(worn = _wardrobe.value.worn))
            server = call(
                "look", "worn" to local.worn.toList(), "mascot" to local.mascot, "mascotName" to local.mascotName,
            ) ?: return@withLock
        } else {
            server.mascot?.let(settings::setMascot)
            server.mascotName?.let(settings::setMascotName)
        }
        val bought = owned(server)
        val worn = server.worn.orEmpty().mapNotNull(Accessory::fromWire).filter { it in bought.owned }.associateBy { it.slot }
        save(bought.copy(worn = worn))
        remember(look(_wardrobe.value))
    }

    private fun owned(server: WardrobeDto) = Wardrobe(
        owned = server.owned.orEmpty().mapNotNull(Accessory::fromWire).toSet(),
        worn = _wardrobe.value.worn,
        spent = server.spent,
    )

    private fun look(wardrobe: Wardrobe) =
        Look(wardrobe.worn.values.map { it.wire }.toSet(), settings.mascot.value, settings.mascotName.value)

    private suspend fun call(action: String, vararg fields: Pair<String, Any>): WardrobeDto? = try {
        network.request(
            endpoint = "/api/wardrobe",
            method = HttpMethod.POST,
            body = mapOf("action" to action, *fields),
            responseType = object : TypeToken<WardrobeResponse>() {},
        ).data
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }

    private fun lastSynced(): Look? {
        val id = userId
        val mascot = prefs.getString("synced_mascot_$id", null) ?: return null
        return Look(
            prefs.getStringSet("synced_worn_$id", null).orEmpty().toSet(), mascot,
            prefs.getString("synced_name_$id", null).orEmpty(),
        )
    }

    private fun remember(look: Look) {
        val id = userId
        prefs.edit()
            .putStringSet("synced_worn_$id", look.worn)
            .putString("synced_mascot_$id", look.mascot)
            .putString("synced_name_$id", look.mascotName)
            .apply()
    }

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
