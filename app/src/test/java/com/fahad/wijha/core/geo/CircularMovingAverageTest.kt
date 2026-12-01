package com.fahad.wijha.core.geo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.min

class CircularMovingAverageTest {

    private fun assertAngleNear(expected: Double, actual: Double, tolerance: Double = 1e-6) {
        val raw = abs(normalizeDegrees(expected) - normalizeDegrees(actual))
        val shortest = min(raw, 360.0 - raw)
        assertTrue("expected $expected but was $actual", shortest <= tolerance)
    }

    @Test
    fun `value is null before the first sample`() {
        val smoother = CircularMovingAverage(windowSize = 5)
        assertNull(smoother.value)
        assertEquals(0, smoother.sampleCount)
    }

    @Test
    fun `a single sample is returned unchanged`() {
        val smoother = CircularMovingAverage(windowSize = 3)
        assertEquals(120.0, smoother.add(120.0), 1e-9)
        assertEquals(1, smoother.sampleCount)
    }

    @Test
    fun `smoothing across the three fifty nine to one seam stays near zero`() {
        val smoother = CircularMovingAverage(windowSize = 3)
        smoother.add(359.0)
        val smoothed = smoother.add(1.0)
        assertAngleNear(0.0, smoothed, 1e-6)
        assertFalse(abs(smoothed - 180.0) < 30.0)
    }

    @Test
    fun `a run of samples around north averages to north`() {
        val smoother = CircularMovingAverage(windowSize = 5)
        listOf(358.0, 359.0, 0.0, 1.0, 2.0).forEach { smoother.add(it) }
        assertAngleNear(0.0, smoother.value!!, 1e-6)
        assertEquals(5, smoother.sampleCount)
    }

    @Test
    fun `old samples are dropped once the window is full`() {
        val smoother = CircularMovingAverage(windowSize = 2)
        smoother.add(10.0)
        smoother.add(20.0)
        val smoothed = smoother.add(30.0)
        assertEquals(25.0, smoothed, 1e-9)
        assertEquals(2, smoother.sampleCount)
    }

    @Test
    fun `window of one keeps only the latest sample`() {
        val smoother = CircularMovingAverage(windowSize = 1)
        smoother.add(10.0)
        assertEquals(200.0, smoother.add(200.0), 1e-9)
        assertEquals(1, smoother.sampleCount)
    }

    @Test
    fun `constant samples return the same angle`() {
        val smoother = CircularMovingAverage(windowSize = 4)
        repeat(6) { smoother.add(45.0) }
        assertEquals(45.0, smoother.value!!, 1e-9)
    }

    @Test
    fun `negative input is normalized into zero until three sixty`() {
        val smoother = CircularMovingAverage(windowSize = 3)
        assertEquals(350.0, smoother.add(-10.0), 1e-9)
    }

    @Test
    fun `opposite samples do not produce not a number`() {
        val smoother = CircularMovingAverage(windowSize = 2)
        smoother.add(90.0)
        val smoothed = smoother.add(270.0)
        assertFalse(smoothed.isNaN())
        assertTrue(smoothed >= 0.0 && smoothed < 360.0)
    }

    @Test
    fun `reset clears the window`() {
        val smoother = CircularMovingAverage(windowSize = 3)
        smoother.add(10.0)
        smoother.reset()
        assertNull(smoother.value)
        assertEquals(0, smoother.sampleCount)
    }

    @Test
    fun `non positive window size is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { CircularMovingAverage(windowSize = 0) }
        assertThrows(IllegalArgumentException::class.java) { CircularMovingAverage(windowSize = -2) }
    }

    @Test
    fun `default window size is used when none is given`() {
        val smoother = CircularMovingAverage()
        (1..10).forEach { smoother.add(it.toDouble()) }
        assertEquals(5, smoother.sampleCount)
    }
}
