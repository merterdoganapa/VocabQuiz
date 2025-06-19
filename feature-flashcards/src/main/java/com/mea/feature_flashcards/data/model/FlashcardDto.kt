package com.mea.feature_flashcards.data.model

import com.mea.core_data.domain.WordTranslationDto

data class FlashcardDto(
    val id: String,
    val word: String,
    val partOfSpeech: String?,
    val level: String?,
    val translations: HashMap<String, List<WordTranslationDto>>
)