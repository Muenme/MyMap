package com.example.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ParseRequest(
    val text: String,
    val profile: String = "DEFAULT",
)

/** Плоский ответ без обертки data. */
data class ParseResponse(
    val intent: String?,
    val type: String?,
    val attributes: List<String>?,
    @SerializedName("radius_m") val radiusM: Int?,
    val profile: String?,
    val source: String?,
    val fallback: Boolean?,
    @SerializedName("llm_limited") val llmLimited: Boolean?,
)
