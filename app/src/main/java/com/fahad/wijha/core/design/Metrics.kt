package com.fahad.wijha.core.design

/** Spacing scale in dp. No other spacing values are allowed in the app. */
object WijhaSpacing {
    const val XXS: Int = 4
    const val XS: Int = 8
    const val S: Int = 12
    const val M: Int = 16
    const val L: Int = 24
    const val XL: Int = 32

    val all: List<Int> = listOf(XXS, XS, S, M, L, XL)
}

/** Corner radii in dp. */
object WijhaShapes {
    const val SMALL: Int = 12
    const val MEDIUM: Int = 16
    const val CARD: Int = 24
    const val PILL: Int = 999

    val all: List<Int> = listOf(SMALL, MEDIUM, CARD, PILL)
}

/** Cards use colour contrast, never shadow. */
object WijhaElevation {
    const val NONE: Int = 0
}
