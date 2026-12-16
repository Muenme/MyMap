package com.example.domain.model

import org.junit.Assert
import org.junit.Assert.assertEquals
import org.junit.Test

class PointMergerTest {
    private fun p(
        id: String,
        type: PointType,
        lat: Double,
        source: PointSource,
    ) = Point(
        id = id,
        type = type,
        name = id,
        location = GeoPoint(lat, 37.6),
        distanceMeters = 0,
        lastVerifiedAt = null,
        source = source,
    )

    @Test
    fun `duplicate of same type within 10 m is removed, server point wins`() {
        val result =
            PointMerger.merge(
                listOf(
                    p("server", PointType.TOILET, 55.0, PointSource.SERVER),
                    p("osm", PointType.TOILET, 55.00005, PointSource.OSM), // около 5 м
                ),
            )
        assertEquals(listOf("server"), result.map { it.id })
    }

    @Test
    fun `different type at the same place is kept`() {
        val result =
            PointMerger.merge(
                listOf(
                    p("server", PointType.TOILET, 55.0, PointSource.SERVER),
                    p("osm", PointType.BENCH, 55.00005, PointSource.OSM),
                ),
            )
        assertEquals(2, result.size)
    }

    @Test
    fun `same type farther than 10 m is kept`() {
        val result =
            PointMerger.merge(
                listOf(
                    p("server", PointType.TOILET, 55.0, PointSource.SERVER),
                    p("osm", PointType.TOILET, 55.0005, PointSource.OSM), // около 55 м
                ),
            )
        assertEquals(2, result.size)
    }

    @Test
    fun `empty list returns empty list`() {
        Assert.assertTrue(PointMerger.merge(emptyList()).isEmpty())
    }

    @Test
    fun `chain of duplicates keeps only the first point`() {
        val result =
            PointMerger.merge(
                listOf(
                    p("a", PointType.TOILET, 55.0, PointSource.SERVER),
                    p("b", PointType.TOILET, 55.00003, PointSource.OSM), // около 3 м от a
                    p("c", PointType.TOILET, 55.00006, PointSource.OSM), // около 7 м от a
                ),
            )
        assertEquals(listOf("a"), result.map { it.id })
    }
}
