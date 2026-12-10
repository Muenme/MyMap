package com.example.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ErrorEnvelope(
    val error: ErrorBody?,
)

data class ErrorBody(
    val code: String?,
    val message: String?,
    @SerializedName("request_id") val requestId: String?,
)
