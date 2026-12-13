package com.example.presentation.search

import com.example.domain.model.DomainError
import com.example.domain.model.Point

/** Состояния экрана поиска. */
sealed interface SearchUiState {
    /** Запрос еще не отправляли: показываем подсказку. */
    data object Idle : SearchUiState

    data object Loading : SearchUiState

    data class Content(
        val points: List<Point>,
        val isFromCache: Boolean,
    ) : SearchUiState

    data object Empty : SearchUiState

    data class Error(
        val error: DomainError,
    ) : SearchUiState
}
