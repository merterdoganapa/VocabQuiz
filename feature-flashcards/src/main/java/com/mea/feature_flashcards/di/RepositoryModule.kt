package com.mea.feature_flashcards.di

import com.mea.core_network.NetworkRequestable
import com.mea.feature_flashcards.data.repository.FlashcardsRepositoryImpl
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
        remoteDataSource: FlashcardsRemoteDataSource
    ): FlashcardsRepository {
        return FlashcardsRepositoryImpl(remoteDataSource)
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

}