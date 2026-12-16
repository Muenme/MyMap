package com.example.presentation.map

import com.example.domain.model.DomainError
import com.example.domain.model.GeoPoint
import com.example.domain.model.Point
import com.example.domain.model.PointType

/** Состояние экрана карты. Фильтр по типу применяется к уже загруженным точкам, без запроса к сети. */
data class MapUiState(
    val isLoading: Boolean = false,
    val userLocation: GeoPoint? = null,
    val points: List<Point> = emptyList(),
    val isFromCache: Boolean = false,
    val selectedType: PointType? = null,
    val error: DomainError? = null,
    val sheet: MapSheet? = null,
) {
    /** Точки, которые видны на карте с учетом выбранного фильтра. */
    val visiblePoints: List<Point>
        get() = selectedType?.let { type -> points.filter { it.type == type } } ?: points
}

/** Содержимое нижней панели. null означает, что панель закрыта. */
sealed interface MapSheet {
    /** Карточка одной точки, открывается по нажатию на маркер. */
    data class Single(
        val point: Point,
    ) : MapSheet

    /** Список ближайших туалетов, открывается кнопкой «Хочу в туалет». */
    data class Toilets(
        val points: List<Point>,
    ) : MapSheet
}
