package com.example.data.repository

import com.example.data.mapper.toDomainOrNull
import com.example.data.remote.ComfortMapApi
import com.example.data.remote.safeCall
import com.example.domain.model.DomainResult
import com.example.domain.model.GeoPoint
import com.example.domain.model.Point
import com.example.domain.model.SearchRadius
import com.example.domain.repository.PointRepository

class PointRepositoryImpl(
    private val api: ComfortMapApi,
) : PointRepository {
    override suspend fun nearby(
        location: GeoPoint,
        radius: SearchRadius,
    ): DomainResult<List<Point>> =
        safeCall {
            api
                .points(lat = location.lat, lng = location.lng, radius = radius.meters)
                .data
                .mapNotNull { it.toDomainOrNull() }
        }
}
