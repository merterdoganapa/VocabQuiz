package com.mea.feature_quiz.data.source

import com.google.gson.reflect.TypeToken
import com.mea.core_data.data.model.WordTranslation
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
    val translation: HashMap<String, List<WordTranslation>>,
)

class MarkWordsAsLearnedApiResponse : Response<MarkWordsAsLearnedResponse>()

data class MarkWordsAsLearnedResponse(
    val wordIds: List<String>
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

    suspend fun markWordsAsLearned(userId: String, wordIds: List<String>): List<String>? {
        val apiResponse = networkRequestable.request(
            endpoint = "/api/mark-words-learned",
            method = HttpMethod.POST,
            body = mapOf(
                "userId" to userId,
                "wordIds" to wordIds
            ),
            responseType = object : TypeToken<MarkWordsAsLearnedApiResponse>() {}
        )

        return apiResponse.data?.wordIds
    }
}