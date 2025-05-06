package com.mea.feature_flashcards.domain.usecase

import com.mea.feature_flashcards.domain.repository.FlashcardsRepository
import javax.inject.Inject

class MarkWordsAsLearnedUseCase @Inject constructor(
    private val flashcardsRepository: FlashcardsRepository
) {
    suspend operator fun invoke(userId: String, wordIds: List<String>): List<String>? {
        return flashcardsRepository.markWordsAsLearned(userId, wordIds)
    }
} 