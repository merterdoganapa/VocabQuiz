package com.mea.core_data.avatar

import android.content.Context
import com.google.gson.reflect.TypeToken
import com.mea.core_data.data.UserManager
import com.mea.core_data.session.XpLevel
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
    val worn: List<String>? = null,
    val mascot: String? = null,
    val mascotName: String? = null,
    val hasLook: Boolean = false,
)

private data class WardrobeResponse(val data: WardrobeDto?)

/** What each account's mascot wears, kept on the device and with the account so other phones show the same. */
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

    private var pulledFor: String? = null

    /** Call when the signed-in account may have changed. */
    fun refresh() {
        _wardrobe.value = read()
    }

    /** The XP last seen for this account, so the wardrobe still knows what is open without a connection. */
    var knownXp: Int
        get() = prefs.getInt("xp_$userId", 0)
        set(value) = prefs.edit().putInt("xp_$userId", value).apply()

    fun wear(item: Accessory, isPro: Boolean) =
        save(_wardrobe.value.wear(item, XpLevel.forXp(knownXp).level, isPro))

    fun takeOff(slot: AccessorySlot) = save(_wardrobe.value.takeOff(slot))

    /**
     * Brings the device and the account together. Does nothing without a connection; the next call retries.
     * The account is asked once per app start and again only when the look changed here, so a change made on
     * another phone arrives the next time the app starts.
     */
    suspend fun sync() = mutex.withLock {
        refresh()
        if (userId.isEmpty()) return@withLock
        val local = look(_wardrobe.value)
        if (pulledFor == userId && local == lastSynced()) return@withLock
        var server = call("get") ?: return@withLock
        if (shouldPushLook(local, lastSynced(), server.hasLook)) {
            server = call(
                "look", "worn" to local.worn.toList(), "mascot" to local.mascot, "mascotName" to local.mascotName,
            ) ?: return@withLock
            // What was sent, not what is worn now: a change made meanwhile still counts as unsent.
            remember(local)
        } else {
            server.mascot?.let(settings::setMascot)
            server.mascotName?.let(settings::setMascotName)
            save(Wardrobe(server.worn.orEmpty().mapNotNull(Accessory::fromWire).associateBy { it.slot }))
            remember(look(_wardrobe.value))
        }
        pulledFor = userId
    }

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

    private fun read() = Wardrobe(
        prefs.getStringSet("worn_$userId", null).orEmpty().mapNotNull(Accessory::fromWire).associateBy { it.slot },
    )

    private fun save(next: Wardrobe) {
        prefs.edit().putStringSet("worn_$userId", next.worn.values.map { it.wire }.toSet()).apply()
        _wardrobe.value = next
    }
}
