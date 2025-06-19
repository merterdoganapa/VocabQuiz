package com.mea.core_data.domain

import com.google.gson.annotations.SerializedName

data class WordDto(
    @SerializedName("id") val id: String,
    @SerializedName("word") val word: String,
    @SerializedName("translations") val translations: HashMap<String, List<WordTranslationDto>>,
    @SerializedName("partOfSpeech") val partOfSpeech: String,
    @SerializedName("level") val level: String
)

data class WordTranslationDto(
    @SerializedName("translation") val translation: String,
    @SerializedName("examples") val examples: List<ExampleDto>?
)

data class ExampleDto(
    @SerializedName("sentence") val sentence: String,
    @SerializedName("translation") val translation: String
)