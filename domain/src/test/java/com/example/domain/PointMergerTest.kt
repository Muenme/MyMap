package com.example.domain.model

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
    fun `distance between 0_001 degrees of latitude is about 111 m`() {
        val d = GeoPoint(55.0, 37.0).distanceTo(GeoPoint(55.001, 37.0))
        assertEquals(111.2, d, 1.0)
    }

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
}
