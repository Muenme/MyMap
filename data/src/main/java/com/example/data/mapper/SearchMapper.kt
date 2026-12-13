package com.example.data.mapper

import com.example.data.remote.dto.ParseResponse
import com.example.domain.model.ParsedSearch
import com.example.domain.model.PointAttribute
import com.example.domain.model.PointType
import com.example.domain.model.SearchRadius

fun ParseResponse.toDomain(): ParsedSearch =
    ParsedSearch(
        type = enumValueOrNull<PointType>(type),
        attributes =
            attributes
                .orEmpty()
                .mapNotNull { enumValueOrNull<PointAttribute>(it) }
                .toSet(),
        radius =
            SearchRadius(
                (radiusM ?: SearchRadius.DEFAULT).coerceIn(SearchRadius.MIN, SearchRadius.MAX),
            ),
        isFallback = fallback ?: false,
        isLlmLimited = llmLimited ?: false,
    )
