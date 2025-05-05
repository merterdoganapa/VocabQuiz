package com.mea.feature_flashcards.data.source

import com.google.gson.reflect.TypeToken
import com.mea.core_network.HttpMethod
import com.mea.core_network.NetworkRequestable
import com.mea.core_network.Response
import com.mea.feature_flashcards.ui.adapter.Flashcard
import javax.inject.Inject

class GetQuestionsApiResponse : Response<GetFlashcardsResponse>()

data class GetFlashcardsResponse(
    val flashcards: List<Flashcard>
)

class MarkWordsAsLearnedApiResponse : Response<MarkWordsAsLearnedResponse>()

data class MarkWordsAsLearnedResponse(
    val wordIds: List<String>
)

class FlashcardsRemoteDataSource @Inject constructor(
    private val networkRequestable: NetworkRequestable
) {

    suspend fun getFlashcards(
        userId: String
    ): List<Flashcard> {
        val apiResponse = networkRequestable.request(
            endpoint = "/api/get-random-flashcards",
            method = HttpMethod.POST,
            body = mapOf(
                "userId" to userId
            ),
            responseType = object : TypeToken<GetQuestionsApiResponse>() {}
        )

        return apiResponse.data?.flashcards ?: emptyList()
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