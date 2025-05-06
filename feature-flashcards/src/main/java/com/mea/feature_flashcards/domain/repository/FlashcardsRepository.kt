package com.mea.feature_flashcards.domain.repository

import com.mea.feature_flashcards.data.model.FlashcardDto
import com.mea.feature_flashcards.domain.model.Flashcard

interface FlashcardsRepository {
    suspend fun getRandomFlashcards(userId: String): List<Flashcard>
    suspend fun markWordsAsLearned(userId: String, wordIds: List<String>): List<String>?
}