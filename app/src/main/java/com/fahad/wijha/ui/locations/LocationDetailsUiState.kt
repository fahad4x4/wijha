package com.fahad.wijha.ui.locations

import com.fahad.wijha.core.model.SavedLocation

data class LocationDetailsUiState(
    val location: SavedLocation? = null,
    val isLoading: Boolean = true,
    val exit: DetailsExit? = null,
    val deleteCandidateName: String? = null,
)

enum class DetailsExit { BACK, TO_ARROW }
