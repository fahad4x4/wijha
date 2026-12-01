package com.fahad.wijha.core.design

/**
 * Colours of the compass needle artwork exactly as supplied with the design. They are their own
 * tokens because the needle is an instrument drawn the same way in both palettes; the dark outline
 * keeps it readable on the cream and on the dark background.
 */
object WijhaNeedleColors {
    const val BODY: Long = 0xFFD9DDE2
    const val OUTLINE: Long = 0xFF111A26
    const val RED_FACE: Long = 0xFFA33B2F
    const val LIGHT_FACE: Long = 0xFFE5E8EB
    const val PIVOT_FILL: Long = 0xFF26384A
    const val PIVOT_STROKE: Long = 0xFFF1EEE7
}
