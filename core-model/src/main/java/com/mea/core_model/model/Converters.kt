package com.mea.core_model.model

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mea.core_model.model.word.Translation

class TranslationListConverter {
    private val gson = Gson()
    private val type = object : TypeToken<List<Translation>>() {}.type

    @TypeConverter
    fun fromTranslationList(value: List<com.mea.core_model.model.word.Translation>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toTranslationList(value: String): List<com.mea.core_model.model.word.Translation> {
        return gson.fromJson(value, type)
    }
}

class ExampleListConverter {
    private val gson = Gson()
    private val type = object : TypeToken<List<com.mea.core_model.model.word.Example>>() {}.type

    @TypeConverter
    fun fromExampleList(value: List<com.mea.core_model.model.word.Example>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toExampleList(value: String): List<com.mea.core_model.model.word.Example> {
        return gson.fromJson(value, type)
    }
} 