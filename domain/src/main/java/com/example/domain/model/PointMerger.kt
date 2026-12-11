package com.example.domain.model

/** Склейка точек из разных источников. Точки одного типа ближе 10 м считаются дублями. */
object PointMerger {
    const val DUPLICATE_RADIUS_M = 10.0

    /**
     * [points] передаются по приоритету: сначала более приоритетный источник.
     * Из группы дублей остается первая точка.
     */
    fun merge(points: List<Point>): List<Point> {
        val kept = mutableListOf<Point>()
        for (candidate in points) {
            val isDuplicate =
                kept.any { existing ->
                    existing.type == candidate.type &&
                        existing.location.distanceTo(candidate.location) < DUPLICATE_RADIUS_M
                }
            if (!isDuplicate) kept += candidate
        }
        return kept
    }
}
