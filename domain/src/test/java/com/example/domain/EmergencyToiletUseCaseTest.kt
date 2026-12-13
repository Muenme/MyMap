package com.example.domain.usecase

import com.example.domain.fake.FakeLocationProvider
import com.example.domain.fake.FakePointRepository
import com.example.domain.fake.nearbyOk
import com.example.domain.fake.point
import com.example.domain.fake.testLocation
import com.example.domain.model.DomainError
import com.example.domain.model.DomainResult
import com.example.domain.model.PointType
import com.example.domain.model.SearchRadius
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

private fun runBlockingTest(block: suspend () -> Unit) = runBlocking { block() }

class EmergencyToiletUseCaseTest {
    @Test
    fun `location unavailable returns error and does not request points`() =
        runBlockingTest {
            val location = FakeLocationProvider(DomainResult.Failure(DomainError.LocationUnavailable))
            val points = FakePointRepository(nearbyOk(emptyList()))
            val useCase = EmergencyToiletUseCase(location, points)

            val result = useCase()

            assertEquals(DomainResult.Failure(DomainError.LocationUnavailable), result)
            assertEquals(null, points.lastRadius)
        }

    @Test
    fun `requests 500 m radius and keeps only toilets sorted by distance`() =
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

            val result = useCase()

            assertEquals(SearchRadius(500), points.lastRadius)
            assertEquals(
                nearbyOk(
                    listOf(
                        point("c", PointType.TOILET, 150),
                        point("a", PointType.TOILET, 400),
                    ),
                ),
                result,
            )
        }
}
