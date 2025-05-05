package com.mea.feature_flashcards.data.source

import com.mea.feature_flashcards.ui.adapter.Flashcard
import javax.inject.Inject

class FlashcardsMockDataSource @Inject constructor() {
    suspend fun getFlashcards(userId: String): List<Flashcard> {
        return listOf(
        )
    }
}