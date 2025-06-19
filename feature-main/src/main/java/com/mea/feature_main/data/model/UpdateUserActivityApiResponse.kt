package com.mea.feature_main.data.model

import com.mea.core_network.Response

class UpdateUserActivityApiResponse : Response<UpdateUserActivityResponse>()

data class UpdateUserActivityResponse(
    val streak: Int,
    val lastLogin: String,
    val weekActivity: List<Boolean>
)