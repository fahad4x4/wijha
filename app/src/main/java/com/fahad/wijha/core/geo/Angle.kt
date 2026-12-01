package com.fahad.wijha.core.geo

import com.fahad.wijha.core.ARROW_DEAD_ZONE_DEGREES
import kotlin.math.abs

/** Wraps [degrees] into `0.0 until 360.0`. */
fun normalizeDegrees(degrees: Double): Double {
    val remainder = degrees % 360.0
    val positive = if (remainder < 0) remainder + 360.0 else remainder
    return if (positive == 0.0) 0.0 else positive
}

/** Wraps [degrees] into `-180.0 until 180.0`, the shortest signed turn. */
fun normalizeSignedDegrees(degrees: Double): Double {
    val positive = normalizeDegrees(degrees)
    return if (positive >= 180.0) positive - 360.0 else positive
}

/**
 * Turn from the device heading to the target bearing in degrees, in `-180.0 until 180.0`;
 * negative values mean turn left, positive values mean turn right.
 */
fun relativeAngleDegrees(targetBearing: Double, deviceHeading: Double): Double =
    normalizeSignedDegrees(targetBearing - deviceHeading)

/**
 * Snaps the arrow to straight ahead: returns zero when [relativeAngleDegrees] is within
 * [deadZoneDegrees] of zero, and the angle unchanged otherwise.
 */
fun applyArrowDeadZone(
    relativeAngleDegrees: Double,
    deadZoneDegrees: Double = ARROW_DEAD_ZONE_DEGREES,
): Double = if (abs(relativeAngleDegrees) <= deadZoneDegrees) 0.0 else relativeAngleDegrees
