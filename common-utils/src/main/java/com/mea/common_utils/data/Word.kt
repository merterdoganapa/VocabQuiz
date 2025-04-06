package com.mea.common_utils.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

/**
 * Represents a word from the Oxford 3000 list.
 * This model is used for both flashcards and quizzes.
 */
@Entity(tableName = "words")
data class Word(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // The English word
    val word: String,

    // Translations in different languages
    @TypeConverters(TranslationListConverter::class)
    val translations: List<Translation> = emptyList(),

    // Example sentences in different languages
    @TypeConverters(ExampleListConverter::class)
    val examples: List<Example> = emptyList(),

    // Part of speech (noun, verb, adjective, etc.)
    val partOfSpeech: String,

    // Difficulty level (A1, A2, B1, B2, C1)
    val level: String,

    // Whether the word has been learned by the user
    var isLearned: Boolean = false,

    // Last review date for spaced repetition
    var lastReviewDate: Long? = null,

    // Number of times the word has been reviewed
    var reviewCount: Int = 0,

    // Pronunciation guide (IPA)
    val pronunciation: String? = null,

    // Synonyms of the word
    val synonyms: List<String> = emptyList(),

    // Antonyms of the word
    val antonyms: List<String> = emptyList(),

    // Category or topic the word belongs to
    val category: String? = null,

    // Notes or additional information about the word
    val notes: String? = null
)

/**
 * Represents a translation of a word in a specific language
 */
data class Translation(
    // Language code (e.g., "tr" for Turkish, "es" for Spanish)
    val languageCode: String,

    // The translation in the specified language
    val text: String,

    // Additional context or notes about this translation
    val notes: String? = null
)

/**
 * Represents an example sentence in a specific language
 */
data class Example(
    // Language code (e.g., "tr" for Turkish, "es" for Spanish)
    val languageCode: String,

    // The example sentence in the specified language
    val sentence: String,

    // Translation of the example sentence in English
    val englishTranslation: String? = null,

    // Additional context or notes about this example
    val notes: String? = null
)