package com.mea.feature_main.domain.di

import com.mea.core_network.NetworkRequestable
import com.mea.feature_main.data.repository.MainFeatureRepositoryImpl
import com.mea.feature_main.data.source.MainFeatureLocalDataSource
import com.mea.feature_main.data.source.MainFeatureMockDataSource
import com.mea.feature_main.data.source.MainFeatureRemoteDataSource
import com.mea.feature_main.domain.repository.MainFeatureRepository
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
    fun provideRepository(
        localDataSource: MainFeatureLocalDataSource,
        remoteDataSource: MainFeatureRemoteDataSource,
        mockDataSource: MainFeatureMockDataSource
    ): MainFeatureRepository {
        return MainFeatureRepositoryImpl(localDataSource, remoteDataSource, mockDataSource)
    }

    @Provides
    @Singleton
    fun provideLocalDataSource(): MainFeatureLocalDataSource {
        return MainFeatureLocalDataSource()
    }

    @Provides
    @Singleton
    fun provideRemoteDataSource(
        networkRequestable: NetworkRequestable
    ): MainFeatureRemoteDataSource {
        return MainFeatureRemoteDataSource(
            networkRequestable
        )
    }

    @Provides
    @Singleton
    fun provideMockDataSource(): MainFeatureMockDataSource {
        return MainFeatureMockDataSource()
    }
}