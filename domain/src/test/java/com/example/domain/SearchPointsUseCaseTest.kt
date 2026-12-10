package com.example.domain.usecase

import com.example.domain.fake.FakePointRepository
import com.example.domain.fake.FakeSearchRepository
import com.example.domain.fake.parsed
import com.example.domain.fake.point
import com.example.domain.fake.testLocation
import com.example.domain.model.DomainError
import com.example.domain.model.DomainResult
import com.example.domain.model.PointType
import com.example.domain.model.SearchRadius
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private fun runBlockingTest(block: suspend () -> Unit) = runBlocking { block() }

class SearchPointsUseCaseTest {
    @Test
    fun `blank text returns InvalidInput and does not call server`() =
        runBlockingTest {
            val search = FakeSearchRepository(DomainResult.Success(parsed(PointType.TOILET)))
            val points = FakePointRepository(DomainResult.Success(emptyList()))
            val useCase = SearchPointsUseCase(search, points)

            val result = useCase("   ", testLocation)

            assertTrue(result is DomainResult.Failure)
            assertEquals(0, search.calls)
        }

    @Test
    fun `filters by parsed type and sorts by distance`() =
        runBlockingTest {
            val search = FakeSearchRepository(DomainResult.Success(parsed(PointType.TOILET)))
            val points =
                FakePointRepository(
                    DomainResult.Success(
                        listOf(
                            point("a", PointType.TOILET, 300),
                            point("b", PointType.BENCH, 100),
                            point("c", PointType.TOILET, 100),
                        ),
                    ),
                )
            val useCase = SearchPointsUseCase(search, points)

            val data = (useCase("туалет", testLocation) as DomainResult.Success).data

            assertEquals(listOf("c", "a"), data.points.map { it.id })
        }

    @Test
    fun `fallback returns all points without type filter`() =
        runBlockingTest {
            val search = FakeSearchRepository(DomainResult.Success(parsed(type = null, fallback = true)))
            val points =
                FakePointRepository(
                    DomainResult.Success(
                        listOf(
                            point("a", PointType.TOILET, 300),
                            point("b", PointType.BENCH, 100),
                        ),
                    ),
                )
            val useCase = SearchPointsUseCase(search, points)

            val data = (useCase("абракадабра", testLocation) as DomainResult.Success).data

            assertEquals(listOf("b", "a"), data.points.map { it.id })
        }

    @Test
    fun `passes radius from parsed search to points request`() =
        runBlockingTest {
            val search =
                FakeSearchRepository(
                    DomainResult.Success(parsed(PointType.TOILET, radius = SearchRadius(1000))),
                )
            val points = FakePointRepository(DomainResult.Success(emptyList()))
            val useCase = SearchPointsUseCase(search, points)

            useCase("туалет рядом", testLocation)

            assertEquals(SearchRadius(1000), points.lastRadius)
        }

    @Test
    fun `parse error is returned as is`() =
        runBlockingTest {
            val search = FakeSearchRepository(DomainResult.Failure(DomainError.NoNetwork))
            val points = FakePointRepository(DomainResult.Success(emptyList()))
            val useCase = SearchPointsUseCase(search, points)

            val result = useCase("туалет", testLocation)

            assertEquals(DomainResult.Failure(DomainError.NoNetwork), result)
            assertEquals(null, points.lastRadius)
        }
}
