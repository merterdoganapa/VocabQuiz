package com.mea.feature_flashcards.domain.repository

import com.mea.feature_flashcards.data.model.FlashcardDto
import com.mea.feature_flashcards.domain.model.Flashcard

interface FlashcardsRepository {
    suspend fun getRandomFlashcards(userId: String, level: String? = null, category: String? = null, topic: String? = null): List<Flashcard>

    /** Words the user keeps getting wrong, most-missed first. */
    suspend fun getHardFlashcards(userId: String): List<Flashcard>

    /** Known words whose spaced-repetition review is due. */
    suspend fun getReviewFlashcards(userId: String): List<Flashcard>
}