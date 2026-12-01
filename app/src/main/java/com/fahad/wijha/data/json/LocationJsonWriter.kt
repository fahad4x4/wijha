package com.fahad.wijha.data.json

import com.fahad.wijha.core.model.SavedLocation
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
private data class LocationsFileDto(val locations: List<LocationDto>)

@Serializable
private data class LocationDto(
    val name: String,
    val type: String,
    val latitude: Double,
    val longitude: Double,
)

private val exportJson = Json {
    prettyPrint = true
    encodeDefaults = true
}

/** Writes locations in the same schema the importer reads, so an export can be re-imported. */
fun encodeLocations(locations: List<SavedLocation>): String = exportJson.encodeToString(
    LocationsFileDto(
        locations = locations.map { location ->
            LocationDto(
                name = location.name,
                type = location.type,
                latitude = location.latitude,
                longitude = location.longitude,
            )
        },
    ),
)
