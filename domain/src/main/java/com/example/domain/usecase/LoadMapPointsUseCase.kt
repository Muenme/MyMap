package com.example.domain.usecase

import com.example.domain.model.DomainResult
import com.example.domain.model.GeoPoint
import com.example.domain.model.NearbyPoints
import com.example.domain.model.SearchRadius
import com.example.domain.repository.PointRepository

/**
 * Точки для карты: все типы в радиусе, без разбора текста.
 * Фильтр по типу карта применяет сама к уже загруженному списку.
 */
class LoadMapPointsUseCase(
    private val pointRepository: PointRepository,
) {
    suspend operator fun invoke(
        location: GeoPoint,
        radius: SearchRadius = SearchRadius(SearchRadius.DEFAULT),
    ): DomainResult<NearbyPoints> = pointRepository.nearby(location, radius)
}