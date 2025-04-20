package com.mea.feature_quiz.domain.usecase

import com.mea.feature_quiz.data.source.Question
import com.mea.feature_quiz.domain.repository.QuizRepository
import javax.inject.Inject

class GetQuestionsUseCase @Inject constructor(
    private val quizRepository: QuizRepository
) {
    suspend operator fun invoke(userId: String): List<Question>? {
        return quizRepository.getQuestions(userId)
    }
}