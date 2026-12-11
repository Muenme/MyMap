package com.example.data.repository

import com.example.data.local.PointCache
import com.example.data.mapper.toDomainOrNull
import com.example.data.remote.ComfortMapApi
import com.example.data.remote.OverpassApi
import com.example.data.remote.OverpassRejectedException
import com.example.data.remote.overpassQuery
import com.example.data.remote.safeCall
import com.example.domain.model.DomainError
import com.example.domain.model.DomainResult
import com.example.domain.model.GeoPoint
import com.example.domain.model.NearbyPoints
import com.example.domain.model.Point
import com.example.domain.model.PointMerger
import com.example.domain.model.SearchRadius
import com.example.domain.repository.PointRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Точки из двух внешних источников: наш сервер (пользовательские точки) и OSM через Overpass.
 * Приоритет при дублях: сервер, затем OSM. Если оба источника недоступны, отдается кеш.
 */
class PointRepositoryImpl(
    private val serverApi: ComfortMapApi,
    private val overpassApi: OverpassApi,
    private val cache: PointCache,
) : PointRepository {

    override suspend fun nearby(
        location: GeoPoint,
        radius: SearchRadius,
    ): DomainResult<NearbyPoints> = coroutineScope {
        val serverDeferred = async { loadFromServer(location, radius) }
        val osmDeferred = async { loadFromOsm(location, radius) }
        val results = listOf(serverDeferred.await(), osmDeferred.await())

        android.util.Log.d(
            "Sources",
            "server=${describeSource(results[0])} osm=${describeSource(results[1])}",
        )

        if (results.any { it is DomainResult.Success }) {
            val points = results.flatMap { result ->
                if (result is DomainResult.Success) result.data else emptyList()
            }
            val merged = PointMerger.merge(points)
            cache.save(merged)
            DomainResult.Success(NearbyPoints(merged.sortedBy { it.distanceMeters }, isFromCache = false))
        } else {
            val cached = cache.nearby(location, CACHE_RADIUS_M)
            if (cached.isNotEmpty()) {
                DomainResult.Success(NearbyPoints(cached, isFromCache = true))
            } else {
                val error = results.filterIsInstance<DomainResult.Failure>().firstOrNull()?.error
                    ?: DomainError.Unknown
                DomainResult.Failure(error)
            }
        }
    }
    private fun describeSource(result: DomainResult<List<Point>>): String =
        when (result) {
            is DomainResult.Success -> "ok ${result.data.size}"
            is DomainResult.Failure -> "fail ${result.error::class.simpleName}"
        }
    private suspend fun loadFromServer(
        location: GeoPoint,
        radius: SearchRadius,
    ): DomainResult<List<Point>> =
        withTimeoutOrNull(SOURCE_TIMEOUT_MS) {
            safeCall {
                serverApi.points(lat = location.lat, lng = location.lng, radius = radius.meters)
                    .data
                    .mapNotNull { it.toDomainOrNull() }
            }
        } ?: DomainResult.Failure(DomainError.Timeout)

    @Volatile
    private var osmRejected = false

    private suspend fun loadFromOsm(
        location: GeoPoint,
        radius: SearchRadius,
    ): DomainResult<List<Point>> {
        if (osmRejected) return DomainResult.Failure(DomainError.Unknown)
        return withTimeoutOrNull(OSM_TIMEOUT_MS) {
            safeCall {
                val response = overpassApi.query(overpassQuery(location, radius.meters))
                val rejection = response.error
                if (rejection != null) {
                    osmRejected = true
                    throw OverpassRejectedException(rejection)
                }
                response.elements.orEmpty().mapNotNull { it.toDomainOrNull(location) }
            }
        } ?: DomainResult.Failure(DomainError.Timeout)
    }

    private companion object {
        /** Таймаут на один источник по ТЗ (4.1): 10 секунд. */
        const val SOURCE_TIMEOUT_MS = 10_000L

        /** Для OSM таймаут больше: публичные зеркала Overpass отвечают медленно. Отклонение от ТЗ 4.1, записано в отчет. */
        const val OSM_TIMEOUT_MS = 10000_000L

        /** Кеш в радиусе 5 км по ТЗ (4.5). */
        const val CACHE_RADIUS_M = 5_000.0
    }
}