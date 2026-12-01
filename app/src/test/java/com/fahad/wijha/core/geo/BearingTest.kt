package com.fahad.wijha.core.geo

import com.fahad.wijha.core.model.Coordinates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BearingTest {

    private fun bearing(fromLat: Double, fromLon: Double, toLat: Double, toLon: Double): Double =
        initialBearingDegrees(
            from = Coordinates(fromLat, fromLon),
            to = Coordinates(toLat, toLon),
        )

    @Test
    fun `straight north is zero degrees`() {
        assertEquals(0.0, bearing(0.0, 0.0, 1.0, 0.0), 1e-9)
    }

    @Test
    fun `straight east is ninety degrees`() {
        assertEquals(90.0, bearing(0.0, 0.0, 0.0, 1.0), 1e-9)
    }

    @Test
    fun `straight south is one hundred eighty degrees`() {
        assertEquals(180.0, bearing(1.0, 0.0, 0.0, 0.0), 1e-9)
    }

    @Test
    fun `straight west is two hundred seventy degrees`() {
        assertEquals(270.0, bearing(0.0, 0.0, 0.0, -1.0), 1e-9)
    }

    @Test
    fun `heading east across the antimeridian is ninety degrees`() {
        assertEquals(90.0, bearing(0.0, 179.0, 0.0, -179.0), 1e-9)
    }

    @Test
    fun `heading west across the antimeridian is two hundred seventy degrees`() {
        assertEquals(270.0, bearing(0.0, -179.0, 0.0, 179.0), 1e-9)
    }

    @Test
    fun `crossing over the pole points north`() {
        assertEquals(0.0, bearing(89.9, 0.0, 89.9, 180.0), 1e-6)
    }

    @Test
    fun `same point yields zero`() {
        assertEquals(0.0, bearing(24.7136, 46.6753, 24.7136, 46.6753), 1e-9)
    }

    @Test
    fun `Riyadh to Jeddah matches reference`() {
        assertEquals(246.3796, bearing(24.7136, 46.6753, 21.4858, 39.1925), 1e-3)
    }

    @Test
    fun `Jeddah to Riyadh matches reference`() {
        assertEquals(63.4392, bearing(21.4858, 39.1925, 24.7136, 46.6753), 1e-3)
    }

    @Test
    fun `London to Paris matches reference`() {
        assertEquals(148.1156, bearing(51.5074, -0.1278, 48.8566, 2.3522), 1e-3)
    }

    @Test
    fun `New York to London matches reference`() {
        assertEquals(51.2126, bearing(40.7128, -74.0060, 51.5074, -0.1278), 1e-3)
    }

    @Test
    fun `bearing always falls in the zero until three sixty range`() {
        val points = listOf(
            Coordinates(0.0, 0.0) to Coordinates(0.0, -0.0001),
            Coordinates(-90.0, 0.0) to Coordinates(90.0, 10.0),
            Coordinates(24.7136, 46.6753) to Coordinates(-33.8688, 151.2093),
            Coordinates(45.0, 179.9999) to Coordinates(45.0, -179.9999),
        )
        points.forEach { (from, to) ->
            val degrees = initialBearingDegrees(from, to)
            assertTrue("out of range: $degrees", degrees >= 0.0 && degrees < 360.0)
        }
    }

    @Test
    fun `north pole to a lower latitude points south`() {
        assertEquals(180.0, bearing(90.0, 0.0, 0.0, 0.0), 1e-9)
    }
}
