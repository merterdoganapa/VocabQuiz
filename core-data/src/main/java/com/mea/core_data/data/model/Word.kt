package com.mea.core_data.data.model

/**
 * Represents a word from the Oxford 3000 list.
 * This model is used for both flashcards and quizzes.
 */
data class Word(
    val id: String,
    val word: String,
    val level: String,
    val partOfSpeech: String,
    val translations: HashMap<String, List<WordTranslation>>,
)

data class WordTranslation(
    val translation: String,
    val examples: List<Example>
)

data class Example(
    val sentence: String,
    val translation: String
)

/** The server sends meanings in one language, the learner's; these are its entries. */
fun <T> Map<String, List<T>>.learnerEntries(): List<T> = values.firstOrNull { it.isNotEmpty() }.orEmpty()

/** Code of the language the meanings are in. */
fun <T> Map<String, List<T>>.learnerLanguage(): String = entries.firstOrNull { it.value.isNotEmpty() }?.key ?: "tr"

/** First translation, or an empty string when none exists. */
fun Word.primaryTranslation(): String = translations.learnerEntries().firstOrNull()?.translation.orEmpty()

/** First example sentence that exists, if any. */
fun Word.firstExample(): Example? = translations.learnerEntries().firstNotNullOfOrNull { it.examples.firstOrNull() }
