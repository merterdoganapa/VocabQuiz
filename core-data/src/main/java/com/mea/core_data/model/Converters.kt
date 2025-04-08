package com.mea.core_data.model

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mea.core_data.model.word.Example
import com.mea.core_data.model.word.Translation

class TranslationListConverter {
    private val gson = Gson()
    private val type = object : TypeToken<List<Translation>>() {}.type

    @TypeConverter
    fun fromTranslationList(value: List<Translation>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toTranslationList(value: String): List<Translation> {
        return gson.fromJson(value, type)
    }
}

class ExampleListConverter {
    private val gson = Gson()
    private val type = object : TypeToken<List<Example>>() {}.type

    @TypeConverter
    fun fromExampleList(value: List<Example>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toExampleList(value: String): List<Example> {
        return gson.fromJson(value, type)
    }
} 