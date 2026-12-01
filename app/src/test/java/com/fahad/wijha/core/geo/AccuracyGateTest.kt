package com.fahad.wijha.core.geo

import com.fahad.wijha.core.ACCURACY_DISCARD_THRESHOLD_METERS
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccuracyGateTest {

    @Test
    fun `a fix at the threshold is good enough to save`() {
        assertTrue(isAccuracyAcceptable(ACCURACY_DISCARD_THRESHOLD_METERS))
        assertTrue(isAccuracyAcceptable(30.0))
    }

    @Test
    fun `a fix above the threshold is refused`() {
        assertFalse(isAccuracyAcceptable(30.1))
        assertFalse(isAccuracyAcceptable(55.0))
    }

    @Test
    fun `an excellent fix is accepted`() {
        assertTrue(isAccuracyAcceptable(0.0))
        assertTrue(isAccuracyAcceptable(3.0))
        assertTrue(isAccuracyAcceptable(29.99))
    }

    @Test
    fun `a fix without accuracy is refused`() {
        assertFalse(isAccuracyAcceptable(Double.NaN))
    }

    @Test
    fun `a custom threshold is honoured`() {
        assertTrue(isAccuracyAcceptable(45.0, thresholdMeters = 50.0))
        assertFalse(isAccuracyAcceptable(50.1, thresholdMeters = 50.0))
    }
}
