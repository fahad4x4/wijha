package com.fahad.wijha.core.model

enum class LocationField { NAME, TYPE, LATITUDE, LONGITUDE }

enum class ImportErrorReason {
    MISSING_FIELD,
    NOT_A_NUMBER,
    NOT_FINITE,
    OUT_OF_RANGE,
    MALFORMED_FILE,
}

/** One rejected entry from an imported JSON file. */
data class ImportError(
    val index: Int,
    val field: LocationField?,
    val reason: ImportErrorReason,
    val locationName: String? = null,
)
