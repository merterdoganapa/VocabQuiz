package com.mea.feature_main.domain.usecase

import com.mea.feature_main.domain.model.Stats
import com.mea.feature_main.domain.repository.MainFeatureRepository
import javax.inject.Inject

class GetStatsUseCase @Inject constructor(
    private val repository: MainFeatureRepository
) {
    /** [localDate] is the device's yyyy-MM-dd so the server buckets days in the user's timezone. */
    suspend operator fun invoke(userId: String, localDate: String): Stats? =
        repository.getStats(userId, localDate)
}
