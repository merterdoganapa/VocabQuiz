package com.mea.feature_quiz.data.repository

import com.mea.feature_flashcards.data.source.FlashcardsLocalDataSource
import com.mea.feature_flashcards.data.source.FlashcardsMockDataSource
import com.mea.feature_flashcards.data.source.FlashcardsRemoteDataSource
import com.mea.feature_flashcards.domain.repository.FlashcardsRepository
import com.mea.feature_flashcards.ui.adapter.Flashcard
import javax.inject.Inject

class FlashcardsRepositoryImpl @Inject constructor(
    private val flashcardsLocalDataSource: FlashcardsLocalDataSource,
    private val flashcardsRemoteDataSource: FlashcardsRemoteDataSource,
    private val flashcardsMockDataSource: FlashcardsMockDataSource
) : FlashcardsRepository {

    override suspend fun getRandomFlashcards(userId: String): List<Flashcard> {
        return flashcardsRemoteDataSource.getFlashcards(userId)
    }

    override suspend fun markWordsAsLearned(userId: String, wordIds: List<String>): List<String>? {
        return flashcardsRemoteDataSource.markWordsAsLearned(userId, wordIds)
    }

}