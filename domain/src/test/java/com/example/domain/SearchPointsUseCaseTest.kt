package com.example.domain.usecase

import com.example.domain.fake.FakePointRepository
import com.example.domain.fake.FakeSearchRepository
import com.example.domain.fake.nearbyOk
import com.example.domain.fake.parsed
import com.example.domain.fake.point
import com.example.domain.fake.requireFailure
import com.example.domain.fake.requireSuccess
import com.example.domain.fake.runBlockingTest
import com.example.domain.fake.testLocation
import com.example.domain.model.DomainError
import com.example.domain.model.DomainResult
import com.example.domain.model.NearbyPoints
import com.example.domain.model.PointAttribute
import com.example.domain.model.PointType
import com.example.domain.model.SearchRadius
import com.example.domain.model.SearchText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchPointsUseCaseTest {
    @Test
    fun `blank text returns InvalidInput and does not call server`() {
        runBlockingTest {
            val search = FakeSearchRepository(DomainResult.Success(parsed(PointType.TOILET)))
            val points = FakePointRepository(nearbyOk(emptyList()))
            val useCase = SearchPointsUseCase(search, points)

            val error = useCase("   ", testLocation).requireFailure()

            assertTrue(error is DomainError.InvalidInput)
            assertEquals(0, search.calls)
            assertEquals(0, points.calls)
        }
    }

    @Test
    fun `text longer than 500 characters returns InvalidInput and does not call server`() {
        runBlockingTest {
            val search = FakeSearchRepository(DomainResult.Success(parsed(PointType.TOILET)))
            val points = FakePointRepository(nearbyOk(emptyList()))
            val useCase = SearchPointsUseCase(search, points)

            val error = useCase("а".repeat(501), testLocation).requireFailure()

            assertTrue(error is DomainError.InvalidInput)
            assertEquals(0, search.calls)
        }
    }

    @Test
    fun `filters by parsed type and sorts by distance`() {
        runBlockingTest {
            val search = FakeSearchRepository(DomainResult.Success(parsed(PointType.TOILET)))
            val points =
                FakePointRepository(
                    nearbyOk(
                        listOf(
                            point("a", PointType.TOILET, 300),
                            point("b", PointType.BENCH, 100),
                            point("c", PointType.TOILET, 100),
                        ),
                    ),
                )
            val useCase = SearchPointsUseCase(search, points)

            val data = useCase("туалет", testLocation).requireSuccess()

            assertEquals(listOf("c", "a"), data.points.map { it.id })
        }
    }

    @Test
    fun `fallback ignores parsed type and returns all points sorted by distance`() {
        runBlockingTest {
            val search = FakeSearchRepository(DomainResult.Success(parsed(PointType.TOILET, fallback = true)))
            val points =
                FakePointRepository(
                    nearbyOk(
                        listOf(
                            point("a", PointType.TOILET, 300),
                            point("b", PointType.BENCH, 100),
                        ),
                    ),
                )
            val useCase = SearchPointsUseCase(search, points)

            val data = useCase("абракадабра", testLocation).requireSuccess()

            assertTrue(data.parsed.isFallback)
            assertEquals(listOf("b", "a"), data.points.map { it.id })
        }
    }

    @Test
    fun `passes radius from parsed search to points request`() {
        runBlockingTest {
            val search =
                FakeSearchRepository(
                    DomainResult.Success(parsed(PointType.TOILET, radius = SearchRadius(1000))),
                )
            val points = FakePointRepository(nearbyOk(emptyList()))
            val useCase = SearchPointsUseCase(search, points)

            useCase("туалет рядом", testLocation)

            assertEquals(SearchRadius(1000), points.lastRadius)
        }
    }

    @Test
    fun `passes location to points request`() {
        runBlockingTest {
            val search = FakeSearchRepository(DomainResult.Success(parsed(PointType.TOILET)))
            val points = FakePointRepository(nearbyOk(emptyList()))
            val useCase = SearchPointsUseCase(search, points)

            useCase("туалет", testLocation)

            assertEquals(testLocation, points.lastLocation)
        }
    }

    @Test
    fun `parse server error is returned as is and points are not requested`() {
        runBlockingTest {
            val serverError = DomainError.Server(httpCode = 500, requestId = null)
            val search = FakeSearchRepository(DomainResult.Failure(serverError))
            val points = FakePointRepository(nearbyOk(emptyList()))
            val useCase = SearchPointsUseCase(search, points)

            val error = useCase("туалет", testLocation).requireFailure()

            assertEquals(serverError, error)
            assertEquals(0, points.calls)
        }
    }

    @Test
    fun `parse network error falls back to cache with default radius`() {
        runBlockingTest {
            val search = FakeSearchRepository(DomainResult.Failure(DomainError.NoNetwork))
            val points = FakePointRepository(nearbyOk(emptyList()))
            val useCase = SearchPointsUseCase(search, points)

            val data = useCase("туалет", testLocation).requireSuccess()

            assertEquals(SearchRadius(SearchRadius.DEFAULT), points.lastRadius)
            assertTrue(data.parsed.isFallback)
        }
    }

    @Test
    fun `parse timeout falls back to cache like network error`() {
        runBlockingTest {
            val search = FakeSearchRepository(DomainResult.Failure(DomainError.Timeout))
            val points = FakePointRepository(nearbyOk(emptyList()))
            val useCase = SearchPointsUseCase(search, points)

            val data = useCase("туалет", testLocation).requireSuccess()

            assertTrue(data.parsed.isFallback)
            assertEquals(SearchRadius(SearchRadius.DEFAULT), points.lastRadius)
        }
    }

    @Test
    fun `offline fallback returns cache points without type filter sorted by distance`() {
        runBlockingTest {
            val search = FakeSearchRepository(DomainResult.Failure(DomainError.NoNetwork))
            val points =
                FakePointRepository(
                    nearbyOk(
                        listOf(
                            point("a", PointType.TOILET, 300),
                            point("b", PointType.BENCH, 100),
                        ),
                    ),
                )
            val useCase = SearchPointsUseCase(search, points)

            val data = useCase("туалет", testLocation).requireSuccess()

            assertTrue(data.parsed.isFallback)
            assertEquals(null, data.parsed.type)
            assertEquals(listOf("b", "a"), data.points.map { it.id })
        }
    }

    @Test
    fun `offline with empty cache returns network failure`() {
        runBlockingTest {
            val search = FakeSearchRepository(DomainResult.Failure(DomainError.NoNetwork))
            val points = FakePointRepository(DomainResult.Failure(DomainError.NoNetwork))
            val useCase = SearchPointsUseCase(search, points)

            val error = useCase("туалет", testLocation).requireFailure()

            assertEquals(DomainError.NoNetwork, error)
        }
    }

    @Test
    fun `points failure after successful parse is returned as is`() {
        runBlockingTest {
            val serverError = DomainError.Server(httpCode = 500, requestId = null)
            val search = FakeSearchRepository(DomainResult.Success(parsed(PointType.TOILET)))
            val points = FakePointRepository(DomainResult.Failure(serverError))
            val useCase = SearchPointsUseCase(search, points)

            val error = useCase("туалет", testLocation).requireFailure()

            assertEquals(serverError, error)
        }
    }

    @Test
    fun `result keeps parsed type and cache flag`() {
        runBlockingTest {
            val search = FakeSearchRepository(DomainResult.Success(parsed(PointType.TOILET)))
            val points =
                FakePointRepository(
                    DomainResult.Success(NearbyPoints(listOf(point("a", PointType.TOILET, 100)), isFromCache = true)),
                )
            val useCase = SearchPointsUseCase(search, points)

            val data = useCase("туалет", testLocation).requireSuccess()

            assertEquals(PointType.TOILET, data.parsed.type)
            assertTrue(data.isFromCache)
        }
    }

    @Test
    fun `trims text before sending it to search repository`() {
        runBlockingTest {
            val search = FakeSearchRepository(DomainResult.Success(parsed(PointType.TOILET)))
            val points = FakePointRepository(nearbyOk(emptyList()))
            val useCase = SearchPointsUseCase(search, points)

            useCase("  туалет  ", testLocation)

            assertEquals(SearchText("туалет"), search.lastText)
        }
    }

    @Test
    fun `filters by parsed attributes`() {
        runBlockingTest {
            val search =
                FakeSearchRepository(
                    DomainResult.Success(parsed(PointType.TOILET, attributes = setOf(PointAttribute.HAS_PAPER))),
                )
            val points =
                FakePointRepository(
                    nearbyOk(
                        listOf(
                            point("a", PointType.TOILET, 100, setOf(PointAttribute.HAS_PAPER, PointAttribute.FREE)),
                            point("b", PointType.TOILET, 50, setOf(PointAttribute.FREE)),
                        ),
                    ),
                )
            val useCase = SearchPointsUseCase(search, points)

            val data = useCase("туалет с бумагой", testLocation).requireSuccess()

            assertEquals(listOf("a"), data.points.map { it.id })
        }
    }

    @Test
    fun `point must have all parsed attributes`() {
        runBlockingTest {
            val search =
                FakeSearchRepository(
                    DomainResult.Success(
                        parsed(PointType.TOILET, attributes = setOf(PointAttribute.HAS_PAPER, PointAttribute.FREE)),
                    ),
                )
            val points =
                FakePointRepository(
                    nearbyOk(
                        listOf(
                            point("a", PointType.TOILET, 300, setOf(PointAttribute.HAS_PAPER, PointAttribute.FREE)),
                            point("b", PointType.TOILET, 200, setOf(PointAttribute.HAS_PAPER)),
                            point("c", PointType.TOILET, 100),
                        ),
                    ),
                )
            val useCase = SearchPointsUseCase(search, points)

            val data = useCase("бесплатный туалет с бумагой", testLocation).requireSuccess()

            assertEquals(listOf("a"), data.points.map { it.id })
        }
    }

    @Test
    fun `fallback ignores parsed attributes`() {
        runBlockingTest {
            val search =
                FakeSearchRepository(
                    DomainResult.Success(parsed(type = null, fallback = true, attributes = setOf(PointAttribute.HAS_PAPER))),
                )
            val points =
                FakePointRepository(
                    nearbyOk(
                        listOf(
                            point("a", PointType.TOILET, 300),
                            point("b", PointType.BENCH, 100, setOf(PointAttribute.HAS_PAPER)),
                        ),
                    ),
                )
            val useCase = SearchPointsUseCase(search, points)

            val data = useCase("абракадабра", testLocation).requireSuccess()

            assertEquals(listOf("b", "a"), data.points.map { it.id })
        }
    }
}
