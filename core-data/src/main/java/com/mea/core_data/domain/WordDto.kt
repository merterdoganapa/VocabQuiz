package com.mea.core_data.domain

import com.google.gson.annotations.SerializedName

data class WordDto(
    @SerializedName("id") val id: String,
    @SerializedName("word") val word: String,
    @SerializedName("translations") val translations: HashMap<String, List<String>>,
    @SerializedName("examples") val examples: List<ExampleDto>,
    @SerializedName("partOfSpeech") val partOfSpeech: String,
    @SerializedName("level") val level: String
)

data class TranslationDto(
    @SerializedName("text") val text: String,
    @SerializedName("notes") val notes: String?
)

data class ExampleDto(
    @SerializedName("sentence") val sentence: String,
    @SerializedName("translations") val translations: HashMap<String, List<String>>
)