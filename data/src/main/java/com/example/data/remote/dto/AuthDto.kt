package com.example.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SignupRequest(
    val data: SignupData,
)

data class SignupData(
    @SerializedName("device_id") val deviceId: String,
)

data class RefreshRequest(
    @SerializedName("refresh_token") val refreshToken: String,
)

data class AuthTokenResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    @SerializedName("expires_in") val expiresIn: Long,
)
