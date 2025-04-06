package com.mea.common_utils.network

import com.google.gson.reflect.TypeToken

interface NetworkRequestable {
    suspend fun <T> request(
        endpoint: String,
        method: HttpMethod,
        body: Any? = null,
        headers: Map<String, String> = emptyMap(),
        responseType: TypeToken<T>
    ): T
}

enum class HttpMethod {
    GET, POST, PUT, DELETE
}

sealed class NetworkError : Exception() {
    object InvalidURL : NetworkError()
    object NoData : NetworkError()
    object DecodingError : NetworkError()
    data class HttpError(val statusCode: Int) : NetworkError()
    object Unauthorized : NetworkError()
    data class Custom(override val message: String) : NetworkError()
}