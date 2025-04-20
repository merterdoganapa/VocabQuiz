package com.mea.feature_quiz.data.source

import com.google.gson.reflect.TypeToken
import com.mea.core_data.model.word.Word
import com.mea.core_network.HttpMethod
import com.mea.core_network.NetworkRequestable
import com.mea.core_network.Response
import javax.inject.Inject

class GetWordsApiResponse : Response<GetWordsResponse>()

data class GetWordsResponse(
    val words: List<WordDto>
)

data class WordDto(
    val word: String
)

class QuizRemoteDataSource @Inject constructor(
    private val networkRequestable: NetworkRequestable
) {
    suspend fun getRandomWords(
    ): List<Word> {
        val apiResponse = networkRequestable.request(
            endpoint = "/api/get-random-words",
            method = HttpMethod.POST,
            responseType = object : TypeToken<GetWordsApiResponse>() {}
        )

        return apiResponse.data?.words?.map {
            Word(it.word)
        } ?: emptyList()
    }
}