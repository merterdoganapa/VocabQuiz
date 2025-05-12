package com.mea.feature_main.data.source

import com.google.gson.reflect.TypeToken
import com.mea.core_data.model.word.Word
import com.mea.core_network.HttpMethod
import com.mea.core_network.NetworkRequestable
import com.mea.core_network.Response
import com.mea.feature_main.data.model.UpdateUserActivityApiResponse
import com.mea.feature_main.data.model.UpdateUserActivityResponse
import javax.inject.Inject

class GetWordsApiResponse : Response<GetWordsResponse>()

data class GetWordsResponse(
    val words: List<WordDto>
)

data class WordDto(
    val word: String
)

class MainFeatureRemoteDataSource @Inject constructor(
    private val networkRequestable: NetworkRequestable
) {
    suspend fun getWords(
    ): List<Word> {
        val apiResponse = networkRequestable.request(
            endpoint = "/api/get-words",
            method = HttpMethod.GET,
            responseType = object : TypeToken<GetWordsApiResponse>() {}
        )

        return apiResponse.data?.words?.map {
            Word(it.word)
        } ?: emptyList()

    }

    suspend fun updateUserActivity(userId: String, loginDate: String): UpdateUserActivityResponse? {
        val apiResponse = networkRequestable.request(
            endpoint = "/api/update-user-activity",
            method = HttpMethod.POST,
            body = mapOf(
                "userId" to userId,
                "loginDate" to loginDate
            ),
            responseType = object : TypeToken<UpdateUserActivityApiResponse>() {}
        )

        return apiResponse.data
    }
}