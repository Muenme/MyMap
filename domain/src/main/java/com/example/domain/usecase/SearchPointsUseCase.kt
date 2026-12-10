package com.example.domain.usecase

import com.example.domain.model.DomainError
import com.example.domain.model.DomainResult
import com.example.domain.model.GeoPoint
import com.example.domain.model.SearchResult
import com.example.domain.model.SearchText
import com.example.domain.repository.PointRepository
import com.example.domain.repository.SearchRepository

/**
 * Поиск по тексту: валидация, разбор запроса на сервере,
 * загрузка точек из источников и фильтрация по типу на клиенте.
 */
class SearchPointsUseCase(
    private val searchRepository: SearchRepository,
    private val pointRepository: PointRepository,
) {
    suspend operator fun invoke(rawText: String, location: GeoPoint): DomainResult<SearchResult> {
        val text = SearchText.from(rawText)
            ?: return DomainResult.Failure(DomainError.InvalidInput("Введите от 1 до 500 символов"))

        val parsed = when (val result = searchRepository.parse(text)) {
            is DomainResult.Failure -> return result
            is DomainResult.Success -> result.data
        }

        val nearby = when (val result = pointRepository.nearby(location, parsed.radius)) {
            is DomainResult.Failure -> return result
            is DomainResult.Success -> result.data
        }

        // Fallback: запрос не распознан, показываем все точки рядом без фильтра по типу.
        val type = if (parsed.isFallback) null else parsed.type
        val filtered = nearby.points
            .filter { type == null || it.type == type }
            .sortedBy { it.distanceMeters }

        return DomainResult.Success(
            SearchResult(parsed = parsed, points = filtered, isFromCache = nearby.isFromCache),
        )
    }
}