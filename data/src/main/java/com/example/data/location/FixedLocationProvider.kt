package com.example.data.location

import com.example.domain.model.DomainResult
import com.example.domain.model.GeoPoint
import com.example.domain.repository.LocationProvider

/**
 * Временная реализация до шага с GPS. Возвращает фиксированную точку.
 * Координаты поставь рядом с одной из 5 тестовых точек из таблицы points.
 */
class FixedLocationProvider : LocationProvider {
    override suspend fun currentLocation(): DomainResult<GeoPoint> =
        DomainResult.Success(GeoPoint(lat = 55.7558, lng = 37.6173))
}