package com.fahad.wijha.ui.locations

/** What the locations screen should do as soon as it opens. */
enum class LocationsAction {
    NONE,
    IMPORT,
    EXPORT,
    ;

    companion object {
        /** Reads the route argument, tolerating any case and falling back to [NONE]. */
        fun fromRoute(value: String?): LocationsAction =
            entries.firstOrNull { action -> action.name.equals(value, ignoreCase = true) } ?: NONE
    }
}
