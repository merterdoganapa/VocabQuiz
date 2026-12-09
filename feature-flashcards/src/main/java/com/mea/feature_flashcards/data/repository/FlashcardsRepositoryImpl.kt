package com.mea.feature_flashcards.data.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mea.core_data.OfflineCache
import com.mea.core_data.cachedList
import com.mea.feature_flashcards.data.mapper.toDomain
import com.mea.feature_flashcards.data.model.FlashcardDto
import com.mea.feature_flashcards.data.source.FlashcardsRemoteDataSource
import com.mea.feature_flashcards.domain.model.Flashcard
import com.mea.feature_flashcards.domain.repository.FlashcardsRepository
import javax.inject.Inject

/** Each kind of set is remembered after a successful load, so practice still works without a connection. */
class FlashcardsRepositoryImpl @Inject constructor(
    private val flashcardsRemoteDataSource: FlashcardsRemoteDataSource,
    private val cache: OfflineCache,
    private val gson: Gson,
) : FlashcardsRepository {

    private val type = object : TypeToken<List<FlashcardDto>>() {}

    private suspend fun load(key: String, fetch: suspend () -> List<FlashcardDto>): List<Flashcard> =
        cache.cachedList(key, gson, type, fetch).map { it.toDomain() }

    override suspend fun getRandomFlashcards(userId: String, level: String?, category: String?, topic: String?): List<Flashcard> =
        load("flash_new_$userId") {
            flashcardsRemoteDataSource.getFlashcards(userId, level = level, category = category, topic = topic)
        }

    override suspend fun getReviewFlashcards(userId: String): List<Flashcard> =
        load("flash_review_$userId") { flashcardsRemoteDataSource.getFlashcards(userId, endpoint = "/api/get-review-words") }

    override suspend fun getHardFlashcards(userId: String): List<Flashcard> =
        load("flash_hard_$userId") { flashcardsRemoteDataSource.getFlashcards(userId, focus = "hard") }
}
