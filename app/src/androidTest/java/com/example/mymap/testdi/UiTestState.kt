package com.example.mymap.testdi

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

/**
 * Ответы фейков для UI-тестов. Тест задает нужный ответ до запуска экрана.
 * [reset] вызывается в @Before, чтобы тесты не влияли друг на друга.
 */
object UiTestState {
    val defaultLocation = GeoPoint(lat = 55.75, lng = 37.61)

    var locationResult: DomainResult<GeoPoint> = DomainResult.Success(defaultLocation)
    var nearbyResult: DomainResult<NearbyPoints> = emptyNearby()
    var parseResult: DomainResult<ParsedSearch> = DomainResult.Success(defaultParsed())

    fun reset() {
        locationResult = DomainResult.Success(defaultLocation)
        nearbyResult = emptyNearby()
        parseResult = DomainResult.Success(defaultParsed())
    }

    private fun emptyNearby() = DomainResult.Success(NearbyPoints(emptyList(), isFromCache = false))

    private fun defaultParsed() =
        ParsedSearch(
            type = PointType.TOILET,
            attributes = emptySet(),
            radius = SearchRadius(SearchRadius.DEFAULT),
            isFallback = false,
            isLlmLimited = false,
        )
}

/** Точка для фейкового ответа. Фейк отдает список как есть, PointMerger его не запускает. */
fun uiPoint(
    id: String,
    type: PointType,
    distance: Int,
): Point =
    Point(
        id = id,
        type = type,
        name = "Точка $id",
        location = UiTestState.defaultLocation,
        distanceMeters = distance,
        lastVerifiedAt = null,
    )

class UiFakeLocationProvider : LocationProvider {
    override suspend fun currentLocation(): DomainResult<GeoPoint> = UiTestState.locationResult
}

class UiFakePointRepository : PointRepository {
    override suspend fun nearby(
        location: GeoPoint,
        radius: SearchRadius,
    ): DomainResult<NearbyPoints> = UiTestState.nearbyResult
}

class UiFakeSearchRepository : SearchRepository {
    override suspend fun parse(text: SearchText): DomainResult<ParsedSearch> = UiTestState.parseResult
}
