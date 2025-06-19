package com.mea.feature_main.data.model

import com.mea.core_data.domain.WordDto
import com.mea.core_network.Response

class RecommendedWordsApiResponse : Response<RecommendedWords>()

data class RecommendedWords(
    val recommended: List<WordDto>
)
