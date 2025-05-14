package com.mea.feature_flashcards.data.mapper

import com.mea.core_data.data.mapper.toDomain
import com.mea.feature_flashcards.data.model.FlashcardDto
import com.mea.feature_flashcards.domain.model.Flashcard

fun FlashcardDto.toDomain(): Flashcard {
    return Flashcard(
        id = id,
        word = word,
        translations = translations,
        examples = examples?.map { it.toDomain() },
    )
}