package com.mea.feature_quiz.data.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mea.core_data.OfflineCache
import com.mea.core_data.cachedList
import com.mea.core_data.data.mapper.toDomain
import com.mea.core_data.data.model.Word
import com.mea.core_data.domain.WordDto
import com.mea.core_network.HttpMethod
import com.mea.core_network.NetworkRequestable
import com.mea.core_network.Response
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject

/** The words the user already knows; the match game pairs those, so it works as a light review. */
fun interface MatchWordsRepository {
    suspend fun knownWords(userId: String): List<Word>
}

internal class MatchWordsApiResponse : Response<MatchWordsData>()

internal data class MatchWordsData(val words: List<WordDto>? = null)

internal class MatchWordsRepositoryImpl @Inject constructor(
    private val network: NetworkRequestable,
    private val cache: OfflineCache,
    private val gson: Gson,
) : MatchWordsRepository {
    override suspend fun knownWords(userId: String): List<Word> =
        cache.cachedList("match_words_$userId", gson, object : TypeToken<List<WordDto>>() {}) {
            network.request(
                endpoint = "/api/get-my-words",
                method = HttpMethod.POST,
                body = mapOf("userId" to userId),
                responseType = object : TypeToken<MatchWordsApiResponse>() {},
            ).data?.words.orEmpty()
        }.map { it.toDomain() }
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class MatchWordsModule {
    @Binds
    abstract fun bind(impl: MatchWordsRepositoryImpl): MatchWordsRepository
}
