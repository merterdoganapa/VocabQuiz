package com.mea.feature_main.data.source

import com.google.gson.reflect.TypeToken
import com.mea.core_data.data.mapper.toDomain
import com.mea.core_data.data.model.Word
import com.mea.core_data.domain.WordDto
import com.mea.core_network.HttpMethod
import com.mea.core_network.NetworkRequestable
import com.mea.core_network.Response
import com.mea.feature_main.data.model.RecommendedWordsApiResponse
import com.mea.feature_main.data.model.StatsApiResponse
import com.mea.feature_main.data.model.StatsResponse
import com.mea.feature_main.data.model.UpdateUserActivityApiResponse
import com.mea.feature_main.data.model.UpdateUserActivityResponse
import javax.inject.Inject

class GetWordsApiResponse : Response<GetWordsResponse>()

class DeleteAccountApiResponse : Response<Any>()

data class GetWordsResponse(
    val words: List<WordDto>
)


class MainFeatureRemoteDataSource @Inject constructor(
    private val networkRequestable: NetworkRequestable
) {
    suspend fun getMyWords(userId: String): List<Word> {
        val apiResponse = networkRequestable.request(
            endpoint = "/api/get-my-words",
            method = HttpMethod.POST,
            body = mapOf(
                "userId" to userId
            ),
            responseType = object : TypeToken<GetWordsApiResponse>() {}
        )

        return apiResponse.data?.words?.map {
            it.toDomain()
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

    suspend fun getRecommendedWords(userId: String): List<Word>? {
        val apiResponse = networkRequestable.request(
            endpoint = "/api/get-recommended-words",
            method = HttpMethod.POST,
            body = mapOf(
                "userId" to userId
            ),
            responseType = object : TypeToken<RecommendedWordsApiResponse>() {}
        )
        return apiResponse.data?.recommended?.map {
            it.toDomain()
        }
    }

    suspend fun deleteAccount(): Boolean {
        // The server identifies the caller from the ID token alone.
        val apiResponse = networkRequestable.request(
            endpoint = "/api/delete-account",
            method = HttpMethod.POST,
            body = emptyMap<String, String>(),
            responseType = object : TypeToken<DeleteAccountApiResponse>() {}
        )
        return apiResponse.status == 200
    }

    suspend fun getStats(userId: String, localDate: String): StatsResponse? {
        val apiResponse = networkRequestable.request(
            endpoint = "/api/get-stats",
            method = HttpMethod.POST,
            body = mapOf("userId" to userId, "localDate" to localDate),
            responseType = object : TypeToken<StatsApiResponse>() {}
        )
        return apiResponse.data
    }
}
