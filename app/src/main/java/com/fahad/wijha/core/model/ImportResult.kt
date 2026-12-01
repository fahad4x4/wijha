package com.fahad.wijha.core.model

/** Outcome of an import: how many locations were accepted and what was rejected. */
data class ImportResult(
    val addedCount: Int,
    val errors: List<ImportError>,
) {
    val errorCount: Int
        get() = errors.size

    val isFullySuccessful: Boolean
        get() = errors.isEmpty()
}
