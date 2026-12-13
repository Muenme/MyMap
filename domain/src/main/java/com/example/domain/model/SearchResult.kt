package com.example.domain.model

/** Разобранный запрос, найденные точки и признак кеша. */
data class SearchResult(
    val parsed: ParsedSearch,
    val points: List<Point>,
    val isFromCache: Boolean,
)
