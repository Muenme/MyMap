package com.example.data.remote

import com.example.domain.model.GeoPoint
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

/** Overpass API (OSM). Базовый адрес задается в NetworkModule. Без Bearer-токена. */
interface OverpassApi {
    @FormUrlEncoded
    @POST("api/interpreter")
    suspend fun query(@Field("data") query: String): OverpassResponse
}

/** Запрос узлов OSM нужных типов в радиусе [radiusM] от [location]. */
//fun overpassQuery(location: GeoPoint, radiusM: Int): String = """
//    [out:json][timeout:15];
//    node(around:$radiusM,${location.lat},${location.lng})["amenity"~"toilets|bench|waste_basket|drinking_water"];
//    out body;
//""".trimIndent()
fun overpassQuery(location: GeoPoint, radiusM: Int): String = """
    [out:json][timeout:10];
    node(around:$radiusM,${location.lat},${location.lng})["amenity"~"toilets|bench|waste_basket|drinking_water"];
    out body;
""".trimIndent()

data class OverpassResponse(
    val elements: List<OverpassElement>?,
    val remark: String?,
    val error: String? = null,
)

/** Overpass ответил HTTP 200, но вместо данных вернул текст ошибки (например, бан). */
class OverpassRejectedException(message: String) : Exception(message)

data class OverpassElement(
    val type: String?,
    val id: Long?,
    val lat: Double?,
    val lon: Double?,
    val tags: Map<String, String>?,
)