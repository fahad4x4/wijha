package com.fahad.wijha.data.repository

import com.fahad.wijha.core.model.SavedLocation
import kotlinx.coroutines.flow.StateFlow

interface LocationRepository {
    /** The destination the arrow points at, or null when the user has not picked one. */
    val selectedTarget: StateFlow<SavedLocation?>

    fun selectTarget(location: SavedLocation)
}
