package com.example.domain.usecase

import com.example.domain.model.DomainError
import com.example.domain.model.DomainResult
import com.example.domain.model.GeoPoint
import com.example.domain.model.NearbyPoints
import com.example.domain.model.Point
import com.example.domain.model.PointType
import com.example.domain.model.SearchRadius
import com.example.domain.repository.PointRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class LoadMapPointsUseCaseTest {
    private val location = GeoPoint(lat = 56.327155, lng = 44.006319)

    @Test
    fun `passes location and radius to repository`() {
        runBlocking {
            val repository = FakePointRepository(emptyResponse())
            val useCase = LoadMapPointsUseCase(repository)
            val radius = SearchRadius(1000)

            useCase(location, radius)

            assertEquals(1, repository.calls)
            assertSame(location, repository.lastLocation)
            assertEquals(radius, repository.lastRadius)
        }
    }

    @Test
    fun `uses default radius when none is passed`() {
        runBlocking {
            val repository = FakePointRepository(emptyResponse())
            val useCase = LoadMapPointsUseCase(repository)

            useCase(location)

            assertEquals(SearchRadius(SearchRadius.DEFAULT), repository.lastRadius)
        }
    }

    @Test
    fun `returns repository points and cache flag as is`() {
        runBlocking {
            val points = listOf(point("node/1", PointType.TOILET), point("way/2", PointType.BENCH))
            val repository =
                FakePointRepository(
                    DomainResult.Success(NearbyPoints(points, isFromCache = true)),
                )
            val useCase = LoadMapPointsUseCase(repository)

            val result = useCase(location).requireSuccess()

            assertEquals(points, result.points)
            assertTrue(result.isFromCache)
        }
    }

    @Test
    fun `keeps all point types without filtering`() {
        runBlocking {
            val points =
                listOf(
                    point("node/1", PointType.TOILET),
                    point("node/2", PointType.BENCH),
                    point("node/3", PointType.RAMP),
                )
            val repository =
                FakePointRepository(
                    DomainResult.Success(NearbyPoints(points, isFromCache = false)),
                )
            val useCase = LoadMapPointsUseCase(repository)

            val result = useCase(location).requireSuccess()

            assertEquals(3, result.points.size)
        }
    }

    @Test
    fun `returns empty success when nothing is nearby`() {
        runBlocking {
            val repository = FakePointRepository(emptyResponse())
            val useCase = LoadMapPointsUseCase(repository)

            val result = useCase(location).requireSuccess()

            assertTrue(result.points.isEmpty())
        }
    }

    @Test
    fun `returns repository failure as is`() {
        runBlocking {
            val repository = FakePointRepository(DomainResult.Failure(DomainError.NoNetwork))
            val useCase = LoadMapPointsUseCase(repository)

            val error = useCase(location).requireFailure()

            assertEquals(DomainError.NoNetwork, error)
        }
    }

    private fun emptyResponse(): DomainResult<NearbyPoints> =
        DomainResult.Success(NearbyPoints(emptyList(), isFromCache = false))

    private fun point(
        id: String,
        type: PointType,
    ): Point =
        Point(
            id = id,
            type = type,
            name = "Точка $id",
            location = location,
            distanceMeters = 100,
            lastVerifiedAt = null,
        )

    private fun <T> DomainResult<T>.requireSuccess(): T =
        when (this) {
            is DomainResult.Success -> data
            is DomainResult.Failure -> throw AssertionError("Ожидался Success, пришел Failure: $error")
        }

    private fun <T> DomainResult<T>.requireFailure(): DomainError =
        when (this) {
            is DomainResult.Failure -> error
            is DomainResult.Success -> throw AssertionError("Ожидался Failure, пришел Success")
        }

    /** Фейковый репозиторий: запоминает аргументы и возвращает заданный ответ. */
    private class FakePointRepository(
        private val response: DomainResult<NearbyPoints>,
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
            return response
        }
    }
}