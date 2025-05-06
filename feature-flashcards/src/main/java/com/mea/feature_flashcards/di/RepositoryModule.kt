package com.mea.feature_flashcards.di

import com.mea.core_network.NetworkRequestable
import com.mea.feature_flashcards.data.repository.FlashcardsRepositoryImpl
import com.mea.feature_flashcards.data.source.FlashcardsLocalDataSource
import com.mea.feature_flashcards.data.source.FlashcardsMockDataSource
import com.mea.feature_flashcards.data.source.FlashcardsRemoteDataSource
import com.mea.feature_flashcards.domain.repository.FlashcardsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object RepositoryModule {
    @Provides
    @Singleton
    fun provideFlashcardsRepository(
        localDataSource: FlashcardsLocalDataSource,
        remoteDataSource: FlashcardsRemoteDataSource,
        mockDataSource: FlashcardsMockDataSource
    ): FlashcardsRepository {
        return FlashcardsRepositoryImpl(localDataSource, remoteDataSource, mockDataSource)
    }

    @Provides
    @Singleton
    fun provideFlashcardsLocalDataSource(): FlashcardsLocalDataSource {
        return FlashcardsLocalDataSource()
    }

    @Provides
    @Singleton
    fun provideFlashcardsRemoteDataSource(
        networkRequestable: NetworkRequestable
    ): FlashcardsRemoteDataSource {
        return FlashcardsRemoteDataSource(
            networkRequestable
        )
    }

    @Provides
    @Singleton
    fun provideFlashcardsMockDataSource(): FlashcardsMockDataSource {
        return FlashcardsMockDataSource()
    }
}