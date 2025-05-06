package com.mea.feature_flashcards.data.model

data class FlashcardDto(
    val id: String,
    val word: String,
    val translations: HashMap<String, List<String>>,
    val example: String?,
    val partOfSpeech: String?,
    val level: String?
)