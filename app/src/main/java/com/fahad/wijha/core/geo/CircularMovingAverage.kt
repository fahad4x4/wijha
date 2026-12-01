package com.fahad.wijha.core.geo

import com.fahad.wijha.core.DEFAULT_ANGLE_WINDOW_SIZE
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Moving average of angles that survives the 359°..1° seam, because it averages the
 * sine and cosine of the samples instead of the raw degrees.
 *
 * @param windowSize how many recent samples the average covers; must be positive.
 */
class CircularMovingAverage(private val windowSize: Int = DEFAULT_ANGLE_WINDOW_SIZE) {

    init {
        require(windowSize > 0) { "windowSize must be greater than zero" }
    }

    private val samples = ArrayDeque<Double>(windowSize)

    val sampleCount: Int
        get() = samples.size

    /** Smoothed angle in `0.0 until 360.0`, or null before the first sample. */
    val value: Double?
        get() = if (samples.isEmpty()) null else circularMeanOf(samples)

    /** Adds [degrees] to the window and returns the smoothed angle. */
    fun add(degrees: Double): Double {
        samples.addLast(normalizeDegrees(degrees))
        while (samples.size > windowSize) {
            samples.removeFirst()
        }
        return circularMeanOf(samples)
    }

    fun reset() {
        samples.clear()
    }
}

private fun circularMeanOf(angles: Collection<Double>): Double {
    var sineSum = 0.0
    var cosineSum = 0.0
    for (angle in angles) {
        val radians = angle.toRadians()
        sineSum += sin(radians)
        cosineSum += cos(radians)
    }
    return normalizeDegrees(atan2(sineSum, cosineSum).toDegrees())
}
