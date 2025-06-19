package com.mea.feature_main.domain.usecase

import com.mea.feature_main.data.model.UpdateUserActivityResponse
import com.mea.feature_main.domain.repository.MainFeatureRepository
import javax.inject.Inject

class UpdateUserActivityUseCase @Inject constructor(
    private val mainFeatureRepository: MainFeatureRepository
) {
    suspend operator fun invoke(userId: String, loginDate: String): UpdateUserActivityResponse? {
        return mainFeatureRepository.updateUserLoginActivity(userId, loginDate)
    }
}