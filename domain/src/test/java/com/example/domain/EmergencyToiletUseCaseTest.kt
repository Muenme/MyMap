package com.example.domain.usecase

import com.example.domain.fake.FakeLocationProvider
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
import org.junit.Assert
import org.junit.Assert.assertEquals
import org.junit.Test

class EmergencyToiletUseCaseTest {
    @Test
    fun `location unavailable returns error and does not request points`() {
        runBlockingTest {
            val location = FakeLocationProvider(DomainResult.Failure(DomainError.LocationUnavailable))
            val points = FakePointRepository(nearbyOk(emptyList()))
            val useCase = EmergencyToiletUseCase(location, points)

            val error = useCase().requireFailure()

            assertEquals(DomainError.LocationUnavailable, error)
            assertEquals(0, points.calls)
        }
    }

    @Test
    fun `requests 500 m radius and keeps only toilets sorted by distance`() {
        runBlockingTest {
            val location = FakeLocationProvider(DomainResult.Success(testLocation))
            val points =
                FakePointRepository(
                    nearbyOk(
                        listOf(
                            point("a", PointType.TOILET, 400),
                            point("b", PointType.BENCH, 50),
                            point("c", PointType.TOILET, 150),
                        ),
                    ),
                )
            val useCase = EmergencyToiletUseCase(location, points)

            val result = useCase().requireSuccess()

            assertEquals(SearchRadius(500), points.lastRadius)
            assertEquals(listOf("c", "a"), result.points.map { it.id })
        }
    }

    @Test
    fun `no toilets nearby returns empty success`() {
        runBlockingTest {
            val location = FakeLocationProvider(DomainResult.Success(testLocation))
            val points = FakePointRepository(nearbyOk(listOf(point("b", PointType.BENCH, 50))))
            val useCase = EmergencyToiletUseCase(location, points)

            val result = useCase().requireSuccess()

            Assert.assertTrue(result.points.isEmpty())
        }
    }

    @Test
    fun `repository failure is returned as is`() {
        runBlockingTest {
            val location = FakeLocationProvider(DomainResult.Success(testLocation))
            val points = FakePointRepository(DomainResult.Failure(DomainError.NoNetwork))
            val useCase = EmergencyToiletUseCase(location, points)

            val error = useCase().requireFailure()

            assertEquals(DomainError.NoNetwork, error)
        }
    }

    @Test
    fun `cache flag is kept from repository`() {
        runBlockingTest {
            val location = FakeLocationProvider(DomainResult.Success(testLocation))
            val points =
                FakePointRepository(
                    DomainResult.Success(NearbyPoints(listOf(point("c", PointType.TOILET, 150)), isFromCache = true)),
                )
            val useCase = EmergencyToiletUseCase(location, points)

            val result = useCase().requireSuccess()

            Assert.assertTrue(result.isFromCache)
        }
    }
}
