package com.example.presentation.search

import app.cash.turbine.test
import com.example.domain.model.DomainError
import com.example.domain.model.DomainResult
import com.example.domain.model.PointType
import com.example.domain.usecase.EmergencyToiletUseCase
import com.example.domain.usecase.SearchPointsUseCase
import com.example.presentation.fake.FakeLocationProvider
import com.example.presentation.fake.FakePointRepository
import com.example.presentation.fake.FakeSearchRepository
import com.example.presentation.fake.nearbyOk
import com.example.presentation.fake.parsed
import com.example.presentation.fake.point
import com.example.presentation.fake.testLocation
import com.example.presentation.testutil.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SearchViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private fun viewModel(
        location: FakeLocationProvider = FakeLocationProvider(DomainResult.Success(testLocation)),
        search: FakeSearchRepository = FakeSearchRepository(DomainResult.Success(parsed(PointType.TOILET))),
        points: FakePointRepository = FakePointRepository(nearbyOk(emptyList())),
    ) = SearchViewModel(
        searchPoints = SearchPointsUseCase(search, points),
        emergencyToilet = EmergencyToiletUseCase(location, points),
        locationProvider = location,
    )

    @Test
    fun `initial state is Idle`() =
        runTest {
            viewModel().uiState.test {
                assertEquals(SearchUiState.Idle, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `blank text keeps Idle and does not call server`() =
        runTest {
            val search = FakeSearchRepository(DomainResult.Success(parsed(PointType.TOILET)))
            val viewModel = viewModel(search = search)

            viewModel.search("   ")

            assertEquals(SearchUiState.Idle, viewModel.uiState.value)
            assertEquals(0, search.calls)
        }

    @Test
    fun `blank text after results resets to Idle`() =
        runTest {
            val viewModel = viewModel(points = FakePointRepository(nearbyOk(listOf(point("a", PointType.TOILET, 100)))))
            viewModel.search("туалет")

            viewModel.search("  ")

            assertEquals(SearchUiState.Idle, viewModel.uiState.value)
        }

    @Test
    fun `search with matches shows Content with cache flag`() =
        runTest {
            val points =
                FakePointRepository(
                    nearbyOk(
                        listOf(point("a", PointType.TOILET, 100), point("b", PointType.BENCH, 50)),
                        fromCache = true,
                    ),
                )
            val viewModel = viewModel(points = points)

            viewModel.search("туалет")

            val content = viewModel.uiState.value as SearchUiState.Content
            assertEquals(listOf("a"), content.points.map { it.id })
            assertTrue(content.isFromCache)
        }

    @Test
    fun `search without matches shows Empty`() =
        runTest {
            val viewModel = viewModel(points = FakePointRepository(nearbyOk(listOf(point("b", PointType.BENCH, 50)))))

            viewModel.search("туалет")

            assertEquals(SearchUiState.Empty, viewModel.uiState.value)
        }

    @Test
    fun `server error on parse shows Error`() =
        runTest {
            val search = FakeSearchRepository(DomainResult.Failure(DomainError.Server(500, null)))
            val viewModel = viewModel(search = search)

            viewModel.search("туалет")

            assertEquals(SearchUiState.Error(DomainError.Server(500, null)), viewModel.uiState.value)
        }

    @Test
    fun `location failure shows Error and does not call search`() =
        runTest {
            val search = FakeSearchRepository(DomainResult.Success(parsed(PointType.TOILET)))
            val location = FakeLocationProvider(DomainResult.Failure(DomainError.LocationUnavailable))
            val viewModel = viewModel(location = location, search = search)

            viewModel.search("туалет")

            assertEquals(SearchUiState.Error(DomainError.LocationUnavailable), viewModel.uiState.value)
            assertEquals(0, search.calls)
        }

    @Test
    fun `retry repeats last text request after error`() =
        runTest {
            val search = FakeSearchRepository(DomainResult.Failure(DomainError.Server(500, null)))
            val viewModel =
                viewModel(
                    search = search,
                    points = FakePointRepository(nearbyOk(listOf(point("a", PointType.TOILET, 100)))),
                )
            viewModel.search("туалет")

            search.result = DomainResult.Success(parsed(PointType.TOILET))
            viewModel.retry()

            val content = viewModel.uiState.value as SearchUiState.Content
            assertEquals(listOf("a"), content.points.map { it.id })
            assertEquals(2, search.calls)
        }

    @Test
    fun `startEmergency shows nearby toilets sorted by distance`() =
        runTest {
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
            val viewModel = viewModel(points = points)

            viewModel.startEmergency()

            val content = viewModel.uiState.value as SearchUiState.Content
            assertEquals(listOf("c", "a"), content.points.map { it.id })
        }

    @Test
    fun `startEmergency does nothing when state is not Idle`() =
        runTest {
            val points = FakePointRepository(nearbyOk(listOf(point("c", PointType.TOILET, 150))))
            val viewModel = viewModel(points = points)
            viewModel.startEmergency()

            viewModel.startEmergency()

            assertEquals(1, points.calls)
        }

    @Test
    fun `uiState flow starts with Idle`() =
        runTest {
            val viewModel = viewModel()

            viewModel.uiState.test {
                assertEquals(SearchUiState.Idle, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }
}
