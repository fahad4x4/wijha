package com.fahad.wijha.core.permissions

/** What the app knows about its location permissions at one moment. */
data class LocationPermissionState(
    val preciseLocationGranted: Boolean,
    val backgroundLocationGranted: Boolean,
) {
    /** Background location can only be requested from system settings after this is true. */
    val canRequestBackground: Boolean
        get() = preciseLocationGranted
}
