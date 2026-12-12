package com.mea.vocabquiz.monetization

import com.mea.core_data.energy.EnergyLimits
import com.mea.vocabquiz.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object MonetizationModule {
    /** Without a rewarded ad unit there would be no way to refill, so lessons stay unlimited. */
    @Provides
    fun energyLimits(): EnergyLimits = EnergyLimits(enabled = BuildConfig.ADMOB_REWARDED_ID.isNotEmpty())
}
