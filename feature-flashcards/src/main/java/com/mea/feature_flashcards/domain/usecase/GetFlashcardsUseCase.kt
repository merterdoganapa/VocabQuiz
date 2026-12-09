package com.mea.feature_flashcards.domain.usecase

import com.mea.feature_flashcards.domain.model.Flashcard
import com.mea.feature_flashcards.domain.repository.FlashcardsRepository
import javax.inject.Inject

class GetFlashcardsUseCase @Inject constructor(
    private val flashcardsRepository: FlashcardsRepository
) {
    /** [review] picks the words due for spaced-repetition review instead of new ones. */
    suspend operator fun invoke(
        userId: String,
        review: Boolean = false,
        level: String? = null,
        category: String? = null,
        hard: Boolean = false,
        topic: String? = null,
    ): List<Flashcard> {
        return when {
            hard -> flashcardsRepository.getHardFlashcards(userId)
            review -> flashcardsRepository.getReviewFlashcards(userId)
            else -> flashcardsRepository.getRandomFlashcards(userId, level, category, topic)
        }
    }
}