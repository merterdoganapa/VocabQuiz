package com.mea.core_model.model.word

/**
 * Represents a word from the Oxford 3000 list.
 * This model is used for both flashcards and quizzes.
 */
data class Word(
    val word: String,
    val translations: List<Translation>,
    val examples: List<Example>,
    val partOfSpeech: String,
    val level: String,
    val isLearned: Boolean,
    val lastReviewDate: String?,
    val reviewCount: Int,
    val pronunciation: String?,
    val synonyms: List<String>,
    val antonyms: List<String>,
    val category: String?,
    val notes: String?
)

data class Translation(
    val languageCode: String,
    val text: String,
    val notes: String? = null
)

data class Example(
    val languageCode: String,
    val sentence: String,
    val englishTranslation: String
)