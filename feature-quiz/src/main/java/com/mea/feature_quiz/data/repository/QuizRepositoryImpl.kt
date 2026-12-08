package com.mea.feature_quiz.data.repository

import com.mea.core_data.session.QuizMode
import com.mea.feature_quiz.data.model.Question
import com.mea.feature_quiz.data.source.QuizRemoteDataSource
import com.mea.feature_quiz.domain.repository.QuizRepository
import javax.inject.Inject

class QuizRepositoryImpl @Inject constructor(
    private val quizRemoteDataSource: QuizRemoteDataSource
) : QuizRepository {

    override suspend fun getQuestions(userId: String, mode: QuizMode): List<Question> {
        return quizRemoteDataSource.getQuestions(userId, mode)
    }
}
