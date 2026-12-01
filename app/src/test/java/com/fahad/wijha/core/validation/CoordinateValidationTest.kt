package com.fahad.wijha.core.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoordinateValidationTest {

    @Test
    fun `ordinary coordinates are valid`() {
        assertTrue(validateCoordinates(24.7136, 46.6753).isEmpty())
        assertTrue(validateCoordinates(-33.8688, 151.2093).isEmpty())
        assertTrue(validateCoordinates(0.0, 0.0).isEmpty())
    }

    @Test
    fun `range limits are inclusive`() {
        assertTrue(validateCoordinates(90.0, 180.0).isEmpty())
        assertTrue(validateCoordinates(-90.0, -180.0).isEmpty())
        assertTrue(validateCoordinates(90.0, -180.0).isEmpty())
        assertTrue(validateCoordinates(-90.0, 180.0).isEmpty())
    }

    @Test
    fun `latitude beyond the poles is rejected`() {
        assertEquals(
            listOf(CoordinateError.LatitudeOutOfRange),
            validateCoordinates(90.0000001, 46.6753),
        )
        assertEquals(
            listOf(CoordinateError.LatitudeOutOfRange),
            validateCoordinates(-90.5, 46.6753),
        )
    }

    @Test
    fun `longitude beyond the antimeridian is rejected`() {
        assertEquals(
            listOf(CoordinateError.LongitudeOutOfRange),
            validateCoordinates(24.7136, 180.0000001),
        )
        assertEquals(
            listOf(CoordinateError.LongitudeOutOfRange),
            validateCoordinates(24.7136, -180.5),
        )
    }

    @Test
    fun `both out of range values are reported`() {
        assertEquals(
            listOf(CoordinateError.LatitudeOutOfRange, CoordinateError.LongitudeOutOfRange),
            validateCoordinates(91.0, 191.0),
        )
    }

    @Test
    fun `not a number and infinity are reported as not finite`() {
        assertEquals(
            listOf(CoordinateError.LatitudeNotFinite),
            validateCoordinates(Double.NaN, 46.6753),
        )
        assertEquals(
            listOf(CoordinateError.LongitudeNotFinite),
            validateCoordinates(24.7136, Double.NaN),
        )
        assertEquals(
            listOf(CoordinateError.LatitudeNotFinite, CoordinateError.LongitudeNotFinite),
            validateCoordinates(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY),
        )
    }

    @Test
    fun `isValidCoordinates summarises the result`() {
        assertTrue(isValidCoordinates(24.7136, 46.6753))
        assertFalse(isValidCoordinates(91.0, 46.6753))
        assertFalse(isValidCoordinates(24.7136, 181.0))
    }

    @Test
    fun `decimal degrees are parsed`() {
        assertEquals(24.7136, parseDecimalDegrees("24.7136")!!, 0.0)
        assertEquals(-46.6753, parseDecimalDegrees("-46.6753")!!, 0.0)
        assertEquals(1.5, parseDecimalDegrees("+1.5")!!, 0.0)
        assertEquals(24.0, parseDecimalDegrees("24")!!, 0.0)
        assertEquals(0.5, parseDecimalDegrees(".5")!!, 0.0)
        assertEquals(1.0, parseDecimalDegrees("1.")!!, 0.0)
        assertEquals(24.7136, parseDecimalDegrees("  24.7136  ")!!, 0.0)
    }

    @Test
    fun `degree minute second notation is rejected`() {
        assertNull(parseDecimalDegrees("24°42'49\"N"))
        assertNull(parseDecimalDegrees("24°42'N"))
        assertNull(parseDecimalDegrees("24° 42' 49.5\" N"))
        assertNull(parseDecimalDegrees("N24.7136"))
        assertNull(parseDecimalDegrees("24.7136N"))
        assertNull(parseDecimalDegrees("46°40'31.08\"E"))
    }

    @Test
    fun `non numeric text is rejected`() {
        assertNull(parseDecimalDegrees(""))
        assertNull(parseDecimalDegrees("   "))
        assertNull(parseDecimalDegrees("abc"))
        assertNull(parseDecimalDegrees("--1"))
        assertNull(parseDecimalDegrees("1.2.3"))
        assertNull(parseDecimalDegrees("24,7"))
        assertNull(parseDecimalDegrees("1e5"))
        assertNull(parseDecimalDegrees("0x10"))
        assertNull(parseDecimalDegrees("٢٤٫٧"))
    }

    @Test
    fun `parsed value still needs the range check`() {
        val latitude = parseDecimalDegrees("95.5")!!
        assertEquals(
            listOf(CoordinateError.LatitudeOutOfRange),
            validateCoordinates(latitude, 46.6753),
        )
    }
}
