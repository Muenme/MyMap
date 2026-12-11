package com.example.domain.repository

import com.example.domain.model.DomainResult
import com.example.domain.model.GeoPoint
import com.example.domain.model.NearbyPoints
import com.example.domain.model.SearchRadius

/** Точки рядом с координатами. Реализация ходит на `GET /v1/points`. */
interface PointRepository {
    /** Сервер не фильтрует по типу, фильтрация делается в use case. */
    suspend fun nearby(
        location: GeoPoint,
        radius: SearchRadius,
    ): DomainResult<NearbyPoints>
}
