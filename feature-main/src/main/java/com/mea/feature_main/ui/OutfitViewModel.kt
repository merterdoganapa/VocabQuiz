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
import kotlinx.coroutines.launch

/** [xp] is all the XP ever earned; it decides what is open. */
data class OutfitUiState(val xp: Int = 0)

@HiltViewModel
class OutfitViewModel @Inject constructor(
    private val getStats: GetStatsUseCase,
    private val wardrobes: WardrobeRepository,
    private val userManager: UserManager,
    private val analytics: Analytics = NoAnalytics,
) : ViewModel() {

    // What was last seen is shown at once, so the wardrobe works without a connection.
    private val _uiState = MutableStateFlow(OutfitUiState(wardrobes.knownXp))
    val uiState: StateFlow<OutfitUiState> = _uiState.asStateFlow()
    val wardrobe: StateFlow<Wardrobe> = wardrobes.wardrobe

    init {
        viewModelScope.launch { wardrobes.sync() }
        viewModelScope.launch {
            try {
                getStats(userManager.getUserData()?.userId.orEmpty(), Date().today())?.let {
                    wardrobes.knownXp = it.xp
                    _uiState.value = OutfitUiState(it.xp)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    fun wear(item: Accessory, isPro: Boolean) {
        wardrobes.wear(item, isPro)
        analytics.log("outfit_wear", mapOf("item" to item.wire))
    }

    fun takeOff(slot: AccessorySlot) = wardrobes.takeOff(slot)
}
