package com.mea.feature_main.domain.usecase

import com.mea.core_data.data.model.Word
import com.mea.feature_main.domain.repository.MainFeatureRepository
import javax.inject.Inject

class GetRecommendedWordsUseCase @Inject constructor(
    private val mainFeatureRepository: MainFeatureRepository
) {
    suspend operator fun invoke(userId: String): List<Word>? {
        return mainFeatureRepository.getRecommendedWords(userId)
    }
}