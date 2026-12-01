package com.fahad.wijha.ui.format

/** U+200E LEFT-TO-RIGHT MARK: invisible, and makes the surrounding text resolve left to right. */
const val LEFT_TO_RIGHT_MARK: String = "\u200E"

/**
 * Wraps [value] in left-to-right marks so it keeps its own order inside a right-to-left paragraph,
 * where the neutral separator between two numbers would otherwise lay them out backwards.
 */
fun leftToRight(value: String): String = "$LEFT_TO_RIGHT_MARK$value$LEFT_TO_RIGHT_MARK"
