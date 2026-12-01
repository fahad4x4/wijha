package com.fahad.wijha.core.geo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AngleTest {

    @Test
    fun `normalize keeps angles already in range`() {
        assertEquals(0.0, normalizeDegrees(0.0), 0.0)
        assertEquals(359.9, normalizeDegrees(359.9), 1e-9)
        assertEquals(180.0, normalizeDegrees(180.0), 1e-9)
    }

    @Test
    fun `normalize wraps full turns to zero`() {
        assertEquals(0.0, normalizeDegrees(360.0), 0.0)
        assertEquals(0.0, normalizeDegrees(720.0), 0.0)
        assertEquals(0.0, normalizeDegrees(-360.0), 0.0)
    }

    @Test
    fun `normalize wraps values above a full turn`() {
        assertEquals(1.0, normalizeDegrees(361.0), 1e-9)
        assertEquals(45.5, normalizeDegrees(765.5), 1e-9)
    }

    @Test
    fun `normalize wraps negative values`() {
        assertEquals(359.0, normalizeDegrees(-1.0), 1e-9)
        assertEquals(270.0, normalizeDegrees(-90.0), 1e-9)
        assertEquals(359.5, normalizeDegrees(-720.5), 1e-9)
    }

    @Test
    fun `normalize never returns negative zero`() {
        val reciprocal = 1.0 / normalizeDegrees(-0.0)
        assertEquals(Double.POSITIVE_INFINITY, reciprocal, 0.0)
        assertEquals(0.0, normalizeDegrees(-0.0), 0.0)
    }

    @Test
    fun `signed normalize keeps the shortest turn`() {
        assertEquals(90.0, normalizeSignedDegrees(90.0), 1e-9)
        assertEquals(-90.0, normalizeSignedDegrees(-90.0), 1e-9)
        assertEquals(-179.0, normalizeSignedDegrees(181.0), 1e-9)
        assertEquals(179.0, normalizeSignedDegrees(-181.0), 1e-9)
    }

    @Test
    fun `signed normalize maps one eighty to minus one eighty`() {
        assertEquals(-180.0, normalizeSignedDegrees(180.0), 1e-9)
        assertEquals(-180.0, normalizeSignedDegrees(-180.0), 1e-9)
        assertEquals(-180.0, normalizeSignedDegrees(540.0), 1e-9)
        assertEquals(-180.0, normalizeSignedDegrees(-540.0), 1e-9)
    }

    @Test
    fun `signed normalize wraps multi turn values`() {
        assertEquals(-179.0, normalizeSignedDegrees(541.0), 1e-9)
        assertEquals(5.0, normalizeSignedDegrees(1085.0), 1e-9)
    }

    @Test
    fun `relative angle is the turn from heading to bearing`() {
        assertEquals(45.0, relativeAngleDegrees(targetBearing = 90.0, deviceHeading = 45.0), 1e-9)
        assertEquals(-45.0, relativeAngleDegrees(targetBearing = 45.0, deviceHeading = 90.0), 1e-9)
        assertEquals(0.0, relativeAngleDegrees(targetBearing = 120.0, deviceHeading = 120.0), 1e-9)
    }

    @Test
    fun `relative angle crosses north without a jump`() {
        assertEquals(20.0, relativeAngleDegrees(targetBearing = 10.0, deviceHeading = 350.0), 1e-9)
        assertEquals(-20.0, relativeAngleDegrees(targetBearing = 350.0, deviceHeading = 10.0), 1e-9)
        assertEquals(-1.0, relativeAngleDegrees(targetBearing = 359.0, deviceHeading = 0.0), 1e-9)
        assertEquals(1.0, relativeAngleDegrees(targetBearing = 0.0, deviceHeading = 359.0), 1e-9)
    }

    @Test
    fun `relative angle of a half turn is minus one eighty`() {
        assertEquals(-180.0, relativeAngleDegrees(targetBearing = 0.0, deviceHeading = 180.0), 1e-9)
        assertEquals(-180.0, relativeAngleDegrees(targetBearing = 270.0, deviceHeading = 90.0), 1e-9)
    }

    @Test
    fun `relative angle tolerates out of range inputs`() {
        assertEquals(90.0, relativeAngleDegrees(targetBearing = 765.0, deviceHeading = -45.0), 1e-9)
        assertEquals(5.0, relativeAngleDegrees(targetBearing = 45.0, deviceHeading = 400.0), 1e-9)
        assertEquals(-90.0, relativeAngleDegrees(targetBearing = -90.0, deviceHeading = 720.0), 1e-9)
    }

    @Test
    fun `relative angle always falls between minus one eighty and one eighty`() {        var heading = 0.0
        while (heading < 360.0) {
            var bearing = 0.0
            while (bearing < 360.0) {
                val relative = relativeAngleDegrees(targetBearing = bearing, deviceHeading = heading)
                assertTrue(
                    "out of range: $relative for bearing $bearing heading $heading",
                    relative >= -180.0 && relative < 180.0,
                )
                bearing += 7.5
            }
            heading += 7.5
        }
    }

    @Test
    fun `dead zone snaps small angles to straight ahead`() {
        assertEquals(0.0, applyArrowDeadZone(relativeAngleDegrees = 0.0), 0.0)
        assertEquals(0.0, applyArrowDeadZone(relativeAngleDegrees = 1.5), 0.0)
        assertEquals(0.0, applyArrowDeadZone(relativeAngleDegrees = -2.9), 0.0)
        assertEquals(0.0, applyArrowDeadZone(relativeAngleDegrees = 3.0), 0.0)
        assertEquals(0.0, applyArrowDeadZone(relativeAngleDegrees = -3.0), 0.0)
    }

    @Test
    fun `dead zone leaves larger angles untouched`() {
        assertEquals(3.1, applyArrowDeadZone(relativeAngleDegrees = 3.1), 0.0)
        assertEquals(-3.1, applyArrowDeadZone(relativeAngleDegrees = -3.1), 0.0)
        assertEquals(-45.0, applyArrowDeadZone(relativeAngleDegrees = -45.0), 0.0)
        assertEquals(179.0, applyArrowDeadZone(relativeAngleDegrees = 179.0), 0.0)
        assertEquals(-179.0, applyArrowDeadZone(relativeAngleDegrees = -179.0), 0.0)
    }

    @Test
    fun `dead zone uses a custom width when given`() {
        assertEquals(0.0, applyArrowDeadZone(relativeAngleDegrees = 9.0, deadZoneDegrees = 10.0), 0.0)
        assertEquals(9.0, applyArrowDeadZone(relativeAngleDegrees = 9.0, deadZoneDegrees = 5.0), 0.0)
        assertEquals(0.0, applyArrowDeadZone(relativeAngleDegrees = -0.5, deadZoneDegrees = 0.5), 0.0)
    }

    @Test
    fun `dead zone keeps the arrow still while the target is ahead`() {
        val relative = relativeAngleDegrees(targetBearing = 102.0, deviceHeading = 100.0)
        assertEquals(0.0, applyArrowDeadZone(relative), 0.0)

        val outside = relativeAngleDegrees(targetBearing = 104.0, deviceHeading = 100.0)
        assertEquals(4.0, applyArrowDeadZone(outside), 1e-9)
    }
}
