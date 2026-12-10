package com.example.data.remote

import com.example.data.remote.dto.AuthTokenResponse
import com.example.data.remote.dto.RefreshRequest
import com.example.data.remote.dto.SignupRequest
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

/** Supabase Auth: анонимный вход и обновление токена. Базовый адрес - SUPABASE_URL + "/". */
interface SupabaseAuthApi {
    @POST("auth/v1/signup")
    suspend fun signup(
        @Header("apikey") apiKey: String,
        @Body body: SignupRequest,
    ): AuthTokenResponse

    @POST("auth/v1/token")
    suspend fun refresh(
        @Header("apikey") apiKey: String,
        @Query("grant_type") grantType: String,
        @Body body: RefreshRequest,
    ): AuthTokenResponse
}
