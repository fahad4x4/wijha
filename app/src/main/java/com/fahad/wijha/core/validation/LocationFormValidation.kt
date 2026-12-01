package com.fahad.wijha.core.validation

import com.fahad.wijha.core.model.SavedLocation

/** One rejected field of the add or edit form. */
enum class LocationFormField { NAME, TYPE, LATITUDE, LONGITUDE }

enum class LocationFormProblem {
    MISSING,
    NOT_A_NUMBER,
    OUT_OF_RANGE,
}

data class LocationFormError(
    val field: LocationFormField,
    val problem: LocationFormProblem,
)

sealed interface LocationFormResult {
    data class Valid(val location: SavedLocation) : LocationFormResult

    data class Invalid(val errors: List<LocationFormError>) : LocationFormResult
}

/**
 * Checks the four form fields and, when they are all acceptable, returns the location with its
 * text trimmed and its whitespace collapsed. Coordinates are decimal degrees only.
 */
fun validateLocationForm(
    name: String,
    type: String,
    latitude: String,
    longitude: String,
): LocationFormResult {
    val errors = mutableListOf<LocationFormError>()

    val normalizedName = normalizeWhitespace(name)
    if (normalizedName.isEmpty()) {
        errors += LocationFormError(LocationFormField.NAME, LocationFormProblem.MISSING)
    }

    val normalizedType = normalizeWhitespace(type)
    if (normalizedType.isEmpty()) {
        errors += LocationFormError(LocationFormField.TYPE, LocationFormProblem.MISSING)
    }

    val latitudeDegrees = readCoordinate(latitude, LocationFormField.LATITUDE, errors)
    val longitudeDegrees = readCoordinate(longitude, LocationFormField.LONGITUDE, errors)

    if (latitudeDegrees != null && longitudeDegrees != null) {
        validateCoordinates(latitudeDegrees, longitudeDegrees).forEach { error ->
            val field = when (error) {
                CoordinateError.LatitudeNotFinite, CoordinateError.LatitudeOutOfRange ->
                    LocationFormField.LATITUDE
                CoordinateError.LongitudeNotFinite, CoordinateError.LongitudeOutOfRange ->
                    LocationFormField.LONGITUDE
            }
            errors += LocationFormError(field, LocationFormProblem.OUT_OF_RANGE)
        }
    }

    if (errors.isNotEmpty()) return LocationFormResult.Invalid(errors)

    return LocationFormResult.Valid(
        SavedLocation(
            name = normalizedName,
            type = normalizedType,
            latitude = latitudeDegrees!!,
            longitude = longitudeDegrees!!,
        ),
    )
}

private fun readCoordinate(
    raw: String,
    field: LocationFormField,
    errors: MutableList<LocationFormError>,
): Double? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) {
        errors += LocationFormError(field, LocationFormProblem.MISSING)
        return null
    }
    val degrees = parseDecimalDegrees(trimmed)
    if (degrees == null) {
        errors += LocationFormError(field, LocationFormProblem.NOT_A_NUMBER)
        return null
    }
    return degrees
}
