package com.mea.core_data.energy

import android.content.Context
import com.mea.core_data.monetization.ProRepository
import com.mea.core_data.session.SessionType
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Whether this build limits lessons; the app decides, as it knows if there are ads to refill with. */
data class EnergyLimits(val enabled: Boolean)

/** Told about every finished lesson. */
fun interface LessonCost {
    fun lessonFinished(type: SessionType)
}

val NoLessonCost = LessonCost {}

/** The learner's energy, kept on this device. Reviews are free and Pro has no limit. */
@Singleton
class EnergyRepository @Inject constructor(
    @ApplicationContext context: Context,
    private val pro: ProRepository,
    private val limits: EnergyLimits,
) : LessonCost {
    private val prefs = context.getSharedPreferences("vocabquiz_energy", Context.MODE_PRIVATE)
    private val _energy = MutableStateFlow(Energy())
    val energy: StateFlow<Energy> = _energy.asStateFlow()

    init {
        refresh()
    }

    private val limited get() = limits.enabled && !pro.isPro.value

    private fun load(now: Long) =
        EnergyState(prefs.getInt(ENERGY, EnergyRules.CAPACITY), prefs.getLong(ANCHOR, now))

    private fun save(state: EnergyState) {
        prefs.edit().putInt(ENERGY, state.energy).putLong(ANCHOR, state.anchorMs).apply()
    }

    fun refresh(): Energy {
        val now = System.currentTimeMillis()
        val state = load(now).at(now)
        save(state)
        val next = if (limited && state.energy < EnergyRules.CAPACITY) state.anchorMs + EnergyRules.REFILL_MS else 0
        return Energy(limits.enabled, pro.isPro.value, state.energy, next).also { _energy.value = it }
    }

    override fun lessonFinished(type: SessionType) {
        if (!limited || type == SessionType.Review) return
        val now = System.currentTimeMillis()
        save(load(now).spend(now))
        refresh()
    }

    fun addFromAd() {
        val now = System.currentTimeMillis()
        save(load(now).add(EnergyRules.AD_REFILL, now))
        refresh()
    }

    private companion object {
        const val ENERGY = "energy"
        const val ANCHOR = "anchor"
    }
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class EnergyModule {
    @Binds
    abstract fun bindLessonCost(impl: EnergyRepository): LessonCost
}
