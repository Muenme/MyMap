package com.example.domain.usecase

import com.example.domain.fake.FakePointRepository
import com.example.domain.fake.nearbyOk
import com.example.domain.fake.point
import com.example.domain.fake.requireFailure
import com.example.domain.fake.requireSuccess
import com.example.domain.fake.runBlockingTest
import com.example.domain.fake.testLocation
import com.example.domain.model.DomainError
import com.example.domain.model.DomainResult
import com.example.domain.model.NearbyPoints
import com.example.domain.model.PointType
import com.example.domain.model.SearchRadius
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoadMapPointsUseCaseTest {
    @Test
    fun `passes location and radius to repository`() {
        runBlockingTest {
            val repository = FakePointRepository(nearbyOk(emptyList()))
            val useCase = LoadMapPointsUseCase(repository)
            val radius = SearchRadius(1000)

            useCase(testLocation, radius)

            assertEquals(1, repository.calls)
            assertEquals(testLocation, repository.lastLocation)
            assertEquals(radius, repository.lastRadius)
        }
    }

    @Test
    fun `uses default radius 5000 when none is passed`() {
        runBlockingTest {
            val repository = FakePointRepository(nearbyOk(emptyList()))
            val useCase = LoadMapPointsUseCase(repository)

            useCase(testLocation)

            assertEquals(SearchRadius(5000), repository.lastRadius)
        }
    }

    @Test
    fun `returns repository points and cache flag as is`() {
        runBlockingTest {
            val points = listOf(point("node/1", PointType.TOILET, 100), point("way/2", PointType.BENCH, 200))
            val repository = FakePointRepository(DomainResult.Success(NearbyPoints(points, isFromCache = true)))
            val useCase = LoadMapPointsUseCase(repository)

            val result = useCase(testLocation).requireSuccess()

            assertEquals(points, result.points)
            assertTrue(result.isFromCache)
        }
    }

    @Test
    fun `keeps all point types without filtering`() {
        runBlockingTest {
            val points =
                listOf(
                    point("node/1", PointType.TOILET, 100),
                    point("node/2", PointType.BENCH, 200),
                    point("node/3", PointType.RAMP, 300),
                )
            val repository = FakePointRepository(DomainResult.Success(NearbyPoints(points, isFromCache = false)))
            val useCase = LoadMapPointsUseCase(repository)

            val result = useCase(testLocation).requireSuccess()

            assertEquals(listOf(PointType.TOILET, PointType.BENCH, PointType.RAMP), result.points.map { it.type })
        }
    }

    @Test
    fun `returns empty success when nothing is nearby`() {
        runBlockingTest {
            val repository = FakePointRepository(nearbyOk(emptyList()))
            val useCase = LoadMapPointsUseCase(repository)

            val result = useCase(testLocation).requireSuccess()

            assertTrue(result.points.isEmpty())
        }
    }

    @Test
    fun `returns network failure as is`() {
        runBlockingTest {
            val repository = FakePointRepository(DomainResult.Failure(DomainError.NoNetwork))
            val useCase = LoadMapPointsUseCase(repository)

            val error = useCase(testLocation).requireFailure()

            assertEquals(DomainError.NoNetwork, error)
        }
    }

    @Test
    fun `returns server failure as is`() {
        runBlockingTest {
            val serverError = DomainError.Server(httpCode = 500, requestId = null)
            val repository = FakePointRepository(DomainResult.Failure(serverError))
            val useCase = LoadMapPointsUseCase(repository)

            val error = useCase(testLocation).requireFailure()

            assertEquals(serverError, error)
        }
    }
}
