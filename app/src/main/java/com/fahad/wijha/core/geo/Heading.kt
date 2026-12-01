package com.fahad.wijha.core.geo

import com.fahad.wijha.core.MOVEMENT_HEADING_MIN_SPEED_MPS

/**
 * Heading to feed the arrow: the provider's movement bearing once the user is moving fast enough
 * for it to be more reliable than the magnetometer, and the compass heading otherwise.
 */
fun movementHeadingDegrees(
    compassHeadingDegrees: Double,
    movementBearingDegrees: Double?,
    speedMetersPerSecond: Double,
    minSpeedMetersPerSecond: Double = MOVEMENT_HEADING_MIN_SPEED_MPS,
): Double {
    val useMovementBearing =
        movementBearingDegrees != null && speedMetersPerSecond >= minSpeedMetersPerSecond
    val heading = if (useMovementBearing) movementBearingDegrees else compassHeadingDegrees
    return normalizeDegrees(heading)
}
