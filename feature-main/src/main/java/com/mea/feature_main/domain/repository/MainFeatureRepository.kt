package com.mea.feature_main.domain.repository

interface MainFeatureRepository {
    suspend fun getWords(): List<String>
}


