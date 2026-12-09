package com.mea.feature_flashcards.data.source

import com.google.gson.reflect.TypeToken
import com.mea.core_network.HttpMethod
import com.mea.core_network.NetworkRequestable
import com.mea.core_network.Response
import com.mea.feature_flashcards.data.model.FlashcardDto
import com.mea.feature_flashcards.domain.model.Flashcard
import javax.inject.Inject

class GetFlashcardsApiResponse : Response<GetFlashcardsResponse>()

data class GetFlashcardsResponse(
    val flashcards: List<FlashcardDto>
)

class FlashcardsRemoteDataSource @Inject constructor(
    private val networkRequestable: NetworkRequestable
) {

    suspend fun getFlashcards(
        userId: String,
        endpoint: String = "/api/get-random-flashcards",
        level: String? = null,
        category: String? = null,
        focus: String? = null,
        topic: String? = null,
    ): List<FlashcardDto> {
        val apiResponse = networkRequestable.request(
            endpoint = endpoint,
            method = HttpMethod.POST,
            body = buildMap {
                put("userId", userId)
                if (level != null) put("level", level)
                if (category != null) put("category", category)
                if (focus != null) put("focus", focus)
                if (topic != null) put("topic", topic)
            },
            responseType = object : TypeToken<GetFlashcardsApiResponse>() {}
        )

        return apiResponse.data?.flashcards ?: emptyList()
    }
}