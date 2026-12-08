package com.mea.core_network

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import javax.inject.Inject

class KtorNetworkRequestable @Inject constructor(
    private val client: HttpClient,
    private val gson: Gson,
    private val idTokenProvider: IdTokenProvider,
) : NetworkRequestable {
    override suspend fun <T> request(
        endpoint: String,
        method: HttpMethod,
        body: Any?,
        headers: Map<String, String>,
        responseType: TypeToken<T>
    ): T {
        val token = if (headers.keys.any { it.equals("Authorization", ignoreCase = true) }) null else
            try {
                idTokenProvider.idToken()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }

        val response = client.request {
            url(endpoint)

            this.method = when (method) {
                HttpMethod.GET -> io.ktor.http.HttpMethod.Get
                HttpMethod.POST -> io.ktor.http.HttpMethod.Post
                HttpMethod.PUT -> io.ktor.http.HttpMethod.Put
                HttpMethod.DELETE -> io.ktor.http.HttpMethod.Delete
            }

            headers.forEach { (key, value) ->
                header(key, value)
            }
            if (token != null) header("Authorization", "Bearer $token")

            if (body != null) {
                contentType(ContentType.Application.Json)
                setBody(body)
            }
        }

        val json = response.bodyAsText()

        return try {
            gson.fromJson(json, responseType.type)
        } catch (e: Exception) {
            @Suppress("UNCHECKED_CAST")
            response as T
        }
    }
}