package com.mea.feature_quiz.data.source

import com.google.gson.reflect.TypeToken
import com.mea.core_network.HttpMethod
import com.mea.core_network.NetworkRequestable
import com.mea.feature_quiz.data.model.GetQuestionsApiResponse
import com.mea.feature_quiz.data.model.MarkWordsAsLearnedApiResponse
import com.mea.feature_quiz.data.model.Question
import javax.inject.Inject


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
                "wordIds" to wordIds,
                "flashcard" to false
            ),
            responseType = object : TypeToken<MarkWordsAsLearnedApiResponse>() {}
        )

        return apiResponse.data?.wordIds
    }
}