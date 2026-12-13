package com.example.data.repository

import com.example.data.local.PointCache
import com.example.data.mapper.toDomainOrNull
import com.example.data.remote.ComfortMapApi
import com.example.data.remote.safeCall
import com.example.domain.model.DomainError
import com.example.domain.model.DomainResult
import com.example.domain.model.GeoPoint
import com.example.domain.model.NearbyPoints
import com.example.domain.model.Point
import com.example.domain.model.PointMerger
import com.example.domain.model.PointSource
import com.example.domain.model.SearchRadius
import com.example.domain.repository.PointRepository
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Точки берутся с нашего сервера: пользовательские точки и точки OSM,
 * которые сервер загружает по расписанию. Если сервер недоступен, отдается кеш на телефоне.
 */
class PointRepositoryImpl(
    private val serverApi: ComfortMapApi,
    private val cache: PointCache,
) : PointRepository {
    override suspend fun nearby(
        location: GeoPoint,
        radius: SearchRadius,
    ): DomainResult<NearbyPoints> {
        val server = loadFromServer(location, radius)

        android.util.Log.d("Sources", "req lat=${location.lat} lng=${location.lng} r=${radius.meters}")
        android.util.Log.d("Sources", "server=${describeSource(server)}")

        return when (server) {
            is DomainResult.Success -> {
                val merged = PointMerger.merge(server.data)
                android.util.Log.d("Sources", "before merge: ${describeSource(server)}")
                android.util.Log.d("Sources", "after merge: ${describeSource(DomainResult.Success(merged))}")
                android.util.Log.d("Sources", "duplicates removed=${server.data.size - merged.size}")
                cache.save(merged)
                DomainResult.Success(NearbyPoints(merged.sortedBy { it.distanceMeters }, isFromCache = false))
            }
            is DomainResult.Failure -> {
                val cached = cache.nearby(location, CACHE_RADIUS_M)
                android.util.Log.d("Sources", "cache=${cached.size}")
                if (cached.isNotEmpty()) {
                    DomainResult.Success(NearbyPoints(cached, isFromCache = true))
                } else {
                    DomainResult.Failure(server.error)
                }
            }
        }
    }

    private fun describeSource(result: DomainResult<List<Point>>): String =
        when (result) {
            is DomainResult.Success -> {
                val bySource = result.data.groupingBy { it.source }.eachCount()
                val byType = result.data.groupingBy { it.type.name }.eachCount()
                "ok ${result.data.size} " +
                        "SERVER=${bySource[PointSource.SERVER] ?: 0} " +
                        "OSM=${bySource[PointSource.OSM] ?: 0} " +
                        "types=$byType"
            }
            is DomainResult.Failure -> "fail ${result.error::class.simpleName}"
        }

    private suspend fun loadFromServer(
        location: GeoPoint,
        radius: SearchRadius,
    ): DomainResult<List<Point>> =
        withTimeoutOrNull(SOURCE_TIMEOUT_MS) {
            safeCall {
                serverApi
                    .points(lat = location.lat, lng = location.lng, radius = radius.meters)
                    .data
                    .mapNotNull { it.toDomainOrNull() }
            }
        } ?: DomainResult.Failure(DomainError.Timeout)

    private companion object {
        /** Тайм-аут на запрос к серверу по ТЗ (4.1): 10 секунд. */
        const val SOURCE_TIMEOUT_MS = 10_000L

        /** Кеш в радиусе 5 км по ТЗ (4.5). */
        const val CACHE_RADIUS_M = 5_000.0
    }
}
