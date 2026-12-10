package com.example.data.mapper

import com.example.data.remote.OverpassElement
import com.example.domain.model.GeoPoint
import com.example.domain.model.Point
import com.example.domain.model.PointSource
import com.example.domain.model.PointType
import kotlin.math.roundToInt

private const val DEFAULT_NAME = "Без названия"

/**
 * Узел OSM в точку домена. Пеленальные столики и пандусы в OSM размечены слабо,
 * поэтому в MVP из OSM берем только туалеты, лавки, урны и питьевую воду.
 */
fun OverpassElement.toDomainOrNull(origin: GeoPoint): Point? {
    if (type != "node") return null
    val nodeId = id ?: return null
    val nodeLat = lat ?: return null
    val nodeLon = lon ?: return null
    val pointType = when (tags?.get("amenity")) {
        "toilets" -> PointType.TOILET
        "bench" -> PointType.BENCH
        "waste_basket" -> PointType.TRASH_BIN
        "drinking_water" -> PointType.DRINKING_WATER
        else -> return null
    }
    val location = GeoPoint(nodeLat, nodeLon)
    return Point(
        id = "osm-node-$nodeId",
        type = pointType,
        name = tags?.get("name") ?: DEFAULT_NAME,
        location = location,
        distanceMeters = location.distanceTo(origin).roundToInt(),
        lastVerifiedAt = null,
        source = PointSource.OSM,
    )
}