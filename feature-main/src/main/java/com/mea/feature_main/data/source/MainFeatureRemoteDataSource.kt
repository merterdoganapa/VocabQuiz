package com.mea.feature_main.data.source

import com.mea.common_utils.data.Word
import javax.inject.Inject

class MainFeatureRemoteDataSource @Inject constructor() {
    suspend fun getWords(): List<Word>? {
        return listOf()
    }
}