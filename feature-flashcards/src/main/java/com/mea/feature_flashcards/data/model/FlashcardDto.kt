package com.mea.feature_flashcards.data.model

import com.mea.core_data.domain.ExampleDto

data class FlashcardDto(
    val id: String,
    val word: String,
    val translations: HashMap<String, List<String>>,
    val examples: List<ExampleDto>?,
    val partOfSpeech: String?,
    val level: String?
)