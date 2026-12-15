package com.example.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.DomainResult
import com.example.domain.model.Point
import com.example.domain.model.SearchText
import com.example.domain.repository.LocationProvider
import com.example.domain.usecase.EmergencyToiletUseCase
import com.example.domain.usecase.SearchPointsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Экран поиска. Знает только domain: use cases и интерфейс геопозиции, без data. */
@HiltViewModel
class SearchViewModel
    @Inject
    constructor(
        private val searchPoints: SearchPointsUseCase,
        private val emergencyToilet: EmergencyToiletUseCase,
        private val locationProvider: LocationProvider,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
        val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

        private var lastRequest: Request? = null
        private var job: Job? = null

        fun search(rawText: String) {
            if (SearchText.from(rawText) == null) {
                job?.cancel()
                _uiState.value = SearchUiState.Idle
                return
            }
            launchRequest(Request.Text(rawText))
        }

        /** Вход из карты по кнопке «Хочу в туалет». Загружает ближайшие туалеты один раз на вход на экран. */
        fun startEmergency() {
            if (_uiState.value != SearchUiState.Idle) return
            launchRequest(Request.Emergency)
        }

        fun retry() {
            lastRequest?.let { launchRequest(it) }
        }

        private fun launchRequest(request: Request) {
            lastRequest = request
            job?.cancel()
            job =
                viewModelScope.launch {
                    _uiState.value = SearchUiState.Loading
                    _uiState.value =
                        when (request) {
                            is Request.Text -> loadByText(request.raw)
                            Request.Emergency -> loadEmergency()
                        }
                }
        }

        private suspend fun loadByText(raw: String): SearchUiState {
            val location =
                when (val result = locationProvider.currentLocation()) {
                    is DomainResult.Failure -> return SearchUiState.Error(result.error)
                    is DomainResult.Success -> result.data
                }
            return when (val result = searchPoints(raw, location)) {
                is DomainResult.Failure -> SearchUiState.Error(result.error)
                is DomainResult.Success -> result.data.points.toState(result.data.isFromCache)
            }
        }

        private suspend fun loadEmergency(): SearchUiState =
            when (val result = emergencyToilet()) {
                is DomainResult.Failure -> SearchUiState.Error(result.error)
                is DomainResult.Success -> result.data.points.toState(result.data.isFromCache)
            }

        private fun List<Point>.toState(isFromCache: Boolean): SearchUiState =
            if (isEmpty()) SearchUiState.Empty else SearchUiState.Content(this, isFromCache)

        private sealed interface Request {
            data class Text(
                val raw: String,
            ) : Request

            data object Emergency : Request
        }
    }
