package com.example.domain.model

/** Объект на карте или в списке. */
data class Point(
    val id: String,
    val type: PointType,
    val name: String,
    val location: GeoPoint,
    val distanceMeters: Int,
    /** Дата последней проверки в формате ISO-8601 из ответа сервера. */
    val lastVerifiedAt: String?,
    val source: PointSource = PointSource.SERVER,
)