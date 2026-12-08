package com.mea.feature_quiz.domain.usecase

import com.mea.core_data.session.QuizMode
import com.mea.feature_quiz.data.model.Question
import com.mea.feature_quiz.domain.repository.QuizRepository
import javax.inject.Inject

class GetQuestionsUseCase @Inject constructor(
    private val quizRepository: QuizRepository
) {
    suspend operator fun invoke(userId: String, mode: QuizMode = QuizMode.Meaning): List<Question>? {
        return quizRepository.getQuestions(userId, mode)
    }
}