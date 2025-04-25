package com.mea.feature_quiz.domain.repository

import com.mea.feature_quiz.data.source.Question

interface QuizRepository {
    suspend fun getQuestions(userId: String): List<Question>?
    suspend fun markWordsAsLearned(userId: String, wordIds: List<String>): List<String>?
}