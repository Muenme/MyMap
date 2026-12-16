package com.example.data.local

import com.example.domain.model.GeoPoint
import com.example.domain.model.Point
import com.example.domain.model.PointSource
import com.example.domain.model.PointType
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PointCacheTest {
    private val dao = mockk<PointDao>()
    private val cache = PointCache(dao)
    private val origin = GeoPoint(lat = 55.75, lng = 37.61)

    private fun entity(
        id: String,
        lat: Double,
        type: String = "TOILET",
        source: String = "SERVER",
    ) = CachedPointEntity(
        id = id,
        type = type,
        name = "Точка $id",
        lat = lat,
        lng = origin.lng,
        source = source,
        lastVerifiedAt = null,
        cachedAt = 0L,
    )

    private fun point(
        id: String,
        type: PointType,
        lat: Double,
    ) = Point(
        id = id,
        type = type,
        name = "Точка $id",
        location = GeoPoint(lat, origin.lng),
        distanceMeters = 0,
        lastVerifiedAt = "2026-01-01T00:00:00Z",
        source = PointSource.OSM,
    )

    @Test
    fun `save writes point fields to cache entity`() {
        runBlocking {
            val saved = slot<List<CachedPointEntity>>()
            coEvery { dao.upsertAll(capture(saved)) } just Runs

            cache.save(listOf(point("node/1", PointType.BENCH, origin.lat)))

            val entity = saved.captured.single()
            assertEquals("node/1", entity.id)
            assertEquals("BENCH", entity.type)
            assertEquals("OSM", entity.source)
            assertEquals(origin.lat, entity.lat, 0.0)
            assertEquals("2026-01-01T00:00:00Z", entity.lastVerifiedAt)
        }
    }

    @Test
    fun `save with empty list upserts empty list and calls nothing else`() {
        runBlocking {
            coEvery { dao.upsertAll(any()) } just Runs

            cache.save(emptyList())

            coVerify(exactly = 1) { dao.upsertAll(emptyList()) }
        }
    }

    @Test
    fun `nearby keeps points within radius sorted by recalculated distance`() {
        runBlocking {
            coEvery { dao.getAll() } returns
                listOf(
                    entity("far", lat = 55.76),
                    entity("near", lat = 55.751),
                    entity("here", lat = origin.lat),
                )

            val result = cache.nearby(origin, 500.0)

            assertEquals(listOf("here", "near"), result.map { it.id })
            assertEquals(0, result[0].distanceMeters)
            assertTrue(result[1].distanceMeters in 109..113)
        }
    }

    @Test
    fun `nearby returns empty list when cache is empty`() {
        runBlocking {
            coEvery { dao.getAll() } returns emptyList()

            assertTrue(cache.nearby(origin, 5000.0).isEmpty())
        }
    }

    @Test
    fun `nearby restores type and source from enum names`() {
        runBlocking {
            coEvery { dao.getAll() } returns listOf(entity("a", lat = origin.lat, type = "RAMP", source = "OSM"))

            val result = cache.nearby(origin, 500.0).single()

            assertEquals(PointType.RAMP, result.type)
            assertEquals(PointSource.OSM, result.source)
        }
    }
}
