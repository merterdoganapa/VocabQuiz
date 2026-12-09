package com.mea.feature_quiz.data.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mea.core_data.OfflineCache
import com.mea.core_data.cachedList
import com.mea.core_data.session.QuizMode
import com.mea.feature_quiz.data.model.Question
import com.mea.feature_quiz.data.source.QuizRemoteDataSource
import com.mea.feature_quiz.domain.repository.QuizRepository
import javax.inject.Inject

/** The last question set of each mode is remembered, so a quiz can be replayed without a connection. */
class QuizRepositoryImpl @Inject constructor(
    private val quizRemoteDataSource: QuizRemoteDataSource,
    private val cache: OfflineCache,
    private val gson: Gson,
) : QuizRepository {

    override suspend fun getQuestions(userId: String, mode: QuizMode): List<Question> =
        cache.cachedList("quiz_${mode.wire}_$userId", gson, object : TypeToken<List<Question>>() {}) {
            quizRemoteDataSource.getQuestions(userId, mode)
        }
}
