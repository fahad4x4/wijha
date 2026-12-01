package com.fahad.wijha.core.validation

import com.fahad.wijha.core.MAX_LATITUDE_DEGREES
import com.fahad.wijha.core.MAX_LONGITUDE_DEGREES
import com.fahad.wijha.core.MIN_LATITUDE_DEGREES
import com.fahad.wijha.core.MIN_LONGITUDE_DEGREES

sealed interface CoordinateError {
    data object LatitudeNotFinite : CoordinateError
    data object LongitudeNotFinite : CoordinateError
    data object LatitudeOutOfRange : CoordinateError
    data object LongitudeOutOfRange : CoordinateError
}

private val DECIMAL_DEGREES_PATTERN = Regex("[+-]?(\\d+(\\.\\d*)?|\\.\\d+)")

/** Every problem found in the pair; an empty list means both values are valid decimal degrees. */
fun validateCoordinates(latitude: Double, longitude: Double): List<CoordinateError> = buildList {
    if (!latitude.isFinite()) {
        add(CoordinateError.LatitudeNotFinite)
    } else if (latitude < MIN_LATITUDE_DEGREES || latitude > MAX_LATITUDE_DEGREES) {
        add(CoordinateError.LatitudeOutOfRange)
    }

    if (!longitude.isFinite()) {
        add(CoordinateError.LongitudeNotFinite)
    } else if (longitude < MIN_LONGITUDE_DEGREES || longitude > MAX_LONGITUDE_DEGREES) {
        add(CoordinateError.LongitudeOutOfRange)
    }
}

fun isValidCoordinates(latitude: Double, longitude: Double): Boolean =
    validateCoordinates(latitude, longitude).isEmpty()

/**
 * Parses a plain decimal-degree literal such as `24.7136` or `-46.6753`.
 * Returns null for degree-minute-second notation, hemisphere suffixes and anything else.
 */
fun parseDecimalDegrees(raw: String): Double? {
    val trimmed = raw.trim()
    if (!DECIMAL_DEGREES_PATTERN.matches(trimmed)) return null
    return trimmed.toDoubleOrNull()?.takeIf { it.isFinite() }
}
