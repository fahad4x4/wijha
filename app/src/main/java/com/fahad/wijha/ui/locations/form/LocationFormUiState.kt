package com.fahad.wijha.ui.locations.form

import com.fahad.wijha.core.model.SavedLocation

enum class FormExit { SAVED, DELETED }

data class LocationFormUiState(
    val name: String = "",
    val type: String = "",
    val latitude: String = "",
    val longitude: String = "",
    val typeSuggestions: List<String> = emptyList(),
    val nameRequired: Boolean = false,
    val typeRequired: Boolean = false,
    val latitudeRequired: Boolean = false,
    val longitudeRequired: Boolean = false,
    val latitudeInvalid: Boolean = false,
    val longitudeInvalid: Boolean = false,
    val nameDuplicate: Boolean = false,
    val nearbyDuplicateName: String? = null,
    val loaded: Boolean = false,
    val isEditing: Boolean = false,
    val locationId: Long? = null,
    val exit: FormExit? = null,
    val deleteCandidateName: String? = null,
    val deletedName: String? = null,
) {
    val hasText: Boolean
        get() = listOf(name, type, latitude, longitude).any { it.isNotBlank() }
}

fun LocationFormUiState.withLoadedLocation(location: SavedLocation): LocationFormUiState = copy(
    name = location.name,
    type = location.type,
    latitude = location.latitude.toString(),
    longitude = location.longitude.toString(),
    loaded = true,
    isEditing = true,
    locationId = location.id,
)
