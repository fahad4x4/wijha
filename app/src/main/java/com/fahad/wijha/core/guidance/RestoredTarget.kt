package com.fahad.wijha.core.guidance

import com.fahad.wijha.core.model.SavedLocation

/** What should happen to the arrow screen when the app opens, based on the stored target id. */
sealed interface RestoredTarget {
    /** No id stored: keep the no-destination state. */
    data object None : RestoredTarget

    /** The stored id still points at a saved location. */
    data class Restore(val location: SavedLocation) : RestoredTarget

    /** The stored id is stale: clear it and show no destination. */
    data object Clear : RestoredTarget
}

/**
 * Reads the persisted active target id. Anything missing, blank, non numeric or not positive is
 * treated as no id at all, so a corrupted preference can never break startup.
 */
fun parseActiveTargetId(raw: String?): Long? {
    val trimmed = raw?.trim()
    if (trimmed.isNullOrEmpty()) return null
    val parsed = trimmed.toLongOrNull() ?: return null
    return if (parsed > 0L) parsed else null
}

/** Decides whether the stored id can be restored against the locations that still exist. */
fun resolveRestoredTarget(
    storedId: Long?,
    existing: List<SavedLocation>,
): RestoredTarget {
    if (storedId == null) return RestoredTarget.None
    val match = existing.firstOrNull { location -> location.id == storedId }
    return if (match == null) RestoredTarget.Clear else RestoredTarget.Restore(match)
}

/** True when the active target still exists in the saved list. */
fun isTargetStillSaved(target: SavedLocation?, existing: List<SavedLocation>): Boolean {
    if (target == null) return true
    val targetId = target.id ?: return true
    return existing.any { location -> location.id == targetId }
}
