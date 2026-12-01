package com.fahad.wijha.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PositionFixTest {

    @Test
    fun `coordinates are exposed as a value object`() {
        val fix = PositionFix(latitude = 24.7136, longitude = 46.6753, accuracyMeters = 4.0)
        assertEquals(Coordinates(24.7136, 46.6753), fix.coordinates)
    }

    @Test
    fun `speed defaults to zero and bearing to unknown`() {
        val fix = PositionFix(latitude = 0.0, longitude = 0.0, accuracyMeters = 10.0)
        assertEquals(0.0, fix.speedMetersPerSecond, 0.0)
        assertNull(fix.bearingDegrees)
    }

    @Test
    fun `motion values are kept when the provider reports them`() {
        val fix = PositionFix(
            latitude = 24.7136,
            longitude = 46.6753,
            accuracyMeters = 3.5,
            speedMetersPerSecond = 14.2,
            bearingDegrees = 271.0,
        )
        assertEquals(3.5, fix.accuracyMeters, 0.0)
        assertEquals(14.2, fix.speedMetersPerSecond, 0.0)
        assertEquals(271.0, fix.bearingDegrees!!, 0.0)
    }
}
