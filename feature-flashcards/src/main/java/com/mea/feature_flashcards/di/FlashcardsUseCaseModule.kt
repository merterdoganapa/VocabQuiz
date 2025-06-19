package com.mea.feature_flashcards.di

import com.mea.feature_flashcards.domain.repository.FlashcardsRepository
import com.mea.feature_flashcards.domain.usecase.GetFlashcardsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FlashcardsUseCaseModule {

    @Provides
    @Singleton
    fun provideGetRandomFlashcardsUseCase(
        repository: FlashcardsRepository
    ): GetFlashcardsUseCase {
        return GetFlashcardsUseCase(repository)
    }

}