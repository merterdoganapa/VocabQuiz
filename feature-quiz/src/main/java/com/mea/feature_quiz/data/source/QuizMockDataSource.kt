package com.mea.feature_quiz.data.source

import com.mea.core_data.model.word.Word
import javax.inject.Inject

class QuizMockDataSource @Inject constructor() {
    suspend fun getWords(userId:String): List<Word> {
        return listOf(
        )
    }
}