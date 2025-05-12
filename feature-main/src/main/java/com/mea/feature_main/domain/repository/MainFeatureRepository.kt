package com.mea.feature_main.domain.repository

import com.mea.core_data.model.word.Word
import com.mea.feature_main.data.model.UpdateUserActivityResponse

interface MainFeatureRepository {
    suspend fun getWords(): List<Word>?
    suspend fun updateUserLoginActivity(
        userId: String,
        loginDate: String
    ): UpdateUserActivityResponse?
}


