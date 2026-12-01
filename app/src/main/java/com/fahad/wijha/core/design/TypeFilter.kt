package com.fahad.wijha.core.design

/**
 * Type filter model behind the chip row. The "all" option is always first and the list is built
 * from the types actually present in the data, so no chip name is hardcoded.
 */
data class TypeFilter(
    val allLabel: String,
    val types: List<String>,
)

fun buildTypeFilter(allLabel: String, presentTypes: List<String>): TypeFilter = TypeFilter(
    allLabel = allLabel,
    types = presentTypes
        .map { type -> type.trim() }
        .filter { type -> type.isNotEmpty() }
        .distinct()
        .sorted(),
)
