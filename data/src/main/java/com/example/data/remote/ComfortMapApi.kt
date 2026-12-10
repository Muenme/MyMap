package com.example.data.remote

import com.example.data.remote.dto.ParseRequest
import com.example.data.remote.dto.ParseResponse
import com.example.data.remote.dto.PointsResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/** API функции `api`. Базовый адрес задается в DI и заканчивается на `/functions/v1/api/`. */
interface ComfortMapApi {
    @GET("v1/points")
    suspend fun points(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double,
        @Query("radius") radius: Int,
    ): PointsResponse

    @POST("v1/search/parse")
    suspend fun parse(
        @Body body: ParseRequest,
    ): ParseResponse
}
