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