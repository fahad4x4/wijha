package com.fahad.wijha.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fahad.wijha.R

@Composable
fun PermissionsScreen(
    onOpenAppSettings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PermissionsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { viewModel.refresh() }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

    PermissionsContent(
        state = state,
        onRequestPreciseLocation = {
            locationLauncher.launch(
                arrayOf(
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
            )
        },
        onOpenAppSettings = onOpenAppSettings,
        modifier = modifier,
    )
}

@Composable
fun PermissionsContent(
    state: PermissionsUiState,
    onRequestPreciseLocation: () -> Unit,
    onOpenAppSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_permissions),
            style = MaterialTheme.typography.headlineSmall,
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.permissions_precise_explanation),
            style = MaterialTheme.typography.bodyMedium,
        )
        if (state.hasLoaded) {
            PermissionStatus(
                label = stringResource(R.string.permissions_precise_title),
                granted = state.permissions.preciseLocationGranted,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onRequestPreciseLocation, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.permissions_request_precise))
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.permissions_background_explanation),
            style = MaterialTheme.typography.bodyMedium,
        )
        if (state.hasLoaded) {
            PermissionStatus(
                label = stringResource(R.string.permissions_background_title),
                granted = state.permissions.backgroundLocationGranted,
            )
        }
        if (!state.permissions.canRequestBackground) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.permissions_background_needs_precise),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = onOpenAppSettings,
            enabled = state.permissions.canRequestBackground,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.permissions_open_app_settings))
        }
    }
}

@Composable
private fun PermissionStatus(label: String, granted: Boolean) {
    Text(
        text = label + " — " + stringResource(
            if (granted) R.string.permissions_granted else R.string.permissions_not_granted,
        ),
        style = MaterialTheme.typography.titleSmall,
        color = if (granted) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.error
        },
        modifier = Modifier.padding(top = 8.dp),
    )
}
