package com.fahad.wijha.ui.locations

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fahad.wijha.R
import com.fahad.wijha.core.model.ImportError
import com.fahad.wijha.core.model.ImportErrorReason
import com.fahad.wijha.core.model.ImportResult
import com.fahad.wijha.core.model.LocationField
import com.fahad.wijha.core.model.SavedLocation
import com.fahad.wijha.ui.format.leftToRight
import com.fahad.wijha.ui.theme.WijhaTheme

@Composable
fun LocationsScreen(
    state: LocationsUiState,
    onImportClick: () -> Unit,
    onExportClick: () -> Unit,
    onAddClick: () -> Unit,
    onLocationClick: (SavedLocation) -> Unit,
    showSavedConfirmation: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.locations_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Row {
                TextButton(onClick = onAddClick) {
                    Text(text = stringResource(R.string.list_add_location))
                }
                TextButton(onClick = onImportClick) {
                    Text(text = stringResource(R.string.locations_import))
                }
                TextButton(onClick = onExportClick) {
                    Text(text = stringResource(R.string.locations_export))
                }
            }
        }

        if (showSavedConfirmation) {
            Text(
                text = stringResource(R.string.location_saved),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }

        ImportStatus(state = state)

        HorizontalDivider()

        if (state.isEmpty) {
            Text(
                text = stringResource(R.string.locations_empty),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(vertical = 24.dp),
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                state.groups.forEach { group ->
                    item(key = "type-${group.type}") {
                        Text(
                            text = group.type,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
                        )
                    }
                    items(items = group.locations, key = { location -> location.id ?: location.hashCode() }) { location ->
                        LocationRow(
                            location = location,
                            onClick = { onLocationClick(location) },
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationRow(location: SavedLocation, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
    ) {
        Text(text = location.name, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = "${location.type} • " + stringResource(
                R.string.locations_coordinates,
                leftToRight(location.latitude.toString()),
                leftToRight(location.longitude.toString()),
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ImportStatus(state: LocationsUiState) {
    state.importFileError?.let { reason ->
        Text(
            text = stringResource(R.string.locations_import_malformed) + " (" + reasonText(reason) + ")",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(bottom = 8.dp),
        )
    }

    state.importResult?.let { result ->
        Text(
            text = stringResource(
                R.string.locations_import_result,
                result.addedCount,
                result.skippedCount,
                result.errorCount,
            ),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        result.errors.forEach { error -> ImportErrorLine(error = error) }
    }

    state.exportOutcome?.let { outcome ->
        Text(
            text = stringResource(
                if (outcome == ExportOutcome.SAVED) R.string.locations_export_saved
                else R.string.locations_export_failed,
            ),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 8.dp),
        )
    }
}

@Composable
private fun ImportErrorLine(error: ImportError) {
    val reason = reasonText(error.reason)
    val text = error.field?.let { field ->
        stringResource(R.string.locations_import_error_with_field, error.index + 1, fieldText(field), reason)
    } ?: stringResource(R.string.locations_import_error_without_field, error.index + 1, reason)

    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
    )
}

@Composable
private fun fieldText(field: LocationField): String = stringResource(
    when (field) {
        LocationField.NAME -> R.string.field_name
        LocationField.TYPE -> R.string.field_type
        LocationField.LATITUDE -> R.string.field_latitude
        LocationField.LONGITUDE -> R.string.field_longitude
    },
)

@Composable
private fun reasonText(reason: ImportErrorReason): String = stringResource(
    when (reason) {
        ImportErrorReason.MISSING_FIELD -> R.string.reason_missing_field
        ImportErrorReason.NOT_A_NUMBER -> R.string.reason_not_a_number
        ImportErrorReason.NOT_FINITE -> R.string.reason_not_finite
        ImportErrorReason.OUT_OF_RANGE -> R.string.reason_out_of_range
        ImportErrorReason.MALFORMED_FILE -> R.string.reason_malformed_file
    },
)

@Preview(showBackground = true)
@Composable
private fun LocationsScreenPreview() {
    WijhaTheme {
        LocationsScreen(
            state = LocationsUiState(
                groups = listOf(
                    LocationGroup(
                        type = "بير",
                        locations = listOf(SavedLocation("بير الشمالي", "بير", 24.7136, 46.6753, 1)),
                    ),
                    LocationGroup(
                        type = "تخييم",
                        locations = listOf(SavedLocation("خيمة", "تخييم", 24.7743, 46.7386, 2)),
                    ),
                ),
                importResult = ImportResult(addedCount = 3, errors = emptyList(), skippedCount = 1),
            ),
            onImportClick = {},
            onExportClick = {},
            onAddClick = {},
            onLocationClick = {},
        )
    }
}
