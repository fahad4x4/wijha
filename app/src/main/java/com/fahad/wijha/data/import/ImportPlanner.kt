package com.fahad.wijha.data.import

import com.fahad.wijha.core.model.SavedLocation

data class ImportPlan(
    val toInsert: List<SavedLocation>,
    val skippedCount: Int,
)

/** Splits imported candidates into new entries and duplicates of what is already stored. */
fun planImport(candidates: List<SavedLocation>, existing: List<SavedLocation>): ImportPlan {
    val known = existing.mapTo(HashSet()) { it.importKey() }
    val toInsert = mutableListOf<SavedLocation>()
    var skippedCount = 0

    candidates.forEach { candidate ->
        if (known.add(candidate.importKey())) {
            toInsert += candidate
        } else {
            skippedCount++
        }
    }

    return ImportPlan(toInsert = toInsert, skippedCount = skippedCount)
}

private data class LocationKey(
    val name: String,
    val type: String,
    val latitude: Double,
    val longitude: Double,
)

private fun SavedLocation.importKey() = LocationKey(
    name = name,
    type = type,
    latitude = latitude,
    longitude = longitude,
)
