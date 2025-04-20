package com.mea.feature_quiz.data.source

import com.google.gson.reflect.TypeToken
import com.mea.core_data.model.word.Word
import com.mea.core_network.HttpMethod
import com.mea.core_network.NetworkRequestable
import com.mea.core_network.Response
import javax.inject.Inject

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
    val correctAnswerIndex: Int
)

data class Answer(
    val id: String,
    val word: String,
    val translation: String
)

class QuizRemoteDataSource @Inject constructor(
    private val networkRequestable: NetworkRequestable
) {
    suspend fun getQuestions(
        userId: String
    ): List<Question> {
        val apiResponse = networkRequestable.request(
            endpoint = "/api/get-random-words",
            method = HttpMethod.POST,
            body = mapOf(
                "userId" to userId
            ),
            responseType = object : TypeToken<GetQuestionsApiResponse>() {}
        )

        return apiResponse.data?.questions ?: emptyList()
    }
}