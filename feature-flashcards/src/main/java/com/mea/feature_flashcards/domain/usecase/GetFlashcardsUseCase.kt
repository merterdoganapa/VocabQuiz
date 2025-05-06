package com.mea.feature_flashcards.domain.usecase

import com.mea.feature_flashcards.domain.model.Flashcard
import com.mea.feature_flashcards.domain.repository.FlashcardsRepository
import javax.inject.Inject

class GetFlashcardsUseCase @Inject constructor(
    private val flashcardsRepository: FlashcardsRepository
) {
    suspend operator fun invoke(userId: String): List<Flashcard> {
        return flashcardsRepository.getRandomFlashcards(userId)
    }
}