package com.fahad.wijha.ui.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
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
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.core.permissions.LocationPermissionState
import com.fahad.wijha.ui.components.PrimaryButton
import com.fahad.wijha.ui.components.SecondaryButton
import com.fahad.wijha.ui.components.WijhaCard
import com.fahad.wijha.ui.components.WijhaTopBar
import com.fahad.wijha.ui.theme.WijhaTheme

@Composable
fun PermissionsScreen(
    onOpenAppSettings: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    viewModel: PermissionsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { viewModel.refresh() }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

    PermissionsContent(
        state = state,
        onRequestPreciseLocation = {
            locationLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
            )
        },
        onRequestNotifications = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        onOpenAppSettings = onOpenAppSettings,
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun PermissionsContent(
    state: PermissionsUiState,
    onRequestPreciseLocation: () -> Unit,
    onRequestNotifications: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding(),
    ) {
        WijhaTopBar(title = stringResource(R.string.settings_permissions), onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(WijhaSpacing.M.dp),
        ) {
            WijhaCard {
                Text(
                    text = stringResource(R.string.permissions_precise_explanation),
                    style = MaterialTheme.typography.bodyMedium,
                    color = WijhaTheme.colors.textPrimary,
                )
                if (state.hasLoaded) {
                    PermissionStatus(
                        label = stringResource(R.string.permissions_precise_title),
                        granted = state.permissions.preciseLocationGranted,
                    )
                }
            }
            Spacer(modifier = Modifier.height(WijhaSpacing.XS.dp))
            PrimaryButton(
                text = stringResource(R.string.permissions_request_precise),
                onClick = onRequestPreciseLocation,
            )

            Spacer(modifier = Modifier.height(WijhaSpacing.S.dp))
            WijhaCard {
                Text(
                    text = stringResource(R.string.permissions_notifications_explanation),
                    style = MaterialTheme.typography.bodyMedium,
                    color = WijhaTheme.colors.textPrimary,
                )
            }
            Spacer(modifier = Modifier.height(WijhaSpacing.XS.dp))
            SecondaryButton(
                text = stringResource(R.string.permissions_request_notifications),
                onClick = onRequestNotifications,
            )

            Spacer(modifier = Modifier.height(WijhaSpacing.S.dp))
            WijhaCard {
                Text(
                    text = stringResource(R.string.permissions_background_explanation),
                    style = MaterialTheme.typography.bodyMedium,
                    color = WijhaTheme.colors.textPrimary,
                )
                if (state.hasLoaded) {
                    PermissionStatus(
                        label = stringResource(R.string.permissions_background_title),
                        granted = state.permissions.backgroundLocationGranted,
                    )
                }
                if (!state.permissions.canRequestBackground) {
                    Text(
                        text = stringResource(R.string.permissions_background_needs_precise),
                        style = MaterialTheme.typography.bodySmall,
                        color = WijhaTheme.colors.textSecondary,
                    )
                }
            }
            Spacer(modifier = Modifier.height(WijhaSpacing.XS.dp))
            SecondaryButton(
                text = stringResource(R.string.permissions_open_app_settings),
                onClick = onOpenAppSettings,
                enabled = state.permissions.canRequestBackground,
            )
            Spacer(modifier = Modifier.height(WijhaSpacing.M.dp))
        }
    }
}

@Composable
private fun PermissionStatus(label: String, granted: Boolean) {
    Text(
        text = label + " — " + stringResource(
            if (granted) R.string.permissions_granted else R.string.permissions_not_granted,
        ),
        style = MaterialTheme.typography.labelMedium,
        color = if (granted) WijhaTheme.colors.primary else WijhaTheme.colors.accent,
    )
}
