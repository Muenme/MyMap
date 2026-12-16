package com.example.domain

import com.example.domain.fake.testLocation
import com.example.domain.model.GeoPoint
import org.junit.Assert
import org.junit.Test

class GeoPointTest {
    @Test
    fun `distance to the same point is zero`() {
        Assert.assertEquals(0.0, testLocation.distanceTo(testLocation), 0.0001)
    }

    @Test
    fun `0_001 degrees of latitude is about 111 m`() {
        val d = GeoPoint(55.0, 37.0).distanceTo(GeoPoint(55.001, 37.0))
        Assert.assertEquals(111.2, d, 1.0)
    }

    @Test
    fun `0_001 degrees of longitude at 60 degrees is about 55 m`() {
        val d = GeoPoint(60.0, 30.0).distanceTo(GeoPoint(60.0, 30.001))
        Assert.assertEquals(55.6, d, 1.0)
    }

    @Test
    fun `distance is symmetric`() {
        val a = GeoPoint(lat = 55.75, lng = 37.61)
        val b = GeoPoint(lat = 55.76, lng = 37.62)
        Assert.assertEquals(a.distanceTo(b), b.distanceTo(a), 0.0001)
    }
}
