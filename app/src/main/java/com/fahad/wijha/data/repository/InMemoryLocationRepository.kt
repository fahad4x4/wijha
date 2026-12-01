package com.fahad.wijha.data.repository

import com.fahad.wijha.core.model.SavedLocation
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Temporary in-memory store; the Room backed repository replaces it in Phase 3. */
@Singleton
class InMemoryLocationRepository @Inject constructor() : LocationRepository {

    private val selected = MutableStateFlow<SavedLocation?>(null)

    override val selectedTarget: StateFlow<SavedLocation?> = selected.asStateFlow()

    override fun selectTarget(location: SavedLocation) {
        selected.value = location
    }
}
