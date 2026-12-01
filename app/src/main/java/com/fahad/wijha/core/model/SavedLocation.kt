package com.fahad.wijha.core.model

/**
 * A saved destination. [name] and [type] are free text kept exactly as the user wrote them;
 * [latitude] and [longitude] are decimal degrees; [id] is null until the location is stored.
 */
data class SavedLocation(
    val name: String,
    val type: String,
    val latitude: Double,
    val longitude: Double,
    val id: Long? = null,
) {
    val coordinates: Coordinates
        get() = Coordinates(latitude = latitude, longitude = longitude)
}
