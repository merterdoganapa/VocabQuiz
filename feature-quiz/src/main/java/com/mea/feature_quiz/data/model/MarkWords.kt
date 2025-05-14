package com.mea.feature_quiz.data.model

import com.mea.core_network.Response

class MarkWordsAsLearnedApiResponse : Response<MarkWordsAsLearnedResponse>()

data class MarkWordsAsLearnedResponse(
    val wordIds: List<String>
)