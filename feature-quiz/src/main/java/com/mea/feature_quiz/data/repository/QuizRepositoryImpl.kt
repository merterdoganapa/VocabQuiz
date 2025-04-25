package com.mea.feature_quiz.data.repository

import com.mea.feature_quiz.data.source.Question
import com.mea.feature_quiz.data.source.QuizLocalDataSource
import com.mea.feature_quiz.data.source.QuizMockDataSource
import com.mea.feature_quiz.data.source.QuizRemoteDataSource
import com.mea.feature_quiz.domain.repository.QuizRepository
import javax.inject.Inject

class QuizRepositoryImpl @Inject constructor(
    private val quizLocalDataSource: QuizLocalDataSource,
    private val quizRemoteDataSource: QuizRemoteDataSource,
    private val quizMockDataSource: QuizMockDataSource
) : QuizRepository {

    override suspend fun getQuestions(userId: String): List<Question> {
        return quizRemoteDataSource.getQuestions(userId)
    }

    override suspend fun markWordsAsLearned(userId: String, wordIds: List<String>): List<String>? {
        return quizRemoteDataSource.markWordsAsLearned(userId, wordIds)
    }

}