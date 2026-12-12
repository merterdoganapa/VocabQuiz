package com.mea.feature_main.data.repository

import com.mea.core_data.data.model.Word
import com.mea.feature_main.domain.model.Stats
import com.mea.feature_main.domain.model.toDomain
import com.mea.feature_main.data.source.MainFeatureRemoteDataSource
import com.mea.feature_main.domain.repository.MainFeatureRepository
import javax.inject.Inject

class MainFeatureRepositoryImpl @Inject constructor(
    private val mainFeatureRemoteDataSource: MainFeatureRemoteDataSource,
    private val statsCache: StatsCache,
) : MainFeatureRepository {

    override suspend fun getMyWords(userId: String): List<Word> {
        return mainFeatureRemoteDataSource.getMyWords(userId)
    }

    override suspend fun deleteAccount(): Boolean = mainFeatureRemoteDataSource.deleteAccount()

    override suspend fun getStats(userId: String, localDate: String): Stats? =
        statsCache.get(userId, localDate) { mainFeatureRemoteDataSource.getStats(userId, localDate)?.toDomain() }
}
