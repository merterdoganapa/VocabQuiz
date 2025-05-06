package com.mea.feature_flashcards.data.repository

import com.mea.feature_flashcards.data.mapper.toDomain
import com.mea.feature_flashcards.data.source.FlashcardsLocalDataSource
import com.mea.feature_flashcards.data.source.FlashcardsMockDataSource
import com.mea.feature_flashcards.data.source.FlashcardsRemoteDataSource
import com.mea.feature_flashcards.domain.model.Flashcard
import com.mea.feature_flashcards.domain.repository.FlashcardsRepository
import javax.inject.Inject

class FlashcardsRepositoryImpl @Inject constructor(
    private val flashcardsLocalDataSource: FlashcardsLocalDataSource,
    private val flashcardsRemoteDataSource: FlashcardsRemoteDataSource,
    private val flashcardsMockDataSource: FlashcardsMockDataSource
) : FlashcardsRepository {

    override suspend fun getRandomFlashcards(userId: String): List<Flashcard> {
        return flashcardsRemoteDataSource.getFlashcards(userId).map {
            it.toDomain()
        }
    }

    override suspend fun markWordsAsLearned(userId: String, wordIds: List<String>): List<String>? {
        return flashcardsRemoteDataSource.markWordsAsLearned(userId, wordIds)
    }

}