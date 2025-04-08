package com.mea.feature_main.data.source

import com.mea.core_model.model.word.Word
import javax.inject.Inject

class MainFeatureRemoteDataSource @Inject constructor() {
    suspend fun getWords(): List<Word>? {
        return listOf()
    }
}