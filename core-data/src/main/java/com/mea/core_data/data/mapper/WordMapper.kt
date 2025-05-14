package com.mea.core_data.data.mapper

import com.mea.core_data.data.model.Example
import com.mea.core_data.data.model.Word
import com.mea.core_data.domain.ExampleDto
import com.mea.core_data.domain.WordDto

fun WordDto.toDomain(): Word {
    return Word(
        id = id,
        word = word,
        translations = translations,
        examples = examples.map { it.toDomain() },
    )
}


fun ExampleDto.toDomain(): Example {
    return Example(
        sentence = sentence,
        translations = translations
    )
}