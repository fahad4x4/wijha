package com.fahad.wijha.ui.locations

import com.fahad.wijha.core.model.ImportErrorReason
import com.fahad.wijha.core.model.ImportResult

data class LocationsUiState(
    val groups: List<LocationGroup> = emptyList(),
    val importResult: ImportResult? = null,
    val importFileError: ImportErrorReason? = null,
    val exportOutcome: ExportOutcome? = null,
) {
    val isEmpty: Boolean
        get() = groups.isEmpty()

    val types: List<String>
        get() = groups.map { group -> group.type }
}

enum class ExportOutcome { SAVED, FAILED }
