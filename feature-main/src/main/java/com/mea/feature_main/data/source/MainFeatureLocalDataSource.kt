package com.mea.feature_main.data.source

import javax.inject.Inject

class MainFeatureLocalDataSource @Inject constructor() {
    suspend fun getWords(): List<String> {
        return listOf("Hello", "World")
    }
}