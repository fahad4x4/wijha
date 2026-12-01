package com.fahad.wijha.data.permissions

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.fahad.wijha.core.permissions.LocationPermissionState
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PermissionChecker @Inject constructor(
    @ApplicationContext private val context: Context,
) : PermissionReader {

    override fun currentState(): LocationPermissionState = LocationPermissionState(
        preciseLocationGranted = isGranted(Manifest.permission.ACCESS_FINE_LOCATION),
        backgroundLocationGranted = isBackgroundLocationGranted(),
    )

    /**
     * Before Android 10 background location did not exist as a separate grant, so the foreground
     * grant is what the app gets.
     */
    private fun isBackgroundLocationGranted(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            isGranted(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        } else {
            isGranted(Manifest.permission.ACCESS_FINE_LOCATION)
        }

    private fun isGranted(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}
