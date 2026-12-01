package com.fahad.wijha.core.model

/** Outcome of an import: how many locations were accepted, skipped as duplicates, and rejected. */
data class ImportResult(
    val addedCount: Int,
    val errors: List<ImportError>,
    val skippedCount: Int = 0,
) {
    val errorCount: Int
        get() = errors.size

    val isFullySuccessful: Boolean
        get() = errors.isEmpty()
}
