package com.example.domain.fake

import com.example.domain.model.DomainResult
import com.example.domain.model.GeoPoint
import com.example.domain.model.NearbyPoints
import com.example.domain.model.ParsedSearch
import com.example.domain.model.Point
import com.example.domain.model.PointType
import com.example.domain.model.SearchRadius
import com.example.domain.model.SearchText
import com.example.domain.repository.LocationProvider
import com.example.domain.repository.PointRepository
import com.example.domain.repository.SearchRepository

class FakeSearchRepository(
    var result: DomainResult<ParsedSearch>,
) : SearchRepository {
    var calls = 0

    override suspend fun parse(text: SearchText): DomainResult<ParsedSearch> {
        calls++
        return result
    }
}

class FakePointRepository(
    var result: DomainResult<NearbyPoints>,
) : PointRepository {
    var lastRadius: SearchRadius? = null

    override suspend fun nearby(
        location: GeoPoint,
        radius: SearchRadius,
    ): DomainResult<NearbyPoints> {
        lastRadius = radius
        return result
    }
}

fun nearbyOk(points: List<Point>): DomainResult<NearbyPoints> = DomainResult.Success(NearbyPoints(points, isFromCache = false))

class FakeLocationProvider(
    var result: DomainResult<GeoPoint>,
) : LocationProvider {
    override suspend fun currentLocation(): DomainResult<GeoPoint> = result
}

val testLocation = GeoPoint(lat = 55.75, lng = 37.61)

fun point(
    id: String,
    type: PointType,
    distance: Int,
) = Point(
    id = id,
    type = type,
    name = "Точка $id",
    location = testLocation,
    distanceMeters = distance,
    lastVerifiedAt = null,
)

fun parsed(
    type: PointType?,
    radius: SearchRadius = SearchRadius(SearchRadius.DEFAULT),
    fallback: Boolean = false,
) = ParsedSearch(
    type = type,
    attributes = emptySet(),
    radius = radius,
    isFallback = fallback,
    isLlmLimited = false,
)
