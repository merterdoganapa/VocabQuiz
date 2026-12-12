package com.mea.feature_main.domain.di

import com.mea.feature_main.domain.repository.MainFeatureRepository
import com.mea.feature_main.domain.usecase.GetMyWordsUseCase
import com.mea.feature_main.domain.usecase.GetStatsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    @Singleton
    fun provideGetMyWordsUseCase(
        repository: MainFeatureRepository
    ): GetMyWordsUseCase {
        return GetMyWordsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetStatsUseCase(
        repository: MainFeatureRepository
    ): GetStatsUseCase {
        return GetStatsUseCase(repository)
    }
}
