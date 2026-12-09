package com.mea.feature_flashcards.data.repository

import com.mea.feature_flashcards.data.mapper.toDomain
import com.mea.feature_flashcards.data.source.FlashcardsRemoteDataSource
import com.mea.feature_flashcards.domain.model.Flashcard
import com.mea.feature_flashcards.domain.repository.FlashcardsRepository
import javax.inject.Inject

class FlashcardsRepositoryImpl @Inject constructor(
    private val flashcardsRemoteDataSource: FlashcardsRemoteDataSource
) : FlashcardsRepository {

    override suspend fun getRandomFlashcards(userId: String, level: String?, category: String?): List<Flashcard> {
        return flashcardsRemoteDataSource.getFlashcards(userId, level = level, category = category).map {
            it.toDomain()
        }
    }

    override suspend fun getReviewFlashcards(userId: String): List<Flashcard> {
        return flashcardsRemoteDataSource.getFlashcards(userId, endpoint = "/api/get-review-words").map {
            it.toDomain()
        }
    }

    override suspend fun getHardFlashcards(userId: String): List<Flashcard> {
        return flashcardsRemoteDataSource.getFlashcards(userId, focus = "hard").map {
            it.toDomain()
        }
    }
}
