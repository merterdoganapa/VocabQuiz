package com.mea.feature_flashcards.data.mapper

import com.mea.feature_flashcards.data.model.FlashcardDto
import com.mea.feature_flashcards.domain.model.Flashcard


fun FlashcardDto.toDomain(): Flashcard {
    return Flashcard(
        id = id,
        word = word,
        translations = translations,
        exampleSentence = example
    )
}

fun Flashcard.toDto(): FlashcardDto {
    return FlashcardDto(
        id = "",
        word = word,
        translations = translations,
        example = exampleSentence,
        partOfSpeech = null,
        level = null
    )
}