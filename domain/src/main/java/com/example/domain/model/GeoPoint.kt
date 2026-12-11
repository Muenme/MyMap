package com.example.domain.model

import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

private const val EARTH_RADIUS_M = 6_371_000.0

/** Координаты в градусах WGS84. */
data class GeoPoint(
    val lat: Double,
    val lng: Double,
) {
    /** Расстояние по большому кругу в метрах (формула haversine). */
    fun distanceTo(other: GeoPoint): Double {
        val dLat = (other.lat - lat).toRadians()
        val dLng = (other.lng - lng).toRadians()
        val a =
            sin(dLat / 2).pow(2) +
                cos(lat.toRadians()) * cos(other.lat.toRadians()) * sin(dLng / 2).pow(2)
        return 2 * EARTH_RADIUS_M * asin(sqrt(a))
    }

    private fun Double.toRadians(): Double = this * PI / 180.0
}
