package com.fahad.wijha.core.geo

import com.fahad.wijha.core.model.Coordinates
import org.junit.Assert.assertEquals
import org.junit.Test

class DistanceTest {

    private val tolerance = 0.01

    private fun meters(fromLat: Double, fromLon: Double, toLat: Double, toLon: Double): Double =
        haversineDistanceMeters(
            from = Coordinates(fromLat, fromLon),
            to = Coordinates(toLat, toLon),
        )

    @Test
    fun `identical point has zero distance`() {
        assertEquals(0.0, meters(24.7136, 46.6753, 24.7136, 46.6753), tolerance)
    }

    @Test
    fun `one degree of latitude at the equator is about one hundred eleven kilometers`() {
        assertEquals(111_195.08, meters(0.0, 0.0, 1.0, 0.0), tolerance)
    }

    @Test
    fun `one degree of longitude at the equator equals one degree of latitude`() {
        assertEquals(
            meters(0.0, 0.0, 1.0, 0.0),
            meters(0.0, 0.0, 0.0, 1.0),
            tolerance,
        )
    }

    @Test
    fun `distance is symmetric`() {
        val forward = meters(51.5074, -0.1278, 40.7128, -74.0060)
        val backward = meters(40.7128, -74.0060, 51.5074, -0.1278)
        assertEquals(forward, backward, 1e-6)
    }

    @Test
    fun `distance between Riyadh and Jeddah matches reference`() {
        assertEquals(845_101.92, meters(24.7136, 46.6753, 21.4858, 39.1925), 1.0)
    }

    @Test
    fun `distance across the antimeridian takes the short way`() {
        assertEquals(22_239.02, meters(0.0, 179.9, 0.0, -179.9), tolerance)
    }

    @Test
    fun `distance across the antimeridian at a non zero latitude`() {
        assertEquals(109_505.74, meters(10.0, 179.5, 10.0, -179.5), 0.1)
    }

    @Test
    fun `crossing the antimeridian gives the same distance as the unwrapped longitude`() {
        val crossing = meters(0.0, 179.0, 0.0, -179.0)
        val unwrapped = meters(0.0, 179.0, 0.0, 181.0)
        assertEquals(222_390.16, crossing, 0.01)
        assertEquals(unwrapped, crossing, 1e-6)
    }

    @Test
    fun `distance between the poles is half the circumference`() {
        assertEquals(20_015_114.44, meters(90.0, 0.0, -90.0, 0.0), 0.5)
    }

    @Test
    fun `distance from the north pole to the equator is a quarter circumference`() {
        assertEquals(10_007_557.22, meters(90.0, 0.0, 0.0, 0.0), 0.5)
    }

    @Test
    fun `two points on the north pole are the same place`() {
        assertEquals(0.0, meters(90.0, 0.0, 90.0, 180.0), 1e-6)
    }

    @Test
    fun `crossing over the pole stays short`() {
        assertEquals(22_239.02, meters(89.9, 0.0, 89.9, 180.0), tolerance)
    }

    @Test
    fun `distance never grows beyond half the circumference`() {
        val antipodes = meters(24.7136, 46.6753, -24.7136, -133.3247)
        assertEquals(20_015_114.44, antipodes, 1.0)
    }

    @Test
    fun `distance is always positive`() {
        val scenarios = listOf(
            meters(0.0, 0.0, 0.0, 0.0),
            meters(-33.8688, 151.2093, -33.8688, -151.2093),
            meters(24.7136, 46.6753, 24.7743, 46.7386),
        )
        scenarios.forEach { distance -> assert(distance >= 0.0) { "negative distance: $distance" } }
    }

    @Test
    fun `short hop inside a city is a few kilometers`() {
        assertEquals(9_296.19, meters(24.7136, 46.6753, 24.7743, 46.7386), 0.1)
    }
}
