package com.mea.feature_main.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mea.core_data.Analytics
import com.mea.core_data.NoAnalytics
import com.mea.core_data.avatar.Accessory
import com.mea.core_data.avatar.AccessorySlot
import com.mea.core_data.avatar.Wardrobe
import com.mea.core_data.avatar.WardrobeRepository
import com.mea.core_data.data.UserManager
import com.mea.core_data.today
import com.mea.feature_main.domain.usecase.GetStatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Date
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** [xp] is all the XP ever earned; null while it is loading or could not be read. */
data class ShopUiState(
    val xp: Int? = null,
    val failed: Boolean = false,
    val buying: Boolean = false,
    /** The last purchase did not go through. */
    val buyFailed: Boolean = false,
    /** Counts purchases, so the screen can celebrate each one. */
    val purchases: Int = 0,
)

@HiltViewModel
class ShopViewModel @Inject constructor(
    private val getStats: GetStatsUseCase,
    private val wardrobes: WardrobeRepository,
    private val userManager: UserManager,
    private val analytics: Analytics = NoAnalytics,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ShopUiState())
    val uiState: StateFlow<ShopUiState> = _uiState.asStateFlow()
    val wardrobe: StateFlow<Wardrobe> = wardrobes.wardrobe

    init {
        load()
        viewModelScope.launch { wardrobes.sync() }
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = ShopUiState()
            _uiState.value = try {
                val stats = getStats(userManager.getUserData()?.userId.orEmpty(), Date().today())
                ShopUiState(xp = stats?.xp, failed = stats == null)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                ShopUiState(failed = true)
            }
        }
    }

    fun buy(item: Accessory) {
        if (_uiState.value.buying) return
        _uiState.update { it.copy(buying = true, buyFailed = false) }
        viewModelScope.launch {
            val bought = wardrobes.buy(item)
            if (bought) analytics.log("shop_buy", mapOf("item" to item.wire, "price" to item.price))
            _uiState.update {
                it.copy(buying = false, buyFailed = !bought, purchases = it.purchases + if (bought) 1 else 0)
            }
        }
    }

    fun wear(item: Accessory) = wardrobes.wear(item)

    fun takeOff(slot: AccessorySlot) = wardrobes.takeOff(slot)
}
