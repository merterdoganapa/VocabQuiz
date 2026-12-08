package com.mea.core_network

import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.serialization.gson.gson
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideHttpClient(): HttpClient {
        return HttpClient(Android) {
            install(ContentNegotiation) {
                gson {
                    setPrettyPrinting()
                }
            }
            defaultRequest {
                url("https://vocab-quiz-a098c.web.app")
            }
        }
    }

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return Gson()
    }

    @Provides
    @Singleton
    fun provideNetworkRequestable(
        client: HttpClient,
        gson: Gson,
        idTokenProvider: IdTokenProvider,
    ): NetworkRequestable {
        return KtorNetworkRequestable(client, gson, idTokenProvider)
    }

}