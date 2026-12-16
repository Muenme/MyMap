package com.example.presentation.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.DomainResult
import com.example.domain.model.Point
import com.example.domain.model.PointType
import com.example.domain.repository.LocationProvider
import com.example.domain.usecase.EmergencyToiletUseCase
import com.example.domain.usecase.LoadMapPointsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Экран карты. Знает только domain: use cases и интерфейс геопозиции. */
@HiltViewModel
class MapViewModel
    @Inject
    constructor(
        private val loadMapPoints: LoadMapPointsUseCase,
        private val emergencyToilet: EmergencyToiletUseCase,
        private val locationProvider: LocationProvider,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(MapUiState())
        val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

        private var loadJob: Job? = null

        init {
            loadPoints()
        }

        fun retry() {
            loadPoints()
        }

        /** Нажатие на фильтр: первое нажатие выбирает тип, повторное снимает выбор. */
        fun onTypeSelected(type: PointType) {
            _uiState.update { state ->
                state.copy(selectedType = if (state.selectedType == type) null else type)
            }
        }

        fun onMarkerClick(point: Point) {
            _uiState.update { it.copy(sheet = MapSheet.Single(point)) }
        }

        fun onSheetDismiss() {
            _uiState.update { it.copy(sheet = null) }
        }

        /** Кнопка «Хочу в туалет»: та же логика, что на экране поиска. */
        fun onEmergency() {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true, error = null) }
                val result = emergencyToilet()
                _uiState.update { state ->
                    when (result) {
                        is DomainResult.Failure -> state.copy(isLoading = false, error = result.error)
                        is DomainResult.Success ->
                            state.copy(
                                isLoading = false,
                                sheet = MapSheet.Toilets(result.data.points),
                            )
                    }
                }
            }
        }

        private fun loadPoints() {
            loadJob?.cancel()
            loadJob =
                viewModelScope.launch {
                    _uiState.update { it.copy(isLoading = true, error = null) }

                    val location =
                        when (val result = locationProvider.currentLocation()) {
                            is DomainResult.Failure -> {
                                _uiState.update { it.copy(isLoading = false, error = result.error) }
                                return@launch
                            }
                            is DomainResult.Success -> result.data
                        }
                    _uiState.update { it.copy(userLocation = location) }

                    val result = loadMapPoints(location)
                    _uiState.update { state ->
                        when (result) {
                            is DomainResult.Failure -> state.copy(isLoading = false, error = result.error)
                            is DomainResult.Success ->
                                state.copy(
                                    isLoading = false,
                                    points = result.data.points,
                                    isFromCache = result.data.isFromCache,
                                )
                        }
                    }
                }
        }
    }
