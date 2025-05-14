package com.mea.core_data.data.mapper

import com.mea.core_data.data.model.Example
import com.mea.core_data.data.model.Word
import com.mea.core_data.domain.ExampleDto
import com.mea.core_data.domain.WordDto
import com.mea.core_data.domain.WordTranslationDto

fun WordDto.toDomain(): Word {
    return Word(
        id = id,
        word = word,
        level = level,
        partOfSpeech = partOfSpeech,
        translations = HashMap(translations.mapValues { it.value.map { v -> v.toDomain() } })
    )
}

fun WordTranslationDto.toDomain(): com.mea.core_data.data.model.WordTranslation {
    return com.mea.core_data.data.model.WordTranslation(
        translation = translation,
        examples = examples?.map { it.toDomain() } ?: emptyList()
    )
}

fun ExampleDto.toDomain(): Example {
    return Example(
        sentence = sentence,
        translation = translation
    )
}