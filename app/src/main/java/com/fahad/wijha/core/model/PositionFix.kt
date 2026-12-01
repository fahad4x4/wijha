package com.fahad.wijha.core.model

/**
 * One position fix as reported by the location provider: decimal coordinates, the reported
 * accuracy, and the motion the provider estimated for this fix.
 */
data class PositionFix(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Double,
    val speedMetersPerSecond: Double = 0.0,
    val bearingDegrees: Double? = null,
) {
    val coordinates: Coordinates
        get() = Coordinates(latitude = latitude, longitude = longitude)
}
