package com.mea.core_data.data.model

/**
 * Represents a word from the Oxford 3000 list.
 * This model is used for both flashcards and quizzes.
 */
data class Word(
    val id: String,
    val word: String,
    val translations: HashMap<String, List<String>>,
    val examples: List<Example>,
//    val partOfSpeech: String,
//    val level: String,
//    val isLearned: Boolean,
//    val pronunciation: String?,
//    val synonyms: List<String>,
//    val antonyms: List<String>,
//    val category: String?,
//    val notes: String?
)

data class Example(
    val sentence: String,
    val translations: HashMap<String, List<String>>
)