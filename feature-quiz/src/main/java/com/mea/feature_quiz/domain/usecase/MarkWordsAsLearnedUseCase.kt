package com.mea.feature_quiz.domain.usecase

import com.mea.feature_quiz.domain.repository.QuizRepository
import javax.inject.Inject

/**
 * Use case for marking words as learned.
 *
 * @property quizRepository The repository to interact with the quiz data.
 */
class MarkWordsAsLearnedUseCase @Inject constructor(
    private val quizRepository: QuizRepository
) {
    suspend operator fun invoke(userId: String, wordIds: List<String>): List<String>? {
        return quizRepository.markWordsAsLearned(userId, wordIds)
    }
}