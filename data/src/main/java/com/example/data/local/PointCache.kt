package com.example.data.local

import com.example.domain.model.GeoPoint
import com.example.domain.model.Point
import com.example.domain.model.PointSource
import com.example.domain.model.PointType
import kotlin.math.roundToInt

/** Кеш точек на телефоне. Используется, когда все источники недоступны. */
class PointCache(private val dao: PointDao) {

    suspend fun save(points: List<Point>) {
        val now = System.currentTimeMillis()
        dao.upsertAll(
            points.map { point ->
                CachedPointEntity(
                    id = point.id,
                    type = point.type.name,
                    name = point.name,
                    lat = point.location.lat,
                    lng = point.location.lng,
                    source = point.source.name,
                    lastVerifiedAt = point.lastVerifiedAt,
                    cachedAt = now,
                )
            },
        )
        //Логи
        android.util.Log.d("CacheCheck", "save: ${points.size} points")
    }
    /** Точки из кеша в радиусе [radiusM] от [origin], расстояние пересчитывается от текущей позиции. */
    suspend fun nearby(origin: GeoPoint, radiusM: Double): List<Point> {
        val all = dao.getAll()
        //Логи
        android.util.Log.d("CacheCheck", "db rows: ${all.size}")
        return all
            .map { it.toDomain() }
            .map { point -> point.copy(distanceMeters = point.location.distanceTo(origin).roundToInt()) }
            .filter { it.distanceMeters <= radiusM }
            .sortedBy { it.distanceMeters }
    }

    private fun CachedPointEntity.toDomain(): Point = Point(
        id = id,
        type = PointType.valueOf(type),
        name = name,
        location = GeoPoint(lat, lng),
        distanceMeters = 0,
        lastVerifiedAt = lastVerifiedAt,
        source = PointSource.valueOf(source),
    )
}