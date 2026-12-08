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

private const val DEFAULT_LANGUAGE = "tr"

/** First translation for [language], or an empty string when none exists. */
fun Word.primaryTranslation(language: String = DEFAULT_LANGUAGE): String =
    translations[language]?.firstOrNull()?.translation.orEmpty()

/** First example sentence that exists for [language], if any. */
fun Word.firstExample(language: String = DEFAULT_LANGUAGE): Example? =
    translations[language]?.firstNotNullOfOrNull { it.examples.firstOrNull() }
