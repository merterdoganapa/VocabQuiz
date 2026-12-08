package com.mea.feature_quiz.data.model

import com.mea.core_data.data.model.WordTranslation
import com.mea.core_network.Response

class GetQuestionsApiResponse : Response<GetQuestionsResponse>()

data class GetQuestionsResponse(
    val questions: List<Question>
)

data class Question(
    val questionId: String,
    val questionWord: String,
    val partOfSpeech: String,
    val level: String,
    val answers: List<Answer>,
    val correctAnswerIndex: Int,
    /** Example sentence with the word blanked out; only sent for cloze quizzes. */
    val clozeSentence: String? = null,
)

data class Answer(
    val id: String,
    val word: String,
    val translation: HashMap<String, List<WordTranslation>>,
)