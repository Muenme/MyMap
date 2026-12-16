package com.example.data.mapper

import com.example.data.remote.dto.ParseResponse
import com.example.data.remote.dto.PointDto
import com.example.domain.model.PointAttribute
import com.example.domain.model.PointType
import com.example.domain.model.SearchRadius
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MappersTest {
    private fun parseResponse(
        type: String? = "TOILET",
        attributes: List<String>? = listOf("FREE", "UNKNOWN_ATTR"),
        radius: Int? = null,
        fallback: Boolean? = null,
        llmLimited: Boolean? = null,
    ) = ParseResponse(
        intent = "FIND_POINT",
        type = type,
        attributes = attributes,
        radiusM = radius,
        profile = "DEFAULT",
        source = "rules",
        fallback = fallback,
        llmLimited = llmLimited,
    )

    @Test
    fun `parse maps known type and drops unknown attributes`() {
        val result = parseResponse().toDomain()
        assertEquals(PointType.TOILET, result.type)
        assertEquals(setOf(PointAttribute.FREE), result.attributes)
    }

    @Test
    fun `missing radius falls back to default`() {
        assertEquals(SearchRadius.DEFAULT, parseResponse(radius = null).toDomain().radius.meters)
    }

    @Test
    fun `radius is clamped to allowed range`() {
        assertEquals(SearchRadius.MAX, parseResponse(radius = 9000).toDomain().radius.meters)
        assertEquals(SearchRadius.MIN, parseResponse(radius = 10).toDomain().radius.meters)
    }

    @Test
    fun `null flags are treated as false`() {
        val result = parseResponse(fallback = null, llmLimited = null).toDomain()
        assertEquals(false, result.isFallback)
        assertEquals(false, result.isLlmLimited)
    }

    @Test
    fun `unknown type becomes null`() {
        assertNull(parseResponse(type = "SAUNA").toDomain().type)
    }

    @Test
    fun `point with unknown type is skipped`() {
        val dto =
            PointDto(
                id = "1",
                type = "SAUNA",
                name = "x",
                lat = 0.0,
                lng = 0.0,
                distanceM = 10.0,
                lastVerifiedAt = null,
            )
        assertNull(dto.toDomainOrNull())
    }

    @Test
    fun `distance is rounded to meters`() {
        val dto =
            PointDto(
                id = "1",
                type = "TOILET",
                name = "x",
                lat = 1.0,
                lng = 2.0,
                distanceM = 349.6,
                lastVerifiedAt = null,
            )
        assertEquals(350, requireNotNull(dto.toDomainOrNull()).distanceMeters)
    }

    @Test
    fun `point with null name maps without exception`() {
        val json =
            """{"id":"node/1","type":"TOILET","name":null,"lat":55.75,"lng":37.61,
                |"distance_m":100,"last_verified_at":null,"attributes":[],"source":"OSM"}
            """.trimMargin()
        val dto = Gson().fromJson(json, PointDto::class.java)
        val point = requireNotNull(dto.toDomainOrNull())
        assertEquals("", point.name)
    }
}
