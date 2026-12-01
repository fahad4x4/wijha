package com.fahad.wijha.ui.settings

import com.fahad.wijha.core.permissions.LocationPermissionState

data class PermissionsUiState(
    val permissions: LocationPermissionState = LocationPermissionState(
        preciseLocationGranted = false,
        backgroundLocationGranted = false,
    ),
    val hasLoaded: Boolean = false,
)
