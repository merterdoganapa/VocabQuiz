package com.mea.feature_quiz.domain.di

import com.mea.core_network.NetworkRequestable
import com.mea.feature_quiz.data.repository.QuizRepositoryImpl
import com.mea.feature_quiz.data.source.QuizLocalDataSource
import com.mea.feature_quiz.data.source.QuizMockDataSource
import com.mea.feature_quiz.data.source.QuizRemoteDataSource
import com.mea.feature_quiz.domain.repository.QuizRepository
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
    fun provideQuizRepository(
        localDataSource: QuizLocalDataSource,
        remoteDataSource: QuizRemoteDataSource,
        mockDataSource: QuizMockDataSource
    ): QuizRepository {
        return QuizRepositoryImpl(localDataSource, remoteDataSource, mockDataSource)
    }

    @Provides
    @Singleton
    fun provideQuizLocalDataSource(): QuizLocalDataSource {
        return QuizLocalDataSource()
    }

    @Provides
    @Singleton
    fun provideQuizRemoteDataSource(
        networkRequestable: NetworkRequestable
    ): QuizRemoteDataSource {
        return QuizRemoteDataSource(
            networkRequestable
        )
    }

    @Provides
    @Singleton
    fun provideQuizMockDataSource(): QuizMockDataSource {
        return QuizMockDataSource()
    }
}