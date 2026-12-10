package com.example.data.mapper

import com.example.data.remote.OverpassElement
import com.example.domain.model.GeoPoint
import com.example.domain.model.PointSource
import com.example.domain.model.PointType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OverpassMapperTest {

    private val origin = GeoPoint(55.7558, 37.6173)

    @Test
    fun `toilet node maps to TOILET with OSM source`() {
        val element = OverpassElement(
            type = "node", id = 42L, lat = 55.7558, lon = 37.6173,
            tags = mapOf("amenity" to "toilets", "name" to "Тест"),
        )
        val point = requireNotNull(element.toDomainOrNull(origin))
        assertEquals(PointType.TOILET, point.type)
        assertEquals(PointSource.OSM, point.source)
        assertEquals("osm-node-42", point.id)
        assertEquals(0, point.distanceMeters)
    }

    @Test
    fun `way and unknown amenity are skipped`() {
        val way = OverpassElement("way", 1L, 55.0, 37.0, mapOf("amenity" to "toilets"))
        val sauna = OverpassElement("node", 2L, 55.0, 37.0, mapOf("amenity" to "sauna"))
        assertNull(way.toDomainOrNull(origin))
        assertNull(sauna.toDomainOrNull(origin))
    }
}