package com.mea.feature_quiz.domain.di

import com.mea.core_network.NetworkRequestable
import com.mea.feature_quiz.data.repository.QuizRepositoryImpl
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
        remoteDataSource: QuizRemoteDataSource
    ): QuizRepository {
        return QuizRepositoryImpl(remoteDataSource)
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

}