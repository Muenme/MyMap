package com.example.domain.model

/** Точки рядом и признак того, что они взяты из кеша (сети нет или все источники недоступны). */
data class NearbyPoints(
    val points: List<Point>,
    val isFromCache: Boolean,
)
