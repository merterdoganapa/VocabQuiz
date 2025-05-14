package com.mea.feature_flashcards.data.source

import com.mea.core_data.data.model.Word
import javax.inject.Inject

class FlashcardsMockDataSource @Inject constructor() {
    suspend fun getFlashcards(userId: String): List<Word> {
        return listOf(
        )
    }
}