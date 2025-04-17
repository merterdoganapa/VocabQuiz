package com.mea.core_network

import com.google.gson.annotations.SerializedName

open class Response<T>(
    @SerializedName("status")
    val status: Int = 200,
    @SerializedName("message")
    val message: String = "",
    @SerializedName("data")
    val data: T? = null
)