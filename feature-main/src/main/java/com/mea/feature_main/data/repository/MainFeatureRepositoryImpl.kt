package com.mea.feature_main.data.repository

import com.mea.core_data.data.model.Word
import com.mea.feature_main.data.model.UpdateUserActivityResponse
import com.mea.feature_main.data.source.MainFeatureLocalDataSource
import com.mea.feature_main.data.source.MainFeatureMockDataSource
import com.mea.feature_main.data.source.MainFeatureRemoteDataSource
import com.mea.feature_main.domain.repository.MainFeatureRepository
import javax.inject.Inject

class MainFeatureRepositoryImpl @Inject constructor(
    private val mainFeatureLocalDataSource: MainFeatureLocalDataSource,
    private val mainFeatureRemoteDataSource: MainFeatureRemoteDataSource,
    private val mainFeatureMockDataSource: MainFeatureMockDataSource
) : MainFeatureRepository {

    override suspend fun getWords(): List<Word> {
        return mainFeatureRemoteDataSource.getWords()
    }

    override suspend fun getMyWords(userId: String): List<Word> {
        return mainFeatureRemoteDataSource.getMyWords(userId)
    }

    override suspend fun updateUserLoginActivity(
        userId: String,
        loginDate: String
    ): UpdateUserActivityResponse? {
        return mainFeatureRemoteDataSource.updateUserActivity(
            userId = userId,
            loginDate = loginDate
        )
    }

    override suspend fun getRecommendedWords(userId: String): List<Word>? {
        return mainFeatureRemoteDataSource.getRecommendedWords(userId)
    }
}