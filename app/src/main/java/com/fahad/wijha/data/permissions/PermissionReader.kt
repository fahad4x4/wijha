package com.fahad.wijha.data.permissions

import com.fahad.wijha.core.permissions.LocationPermissionState

interface PermissionReader {
    fun currentState(): LocationPermissionState
}
