package com.fahad.wijha.core.validation

import com.fahad.wijha.core.DUPLICATE_RADIUS_METERS
import com.fahad.wijha.core.geo.haversineDistanceMeters
import com.fahad.wijha.core.model.Coordinates
import com.fahad.wijha.core.model.SavedLocation

/** The saved location a new or edited location clashes with, if any. */
sealed interface LocationDuplicate {
    data object None : LocationDuplicate

    data class SameName(val location: SavedLocation) : LocationDuplicate

    data class Nearby(val location: SavedLocation, val distanceMeters: Double) : LocationDuplicate
}

/**
 * Looks for a saved location with the same name, ignoring case and extra whitespace.
 * [excludedId] is the location being edited, which never clashes with itself.
 */
fun findNameDuplicate(
    name: String,
    existing: List<SavedLocation>,
    excludedId: Long? = null,
): LocationDuplicate {
    val key = nameComparisonKey(name)
    if (key.isEmpty()) return LocationDuplicate.None

    val match = existing.firstOrNull { location ->
        location.id != excludedId && nameComparisonKey(location.name) == key
    }
    return if (match == null) LocationDuplicate.None else LocationDuplicate.SameName(match)
}

/**
 * Looks for a saved location closer than [radiusMeters] to [candidate], matching the behaviour of
 * the arrival radius: a place inside the radius is treated as the same place.
 */
fun findPositionDuplicate(
    candidate: Coordinates,
    existing: List<SavedLocation>,
    excludedId: Long? = null,
    radiusMeters: Double = DUPLICATE_RADIUS_METERS,
): LocationDuplicate {
    var nearest: SavedLocation? = null
    var nearestDistance = Double.MAX_VALUE

    existing.forEach { location ->
        if (location.id == excludedId) return@forEach
        val distance = haversineDistanceMeters(from = candidate, to = location.coordinates)
        if (distance < radiusMeters && distance < nearestDistance) {
            nearest = location
            nearestDistance = distance
        }
    }

    val match = nearest ?: return LocationDuplicate.None
    return LocationDuplicate.Nearby(location = match, distanceMeters = nearestDistance)
}

/** Runs the name check first, then the position check, and reports the first clash found. */
fun findDuplicate(
    name: String,
    candidate: Coordinates,
    existing: List<SavedLocation>,
    excludedId: Long? = null,
): LocationDuplicate {
    val nameDuplicate = findNameDuplicate(name = name, existing = existing, excludedId = excludedId)
    if (nameDuplicate != LocationDuplicate.None) return nameDuplicate
    return findPositionDuplicate(candidate = candidate, existing = existing, excludedId = excludedId)
}
