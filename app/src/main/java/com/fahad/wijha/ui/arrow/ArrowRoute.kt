package com.fahad.wijha.ui.arrow

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fahad.wijha.R

private val LOCATION_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION,
)

@Composable
fun ArrowRoute(
    onOpenSettings: () -> Unit,
    onOpenLocations: () -> Unit,
    onQuickSave: () -> Unit,
    onToggleNightMode: () -> Unit,
    isNightMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var permissionGranted by remember { mutableStateOf(context.hasLocationPermission()) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        permissionGranted = grants.values.any { granted -> granted } || context.hasLocationPermission()
    }

    LaunchedEffect(Unit) {
        if (!permissionGranted) {
            permissionLauncher.launch(LOCATION_PERMISSIONS)
        }
    }

    if (permissionGranted) {
        ArrowContent(
            onOpenSettings = onOpenSettings,
            onOpenLocations = onOpenLocations,
            onQuickSave = onQuickSave,
            onToggleNightMode = onToggleNightMode,
            isNightMode = isNightMode,
            modifier = modifier,
        )
    } else {
        LocationPermissionRequired(
            onRequestPermission = { permissionLauncher.launch(LOCATION_PERMISSIONS) },
            onOpenSettings = onOpenSettings,
            modifier = modifier,
        )
    }
}

@Composable
private fun ArrowContent(
    onOpenSettings: () -> Unit,
    onOpenLocations: () -> Unit,
    onQuickSave: () -> Unit,
    onToggleNightMode: () -> Unit,
    isNightMode: Boolean,
    modifier: Modifier = Modifier,
    viewModel: ArrowViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ArrowScreen(
        state = state,
        onOpenSettings = onOpenSettings,
        onOpenLocations = onOpenLocations,
        onQuickSave = onQuickSave,
        onToggleNightMode = onToggleNightMode,
        onStopGuidance = viewModel::stopGuidance,
        isNightMode = isNightMode,
        modifier = modifier,
    )
}

@Composable
private fun LocationPermissionRequired(
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.location_permission_title),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.location_permission_message),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onRequestPermission) {
            Text(text = stringResource(R.string.location_permission_action))
        }
        TextButton(onClick = onOpenSettings) {
            Text(text = stringResource(R.string.settings_title))
        }
    }
}

private fun Context.hasLocationPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
