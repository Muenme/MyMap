package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Точка в локальном кеше. Тип и источник хранятся как имена enum. */
@Entity(tableName = "cached_points")
data class CachedPointEntity(
    @PrimaryKey val id: String,
    val type: String,
    val name: String,
    val lat: Double,
    val lng: Double,
    val source: String,
    val lastVerifiedAt: String?,
    val cachedAt: Long,
)
