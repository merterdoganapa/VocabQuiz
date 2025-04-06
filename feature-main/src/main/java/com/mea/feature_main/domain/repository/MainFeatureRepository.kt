package com.mea.feature_main.domain.repository

import com.mea.common_utils.data.Word

interface MainFeatureRepository {
    suspend fun getWords(): List<Word>?
}


