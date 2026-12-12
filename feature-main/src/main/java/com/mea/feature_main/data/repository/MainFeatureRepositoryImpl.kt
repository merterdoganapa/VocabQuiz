package com.mea.feature_main.data.repository

import com.mea.core_data.data.model.Word
import com.mea.feature_main.data.model.UpdateUserActivityResponse
import com.mea.feature_main.domain.model.Stats
import com.mea.feature_main.domain.model.toDomain
import com.mea.feature_main.data.source.MainFeatureRemoteDataSource
import com.mea.feature_main.domain.repository.MainFeatureRepository
import javax.inject.Inject

class MainFeatureRepositoryImpl @Inject constructor(
    private val mainFeatureRemoteDataSource: MainFeatureRemoteDataSource
) : MainFeatureRepository {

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

    override suspend fun deleteAccount(): Boolean = mainFeatureRemoteDataSource.deleteAccount()

    override suspend fun getStats(userId: String, localDate: String): Stats? {
        return mainFeatureRemoteDataSource.getStats(userId, localDate)?.toDomain()
    }
}
