package com.mea.feature_flashcards.domain.model

import com.mea.core_data.data.model.Example

data class Flashcard(
    val id: String,
    val word: String,
    val translations: HashMap<String, List<String>>,
    val examples: List<Example>?,
)