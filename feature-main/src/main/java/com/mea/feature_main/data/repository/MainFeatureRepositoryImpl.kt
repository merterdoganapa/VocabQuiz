package com.mea.feature_main.data.repository

import com.mea.core_data.model.word.Word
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
        mainFeatureRemoteDataSource.saveWords()
        return mainFeatureRemoteDataSource.getWords()
    }

}