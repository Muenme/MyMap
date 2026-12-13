package com.example.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface PointDao {
    @Upsert
    suspend fun upsertAll(points: List<CachedPointEntity>)

    @Query("SELECT * FROM cached_points")
    suspend fun getAll(): List<CachedPointEntity>
}
