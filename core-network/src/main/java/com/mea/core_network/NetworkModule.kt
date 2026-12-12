package com.mea.core_network

import io.ktor.client.request.header
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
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
    fun provideHttpClient(@ApplicationContext context: Context): HttpClient {
        return HttpClient(Android) {
            install(ContentNegotiation) {
                gson {
                    setPrettyPrinting()
                }
            }
            defaultRequest {
                url("https://vocab-quiz-a098c.web.app")
                // Read per request, so a language change applies without a restart.
                header("X-Learner-Language", context.getString(R.string.content_language))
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