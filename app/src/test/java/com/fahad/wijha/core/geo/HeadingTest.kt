package com.fahad.wijha.core.geo

import org.junit.Assert.assertEquals
import org.junit.Test

class HeadingTest {

    @Test
    fun `compass heading is used while standing still`() {
        val heading = movementHeadingDegrees(
            compassHeadingDegrees = 120.0,
            movementBearingDegrees = 250.0,
            speedMetersPerSecond = 0.0,
        )
        assertEquals(120.0, heading, 1e-9)
    }

    @Test
    fun `compass heading is used below the speed threshold`() {
        val heading = movementHeadingDegrees(
            compassHeadingDegrees = 120.0,
            movementBearingDegrees = 250.0,
            speedMetersPerSecond = 2.9,
        )
        assertEquals(120.0, heading, 1e-9)
    }

    @Test
    fun `movement bearing wins at the speed threshold`() {
        val heading = movementHeadingDegrees(
            compassHeadingDegrees = 120.0,
            movementBearingDegrees = 250.0,
            speedMetersPerSecond = 3.0,
        )
        assertEquals(250.0, heading, 1e-9)
    }

    @Test
    fun `movement bearing wins above the speed threshold`() {
        val heading = movementHeadingDegrees(
            compassHeadingDegrees = 120.0,
            movementBearingDegrees = 250.0,
            speedMetersPerSecond = 12.0,
        )
        assertEquals(250.0, heading, 1e-9)
    }

    @Test
    fun `missing movement bearing falls back to the compass`() {
        val heading = movementHeadingDegrees(
            compassHeadingDegrees = 120.0,
            movementBearingDegrees = null,
            speedMetersPerSecond = 12.0,
        )
        assertEquals(120.0, heading, 1e-9)
    }

    @Test
    fun `compass heading is normalized`() {
        assertEquals(
            350.0,
            movementHeadingDegrees(
                compassHeadingDegrees = -10.0,
                movementBearingDegrees = null,
                speedMetersPerSecond = 0.0,
            ),
            1e-9,
        )
        assertEquals(
            0.0,
            movementHeadingDegrees(
                compassHeadingDegrees = 720.0,
                movementBearingDegrees = null,
                speedMetersPerSecond = 0.0,
            ),
            1e-9,
        )
    }

    @Test
    fun `movement bearing is normalized`() {
        assertEquals(
            10.0,
            movementHeadingDegrees(
                compassHeadingDegrees = 0.0,
                movementBearingDegrees = 370.0,
                speedMetersPerSecond = 10.0,
            ),
            1e-9,
        )
    }

    @Test
    fun `custom speed threshold is honoured`() {
        assertEquals(
            120.0,
            movementHeadingDegrees(120.0, 250.0, 4.0, minSpeedMetersPerSecond = 5.0),
            1e-9,
        )
        assertEquals(
            250.0,
            movementHeadingDegrees(120.0, 250.0, 5.0, minSpeedMetersPerSecond = 5.0),
            1e-9,
        )
    }
}
