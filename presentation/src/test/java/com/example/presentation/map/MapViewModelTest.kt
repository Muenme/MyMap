package com.example.presentation.map

import app.cash.turbine.test
import com.example.domain.model.DomainError
import com.example.domain.model.DomainResult
import com.example.domain.model.PointType
import com.example.domain.usecase.EmergencyToiletUseCase
import com.example.domain.usecase.LoadMapPointsUseCase
import com.example.presentation.fake.FakeLocationProvider
import com.example.presentation.fake.FakePointRepository
import com.example.presentation.fake.nearbyOk
import com.example.presentation.fake.point
import com.example.presentation.fake.testLocation
import com.example.presentation.testutil.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class MapViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private fun viewModel(
        locationProvider: FakeLocationProvider = FakeLocationProvider(DomainResult.Success(testLocation)),
        pointRepository: FakePointRepository = FakePointRepository(nearbyOk(emptyList())),
    ) = MapViewModel(
        loadMapPoints = LoadMapPointsUseCase(pointRepository),
        emergencyToilet = EmergencyToiletUseCase(locationProvider, pointRepository),
        locationProvider = locationProvider,
    )

    @Test
    fun `loads points and user location on start`() =
        runTest {
            val repository =
                FakePointRepository(
                    nearbyOk(listOf(point("a", PointType.TOILET, 100), point("b", PointType.BENCH, 200))),
                )

            val state = viewModel(pointRepository = repository).uiState.value

            assertEquals(listOf("a", "b"), state.points.map { it.id })
            assertEquals(testLocation, state.userLocation)
            assertFalse(state.isLoading)
            assertNull(state.error)
        }

    @Test
    fun `location failure sets error and does not request points`() =
        runTest {
            val repository = FakePointRepository(nearbyOk(emptyList()))
            val location = FakeLocationProvider(DomainResult.Failure(DomainError.LocationUnavailable))

            val state = viewModel(locationProvider = location, pointRepository = repository).uiState.value

            assertEquals(DomainError.LocationUnavailable, state.error)
            assertFalse(state.isLoading)
            assertEquals(0, repository.calls)
        }

    @Test
    fun `network error on points sets error and empty list`() =
        runTest {
            val repository = FakePointRepository(DomainResult.Failure(DomainError.NoNetwork))

            val state = viewModel(pointRepository = repository).uiState.value

            assertEquals(DomainError.NoNetwork, state.error)
            Assert.assertTrue(state.points.isEmpty())
            assertFalse(state.isLoading)
        }

    @Test
    fun `cache flag from repository is kept in state`() =
        runTest {
            val repository = FakePointRepository(nearbyOk(listOf(point("a", PointType.TOILET, 100)), fromCache = true))

            val state = viewModel(pointRepository = repository).uiState.value

            Assert.assertTrue(state.isFromCache)
        }

    @Test
    fun `type filter shows only selected type and second tap clears it`() =
        runTest {
            val repository =
                FakePointRepository(
                    nearbyOk(listOf(point("a", PointType.TOILET, 100), point("b", PointType.BENCH, 200))),
                )
            val viewModel = viewModel(pointRepository = repository)

            viewModel.onTypeSelected(PointType.BENCH)
            assertEquals(PointType.BENCH, viewModel.uiState.value.selectedType)
            assertEquals(
                listOf("b"),
                viewModel.uiState.value.visiblePoints
                    .map { it.id },
            )

            viewModel.onTypeSelected(PointType.BENCH)
            assertNull(viewModel.uiState.value.selectedType)
            assertEquals(
                listOf("a", "b"),
                viewModel.uiState.value.visiblePoints
                    .map { it.id },
            )
        }

    @Test
    fun `type filter is applied locally without new request`() =
        runTest {
            val repository = FakePointRepository(nearbyOk(listOf(point("a", PointType.TOILET, 100))))
            val viewModel = viewModel(pointRepository = repository)

            viewModel.onTypeSelected(PointType.BENCH)

            assertEquals(1, repository.calls)
        }

    @Test
    fun `marker click opens single sheet and dismiss closes it`() =
        runTest {
            val marker = point("a", PointType.TOILET, 100)
            val viewModel = viewModel(pointRepository = FakePointRepository(nearbyOk(listOf(marker))))

            viewModel.onMarkerClick(marker)
            assertEquals(MapSheet.Single(marker), viewModel.uiState.value.sheet)

            viewModel.onSheetDismiss()
            assertNull(viewModel.uiState.value.sheet)
        }

    @Test
    fun `emergency opens sheet with toilets sorted by distance`() =
        runTest {
            val repository =
                FakePointRepository(
                    nearbyOk(
                        listOf(
                            point("a", PointType.TOILET, 400),
                            point("b", PointType.BENCH, 50),
                            point("c", PointType.TOILET, 150),
                        ),
                    ),
                )
            val viewModel = viewModel(pointRepository = repository)

            viewModel.onEmergency()

            val sheet = viewModel.uiState.value.sheet as? MapSheet.Toilets
            assertEquals(listOf("c", "a"), sheet?.points?.map { it.id })
            assertFalse(viewModel.uiState.value.isLoading)
        }

    @Test
    fun `emergency without location sets error and opens no sheet`() =
        runTest {
            val location = FakeLocationProvider(DomainResult.Success(testLocation))
            val viewModel = viewModel(locationProvider = location)

            location.result = DomainResult.Failure(DomainError.LocationUnavailable)
            viewModel.onEmergency()

            assertEquals(DomainError.LocationUnavailable, viewModel.uiState.value.error)
            assertNull(viewModel.uiState.value.sheet)
        }

    @Test
    fun `retry loads points after error`() =
        runTest {
            val repository = FakePointRepository(DomainResult.Failure(DomainError.NoNetwork))
            val viewModel = viewModel(pointRepository = repository)
            assertEquals(DomainError.NoNetwork, viewModel.uiState.value.error)

            repository.result = nearbyOk(listOf(point("a", PointType.TOILET, 100)))
            viewModel.retry()

            assertNull(viewModel.uiState.value.error)
            assertEquals(
                listOf("a"),
                viewModel.uiState.value.points
                    .map { it.id },
            )
            assertEquals(2, repository.calls)
        }

    @Test
    fun `uiState flow emits loaded state`() =
        runTest {
            val viewModel = viewModel(pointRepository = FakePointRepository(nearbyOk(listOf(point("a", PointType.TOILET, 100)))))

            viewModel.uiState.test {
                assertEquals(listOf("a"), awaitItem().points.map { it.id })
                cancelAndIgnoreRemainingEvents()
            }
        }
}
