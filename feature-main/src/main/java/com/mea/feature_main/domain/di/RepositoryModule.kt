package com.mea.feature_main.domain.di

import com.mea.core_network.NetworkRequestable
import com.mea.feature_main.data.repository.MainFeatureRepositoryImpl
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
        remoteDataSource: MainFeatureRemoteDataSource,
        statsCache: com.mea.feature_main.data.repository.StatsCache
    ): MainFeatureRepository {
        return MainFeatureRepositoryImpl(remoteDataSource, statsCache)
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

}