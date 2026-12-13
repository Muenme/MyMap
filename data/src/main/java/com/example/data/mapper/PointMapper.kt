package com.example.data.mapper

import com.example.data.remote.dto.PointDto
import com.example.domain.model.GeoPoint
import com.example.domain.model.Point
import com.example.domain.model.PointAttribute
import com.example.domain.model.PointSource
import com.example.domain.model.PointType
import kotlin.math.roundToInt

/** Возвращает null для неизвестного типа. Такая точка в список не попадает. */
fun PointDto.toDomainOrNull(): Point? {
    val pointType = enumValueOrNull<PointType>(type) ?: return null
    return Point(
        id = id,
        type = pointType,
        name = name.orEmpty(),
        location = GeoPoint(lat = lat, lng = lng),
        distanceMeters = distanceM.roundToInt(),
        lastVerifiedAt = lastVerifiedAt,
        source = if (this.source == "OSM") PointSource.OSM else PointSource.SERVER,
        attributes =
            attributes
                .orEmpty()
                .mapNotNull { raw -> runCatching { PointAttribute.valueOf(raw) }.getOrNull() }
                .toSet(),
    )
}
