package com.example.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PointsResponse(
    val data: List<PointDto>,
    @SerializedName("next_cursor") val nextCursor: String?,
)

data class PointDto(
    val id: String,
    val type: String,
    val name: String?,
    val lat: Double,
    val lng: Double,
    @SerializedName("distance_m") val distanceM: Double,
    @SerializedName("last_verified_at") val lastVerifiedAt: String?,
    @SerializedName("attributes") val attributes: List<String>? = null,
    val source: String? = null,
)
