package com.mea.data_remote.dto

import com.google.gson.annotations.SerializedName

data class WordDto(
    @SerializedName("word") val word: String,
    @SerializedName("translations") val translations: List<TranslationDto>,
    @SerializedName("examples") val examples: List<ExampleDto>,
    @SerializedName("partOfSpeech") val partOfSpeech: String,
    @SerializedName("level") val level: String,
    @SerializedName("isLearned") val isLearned: Boolean,
    @SerializedName("lastReviewDate") val lastReviewDate: String?,
    @SerializedName("reviewCount") val reviewCount: Int,
    @SerializedName("pronunciation") val pronunciation: String?,
    @SerializedName("synonyms") val synonyms: List<String>,
    @SerializedName("antonyms") val antonyms: List<String>,
    @SerializedName("category") val category: String?,
    @SerializedName("notes") val notes: String?
)

data class TranslationDto(
    @SerializedName("languageCode") val languageCode: String,
    @SerializedName("text") val text: String,
    @SerializedName("notes") val notes: String?
)

data class ExampleDto(
    @SerializedName("languageCode") val languageCode: String,
    @SerializedName("sentence") val sentence: String,
    @SerializedName("englishTranslation") val englishTranslation: String
)