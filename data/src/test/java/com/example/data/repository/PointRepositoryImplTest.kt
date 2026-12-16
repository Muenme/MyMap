package com.example.data.repository

import com.example.data.local.PointCache
import com.example.data.remote.ComfortMapApi
import com.example.data.remote.dto.PointDto
import com.example.data.remote.dto.PointsResponse
import com.example.data.remote.httpException
import com.example.domain.model.DomainError
import com.example.domain.model.DomainResult
import com.example.domain.model.GeoPoint
import com.example.domain.model.Point
import com.example.domain.model.PointType
import com.example.domain.model.SearchRadius
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class PointRepositoryImplTest {
    private val api = mockk<ComfortMapApi>()
    private val cache = mockk<PointCache>()
    private val repository = PointRepositoryImpl(api, cache)
    private val location = GeoPoint(lat = 55.75, lng = 37.61)
    private val radius = SearchRadius(SearchRadius.DEFAULT)

    init {
        // По умолчанию кеш пуст, сохранение ничего не делает.
        coEvery { cache.save(any()) } just Runs
        coEvery { cache.nearby(any(), any()) } returns emptyList()
    }

    @Test
    fun `server success returns points sorted by distance and not from cache`() =
        runTest {
            serverReturns(
                dto("a", distance = 300.0, lat = 55.751),
                dto("b", distance = 100.4, lat = 55.752),
                dto("c", distance = 200.0, lat = 55.753),
            )

            val result = repository.nearby(location, radius).requireSuccess()

            assertEquals(listOf("b", "c", "a"), result.points.map { it.id })
            assertEquals(100, result.points.first().distanceMeters)
            assertFalse(result.isFromCache)
        }

    @Test
    fun `duplicates of same type are merged and merged list is cached`() =
        runTest {
            val saved = slot<List<Point>>()
            coEvery { cache.save(capture(saved)) } just Runs
            serverReturns(
                dto("server", lat = 55.75),
                dto("osm", lat = 55.75005), // около 5 м от первой точки
            )

            val result = repository.nearby(location, radius).requireSuccess()

            assertEquals(listOf("server"), result.points.map { it.id })
            assertEquals(listOf("server"), saved.captured.map { it.id })
        }

    @Test
    fun `points with unknown type are dropped`() =
        runTest {
            serverReturns(
                dto("a", type = "SAUNA", lat = 55.751),
                dto("b", type = "TOILET", lat = 55.752),
            )

            val result = repository.nearby(location, radius).requireSuccess()

            assertEquals(listOf("b"), result.points.map { it.id })
        }

    @Test
    fun `empty server answer is success and does not read cache`() =
        runTest {
            serverReturns()

            val result = repository.nearby(location, radius).requireSuccess()

            assertTrue(result.points.isEmpty())
            assertFalse(result.isFromCache)
            coVerify(exactly = 0) { cache.nearby(any(), any()) }
        }

    @Test
    fun `request sends location and radius to server`() =
        runTest {
            serverReturns()

            repository.nearby(location, SearchRadius(1000))

            coVerify(exactly = 1) { api.points(lat = location.lat, lng = location.lng, radius = 1000) }
        }

    @Test
    fun `network error with cached points returns cache and does not overwrite it`() =
        runTest {
            coEvery { api.points(any(), any(), any()) } throws IOException()
            coEvery { cache.nearby(location, 5_000.0) } returns listOf(cachedPoint("c1"))

            val result = repository.nearby(location, radius).requireSuccess()

            assertTrue(result.isFromCache)
            assertEquals(listOf("c1"), result.points.map { it.id })
            coVerify(exactly = 1) { cache.nearby(location, 5_000.0) }
            coVerify(exactly = 0) { cache.save(any()) }
        }

    @Test
    fun `network error without cache returns NoNetwork`() =
        runTest {
            coEvery { api.points(any(), any(), any()) } throws IOException()

            val error = repository.nearby(location, radius).requireFailure()

            assertEquals(DomainError.NoNetwork, error)
        }

    @Test
    fun `server 500 without cache returns Server error`() =
        runTest {
            coEvery { api.points(any(), any(), any()) } throws httpException(500)

            val error = repository.nearby(location, radius).requireFailure()

            assertEquals(DomainError.Server(500, null), error)
        }

    @Test
    fun `server slower than 10 seconds without cache returns Timeout`() =
        runTest {
            serverIsSlow()

            val error = repository.nearby(location, radius).requireFailure()

            assertEquals(DomainError.Timeout, error)
        }

    @Test
    fun `timeout with cached points returns cache`() =
        runTest {
            serverIsSlow()
            coEvery { cache.nearby(location, 5_000.0) } returns listOf(cachedPoint("c1"))

            val result = repository.nearby(location, radius).requireSuccess()

            assertTrue(result.isFromCache)
            assertEquals(listOf("c1"), result.points.map { it.id })
        }

    /** Сервер отвечает дольше тайм-аута (10 с). В runTest задержка идет по виртуальному времени. */
    private fun serverIsSlow() {
        coEvery { api.points(any(), any(), any()) } coAnswers {
            delay(15_000)
            throw AssertionError("Тайм-аут не сработал")
        }
    }

    private fun serverReturns(vararg points: PointDto) {
        coEvery { api.points(any(), any(), any()) } returns PointsResponse(points.toList(), nextCursor = null)
    }

    /**
     * Координаты по умолчанию совпадают, поэтому тесты передают lat явно.
     * Иначе PointMerger склеит точки одного типа ближе 10 м.
     */
    private fun dto(
        id: String,
        type: String = "TOILET",
        distance: Double = 100.0,
        lat: Double = location.lat,
    ) = PointDto(
        id = id,
        type = type,
        name = "Точка $id",
        lat = lat,
        lng = location.lng,
        distanceM = distance,
        lastVerifiedAt = null,
    )

    private fun cachedPoint(id: String) =
        Point(
            id = id,
            type = PointType.TOILET,
            name = "Кеш $id",
            location = location,
            distanceMeters = 120,
            lastVerifiedAt = null,
        )

    private fun <T> DomainResult<T>.requireSuccess(): T =
        when (this) {
            is DomainResult.Success -> this.data
            is DomainResult.Failure -> throw AssertionError("Ожидался Success, пришел ${this.error}")
        }

    private fun <T> DomainResult<T>.requireFailure(): DomainError =
        when (this) {
            is DomainResult.Failure -> this.error
            is DomainResult.Success -> throw AssertionError("Ожидался Failure, пришел Success")
        }
}
