package com.fahad.wijha.ui.locations

import com.fahad.wijha.core.model.SavedLocation

data class LocationGroup(
    val type: String,
    val locations: List<SavedLocation>,
)

/** Groups locations by their free-form type, each group ordered by name. */
fun groupByType(locations: List<SavedLocation>): List<LocationGroup> =
    locations
        .groupBy { it.type }
        .map { (type, items) -> LocationGroup(type = type, locations = items.sortedBy { it.name }) }
        .sortedBy { it.type }
