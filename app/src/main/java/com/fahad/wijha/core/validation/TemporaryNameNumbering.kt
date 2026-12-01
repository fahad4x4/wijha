package com.fahad.wijha.core.validation

private const val NUMBER_PLACEHOLDER = "%1\$d"

/**
 * Next number for the temporary quick-save name, where [pattern] is the name template with a
 * `%1$d` placeholder. The number is the highest one already used plus one, so gaps left by
 * deleted locations are not filled again.
 */
fun nextTemporaryNameNumber(existingNames: List<String>, pattern: String): Int {
    val prefix = pattern.substringBefore(NUMBER_PLACEHOLDER)
    val suffix = pattern.substringAfter(NUMBER_PLACEHOLDER)

    val usedNumbers = existingNames.mapNotNull { name ->
        val trimmed = name.trim()
        if (!trimmed.startsWith(prefix) || !trimmed.endsWith(suffix)) return@mapNotNull null
        val middle = trimmed.removePrefix(prefix).removeSuffix(suffix).trim()
        middle.toIntOrNull()
    }

    return (usedNumbers.maxOrNull() ?: 0) + 1
}
