package com.example.domain.usecase

import com.example.domain.model.DomainError
import com.example.domain.model.DomainResult
import com.example.domain.model.GeoPoint
import com.example.domain.model.ParsedSearch
import com.example.domain.model.SearchRadius
import com.example.domain.model.SearchResult
import com.example.domain.model.SearchText
import com.example.domain.repository.PointRepository
import com.example.domain.repository.SearchRepository

/**
 * Поиск по тексту: валидация, разбор запроса на сервере,
 * загрузка точек из источников и фильтрация по типу на клиенте.
 * Если сервер недоступен, показываются ближайшие точки из кеша без разбора запроса.
 */
class SearchPointsUseCase(
    private val searchRepository: SearchRepository,
    private val pointRepository: PointRepository,
) {
    suspend operator fun invoke(
        rawText: String,
        location: GeoPoint,
    ): DomainResult<SearchResult> {
        val text =
            SearchText.from(rawText)
                ?: return DomainResult.Failure(DomainError.InvalidInput("Введите от 1 до 500 символов"))

        val parsed =
            when (val result = searchRepository.parse(text)) {
                is DomainResult.Success -> result.data
                is DomainResult.Failure -> {
                    if (result.error.isOffline()) return searchOffline(location)
                    return result
                }
            }

        val nearby =
            when (val result = pointRepository.nearby(location, parsed.radius)) {
                is DomainResult.Failure -> return result
                is DomainResult.Success -> result.data
            }

        // Fallback: запрос не распознан, фильтры по типу и атрибутам не применяются.
        val type = if (parsed.isFallback) null else parsed.type
        val attributes = if (parsed.isFallback) emptySet() else parsed.attributes

        val filtered =
            nearby.points
                .filter { type == null || it.type == type }
                .filter { point -> attributes.all { it in point.attributes } }
                .sortedBy { it.distanceMeters }

        return DomainResult.Success(
            SearchResult(parsed = parsed, points = filtered, isFromCache = nearby.isFromCache),
        )
    }

    /** Офлайн: разбор запроса недоступен, поэтому берутся ближайшие точки из кеша без фильтра по типу. */
    private suspend fun searchOffline(location: GeoPoint): DomainResult<SearchResult> {
        val radius = SearchRadius(SearchRadius.DEFAULT)
        val nearby =
            when (val result = pointRepository.nearby(location, radius)) {
                is DomainResult.Failure -> return result
                is DomainResult.Success -> result.data
            }

        val fallback =
            ParsedSearch(
                type = null,
                attributes = emptySet(),
                radius = radius,
                isFallback = true,
                isLlmLimited = false,
            )

        return DomainResult.Success(
            SearchResult(
                parsed = fallback,
                points = nearby.points.sortedBy { it.distanceMeters },
                isFromCache = nearby.isFromCache,
            ),
        )
    }
}

/** Ошибки, при которых сервер недоступен и можно попробовать кеш. */
private fun DomainError.isOffline(): Boolean =
    this == DomainError.NoNetwork || this == DomainError.Timeout