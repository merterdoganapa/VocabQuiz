package com.mea.feature_flashcards.domain.model

data class Flashcard(
    val id: String,
    val word: String,
    val translations: HashMap<String, List<String>>,
    val exampleSentence: String?,
)