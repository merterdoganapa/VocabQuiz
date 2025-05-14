package com.mea.feature_main.data.source

import com.mea.core_data.data.model.Word
import javax.inject.Inject

class MainFeatureLocalDataSource @Inject constructor() {
    suspend fun getWords(): List<Word>? {
        return listOf()
    }
}