package com.mea.feature_main.domain.repository

import com.mea.core_data.data.model.Word
import com.mea.feature_main.domain.model.Stats
import com.mea.feature_main.data.model.UpdateUserActivityResponse

interface MainFeatureRepository {
    suspend fun getMyWords(userId: String): List<Word>?
    suspend fun updateUserLoginActivity(
        userId: String,
        loginDate: String
    ): UpdateUserActivityResponse?

    suspend fun getRecommendedWords(userId: String): List<Word>?

    suspend fun getStats(userId: String, localDate: String): Stats?
}
