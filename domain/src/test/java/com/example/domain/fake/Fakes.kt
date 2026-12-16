package com.example.domain.fake

import com.example.domain.model.DomainError
import com.example.domain.model.DomainResult
import com.example.domain.model.GeoPoint
import com.example.domain.model.NearbyPoints
import com.example.domain.model.ParsedSearch
import com.example.domain.model.Point
import com.example.domain.model.PointAttribute
import com.example.domain.model.PointType
import com.example.domain.model.SearchRadius
import com.example.domain.model.SearchText
import com.example.domain.repository.LocationProvider
import com.example.domain.repository.PointRepository
import com.example.domain.repository.SearchRepository
import kotlinx.coroutines.runBlocking

/** Запускает suspend-блок в тесте. */
fun runBlockingTest(block: suspend () -> Unit) = runBlocking { block() }

class FakeSearchRepository(
    var result: DomainResult<ParsedSearch>,
) : SearchRepository {
    var calls = 0
    var lastText: SearchText? = null

    override suspend fun parse(text: SearchText): DomainResult<ParsedSearch> {
        calls++
        lastText = text
        return result
    }
}

class FakePointRepository(
    var result: DomainResult<NearbyPoints>,
) : PointRepository {
    var calls = 0
    var lastLocation: GeoPoint? = null
    var lastRadius: SearchRadius? = null

    override suspend fun nearby(
        location: GeoPoint,
        radius: SearchRadius,
    ): DomainResult<NearbyPoints> {
        calls++
        lastLocation = location
        lastRadius = radius
        return result
    }
}

class FakeLocationProvider(
    var result: DomainResult<GeoPoint>,
) : LocationProvider {
    var calls = 0

    override suspend fun currentLocation(): DomainResult<GeoPoint> {
        calls++
        return result
    }
}

val testLocation = GeoPoint(lat = 55.75, lng = 37.61)

fun nearbyOk(points: List<Point>): DomainResult<NearbyPoints> = DomainResult.Success(NearbyPoints(points, isFromCache = false))

fun point(
    id: String,
    type: PointType,
    distance: Int,
    attributes: Set<PointAttribute> = emptySet(),
) = Point(
    id = id,
    type = type,
    name = "Точка $id",
    location = testLocation,
    distanceMeters = distance,
    lastVerifiedAt = null,
    attributes = attributes,
)

fun parsed(
    type: PointType?,
    radius: SearchRadius = SearchRadius(SearchRadius.DEFAULT),
    fallback: Boolean = false,
    attributes: Set<PointAttribute> = emptySet(),
) = ParsedSearch(
    type = type,
    attributes = attributes,
    radius = radius,
    isFallback = fallback,
    isLlmLimited = false,
)

fun <T> DomainResult<T>.requireSuccess(): T =
    when (this) {
        is DomainResult.Success -> this.data
        is DomainResult.Failure -> throw AssertionError("Ожидался Success, пришел Failure: ${this.error}")
    }

fun <T> DomainResult<T>.requireFailure(): DomainError =
    when (this) {
        is DomainResult.Failure -> this.error
        is DomainResult.Success -> throw AssertionError("Ожидался Failure, пришел Success")
    }
