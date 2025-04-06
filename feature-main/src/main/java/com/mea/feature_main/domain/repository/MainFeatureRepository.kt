package com.mea.feature_main.domain.repository

import com.mea.core_model.model.word.Word

interface MainFeatureRepository {
    suspend fun getWords(): List<com.mea.core_model.model.word.Word>?
}


