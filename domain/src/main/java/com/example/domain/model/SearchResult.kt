package com.example.domain.model

/** Разобранный запрос и найденные точки, отсортированные по расстоянию. */
data class SearchResult(
    val parsed: ParsedSearch,
    val points: List<Point>,
)
