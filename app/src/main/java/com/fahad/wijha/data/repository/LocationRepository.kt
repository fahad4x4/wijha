package com.fahad.wijha.data.repository

import com.fahad.wijha.core.model.SavedLocation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface LocationRepository {
    /** The destination the arrow points at, or null when the user has not picked one. */
    val selectedTarget: StateFlow<SavedLocation?>

    fun selectTarget(location: SavedLocation)

    /** Clears the active target only; saved locations are untouched. */
    fun clearTarget()

    /** Saved locations ordered by type, then name. */
    fun observeLocations(): Flow<List<SavedLocation>>

    suspend fun getLocation(id: Long): SavedLocation?

    suspend fun addLocation(location: SavedLocation): Long

    suspend fun addLocations(locations: List<SavedLocation>): List<Long>

    suspend fun updateLocation(location: SavedLocation)

    suspend fun deleteLocation(id: Long)

    suspend fun deleteAllLocations()
}
