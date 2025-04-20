package com.mea.feature_quiz.domain.repository

import com.mea.core_data.model.word.Word

interface QuizRepository {
    suspend fun getRandomWords(): List<Word>
}