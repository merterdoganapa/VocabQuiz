package com.mea.feature_main.domain.di

import com.mea.feature_main.domain.repository.MainFeatureRepository
import com.mea.feature_main.domain.usecase.GetWordsUseCase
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
    fun provideGetWordsUseCase(
        repository: MainFeatureRepository
    ): GetWordsUseCase {
        return GetWordsUseCase(repository)
    }
}