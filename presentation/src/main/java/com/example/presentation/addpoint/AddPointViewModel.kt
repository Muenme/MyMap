package com.example.presentation.addpoint

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.DomainResult
import com.example.domain.model.GeoPoint
import com.example.domain.repository.LocationProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Экран «Добавить точку»: нужна только геопозиция для мини-карты. Сохранения нет (MVP). */
@HiltViewModel
class AddPointViewModel
    @Inject
    constructor(
        private val locationProvider: LocationProvider,
    ) : ViewModel() {
        private val _location = MutableStateFlow<GeoPoint?>(null)
        val location: StateFlow<GeoPoint?> = _location.asStateFlow()

        init {
            viewModelScope.launch {
                val result = locationProvider.currentLocation()
                if (result is DomainResult.Success) {
                    _location.value = result.data
                }
            }
        }
    }
