package com.mea.data_local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey val word: String,
    val partOfSpeech: String,
    val level: String,
    val isLearned: Boolean,
    val lastReviewDate: String?,
    val reviewCount: Int,
    val pronunciation: String?,
    val synonyms: String, // serialize as comma-separated or JSON
    val antonyms: String,
    val category: String?,
    val notes: String?
)

// translations and examples can be stored in separate tables (1-to-many relation)
@Entity(tableName = "translations")
data class TranslationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val word: String,
    val languageCode: String,
    val text: String,
    val notes: String?
)

@Entity(tableName = "examples")
data class ExampleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val word: String,
    val languageCode: String,
    val sentence: String,
    val englishTranslation: String
)