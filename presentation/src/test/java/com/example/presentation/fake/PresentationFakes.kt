package com.example.presentation.fake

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

fun nearbyOk(
    points: List<Point>,
    fromCache: Boolean = false,
): DomainResult<NearbyPoints> = DomainResult.Success(NearbyPoints(points, isFromCache = fromCache))

fun parsed(type: PointType?): ParsedSearch =
    ParsedSearch(
        type = type,
        attributes = emptySet(),
        radius = SearchRadius(SearchRadius.DEFAULT),
        isFallback = false,
        isLlmLimited = false,
    )

class FakeLocationProvider(
    var result: DomainResult<GeoPoint>,
) : LocationProvider {
    var calls = 0

    override suspend fun currentLocation(): DomainResult<GeoPoint> {
        calls++
        return result
    }
}

class FakePointRepository(
    var result: DomainResult<NearbyPoints>,
) : PointRepository {
    var calls = 0

    override suspend fun nearby(
        location: GeoPoint,
        radius: SearchRadius,
    ): DomainResult<NearbyPoints> {
        calls++
        return result
    }
}

class FakeSearchRepository(
    var result: DomainResult<ParsedSearch>,
) : SearchRepository {
    var calls = 0

    override suspend fun parse(text: SearchText): DomainResult<ParsedSearch> {
        calls++
        return result
    }
}
