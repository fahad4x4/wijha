package com.fahad.wijha.ui.locations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fahad.wijha.R
import com.fahad.wijha.ui.locations.form.DeleteLocationDialog
import com.fahad.wijha.ui.format.leftToRight

@Composable
fun LocationDetailsScreen(
    state: LocationDetailsUiState,
    onRouteHere: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    onCancelDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val location = state.location
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (location == null) {
            if (!state.isLoading) {
                Text(
                    text = stringResource(R.string.location_details_missing),
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
            return@Column
        }

        Text(text = location.name, style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = location.type, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(
                R.string.locations_coordinates,
                leftToRight(location.latitude.toString()),
                leftToRight(location.longitude.toString()),
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onRouteHere, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.location_details_route_here))
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onEdit, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.location_details_edit))
        }
        TextButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.location_details_delete),
                color = MaterialTheme.colorScheme.error,
            )
        }
    }

    state.deleteCandidateName?.let { name ->
        DeleteLocationDialog(
            locationName = name,
            onConfirm = onConfirmDelete,
            onDismiss = onCancelDelete,
        )
    }
}
