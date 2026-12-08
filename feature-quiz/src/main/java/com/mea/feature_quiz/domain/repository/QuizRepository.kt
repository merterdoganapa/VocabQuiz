package com.mea.feature_quiz.domain.repository

import com.mea.core_data.session.QuizMode
import com.mea.feature_quiz.data.model.Question

interface QuizRepository {
    suspend fun getQuestions(userId: String, mode: QuizMode = QuizMode.Meaning): List<Question>?
}