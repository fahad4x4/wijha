package com.fahad.wijha.core.validation

private val WHITESPACE_RUN = Regex("\\s+")

/** Trims [value] and collapses every internal run of whitespace into a single space. */
fun normalizeWhitespace(value: String): String = value.trim().replace(WHITESPACE_RUN, " ")

/**
 * Key used to decide whether two names mean the same place: whitespace normalized and case folded.
 * Arabic has no case, so Arabic names come back unchanged apart from their whitespace.
 */
fun nameComparisonKey(value: String): String = normalizeWhitespace(value).lowercase()
