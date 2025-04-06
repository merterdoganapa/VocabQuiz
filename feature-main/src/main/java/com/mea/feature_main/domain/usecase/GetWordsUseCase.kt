package com.mea.feature_main.domain.usecase

import com.mea.core_model.model.word.Word
import com.mea.feature_main.domain.repository.MainFeatureRepository
import javax.inject.Inject

class GetWordsUseCase @Inject constructor(
    private val mainFeatureRepository: MainFeatureRepository
) {
    suspend operator fun invoke(): List<com.mea.core_model.model.word.Word>? {
        return mainFeatureRepository.getWords()
    }
}