package com.mea.feature_flashcards.domain.model

import com.mea.core_data.data.model.WordTranslation

data class Flashcard(
    val id: String,
    val word: String,
    val translations: HashMap<String, List<WordTranslation>>,
    val partOfSpeech: String = "",
    val level: String = "",
)
