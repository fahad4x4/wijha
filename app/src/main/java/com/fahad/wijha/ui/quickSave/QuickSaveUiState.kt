package com.fahad.wijha.ui.quickSave

import com.fahad.wijha.core.model.SavedLocation

sealed interface QuickSaveStatus {
    data object WaitingForFix : QuickSaveStatus

    data object Saving : QuickSaveStatus

    data class Saved(val location: SavedLocation, val accuracyMeters: Double) : QuickSaveStatus

    data object WeakAccuracy : QuickSaveStatus

    data class NearbyExists(val location: SavedLocation) : QuickSaveStatus
}

data class QuickSaveUiState(val status: QuickSaveStatus = QuickSaveStatus.WaitingForFix)
