package com.mea.feature_quiz.domain.di

import com.mea.feature_quiz.domain.repository.QuizRepository
import com.mea.feature_quiz.domain.usecase.GetQuestionsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object QuizUseCaseModule {

    @Provides
    @Singleton
    fun provideGetRandomWordsUseCase(
        repository: QuizRepository
    ): GetQuestionsUseCase {
        return GetQuestionsUseCase(repository)
    }

}