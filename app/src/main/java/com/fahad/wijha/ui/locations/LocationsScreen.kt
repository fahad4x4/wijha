package com.fahad.wijha.ui.locations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fahad.wijha.R
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.core.model.ImportError
import com.fahad.wijha.core.model.ImportErrorReason
import com.fahad.wijha.core.model.ImportResult
import com.fahad.wijha.core.model.LocationField
import com.fahad.wijha.core.model.SavedLocation
import com.fahad.wijha.ui.components.FilterChipRow
import com.fahad.wijha.ui.components.ListRow
import com.fahad.wijha.ui.components.SecondaryButton
import com.fahad.wijha.ui.components.PrimaryButton
import com.fahad.wijha.ui.components.SectionHeader
import com.fahad.wijha.ui.components.WijhaActionChip
import com.fahad.wijha.ui.components.WijhaCard
import com.fahad.wijha.ui.components.WijhaTopBar
import com.fahad.wijha.ui.format.leftToRight
import com.fahad.wijha.ui.theme.WijhaTheme
import com.fahad.wijha.ui.theme.categoryColorForTheme

@Composable
fun LocationsScreen(
    state: LocationsUiState,
    onImportClick: () -> Unit,
    onExportClick: () -> Unit,
    onAddClick: () -> Unit,
    onLocationClick: (SavedLocation) -> Unit,
    showSavedConfirmation: Boolean = false,
    modifier: Modifier = Modifier,
    onSelectType: (String?) -> Unit = {},
    selectedType: String? = null,
    isNightMode: Boolean = false,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding(),
    ) {
        WijhaTopBar(
            title = stringResource(R.string.locations_title),
            trailing = {
                WijhaActionChip(
                    text = stringResource(R.string.locations_import),
                    onClick = onImportClick,
                )
            },
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = WijhaSpacing.M.dp,
                end = WijhaSpacing.M.dp,
                top = WijhaSpacing.S.dp,
                bottom = WijhaSpacing.XL.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(WijhaSpacing.XS.dp),
        ) {
            item(key = "filters") {
                if (state.isEmpty) {
                    WijhaCard {
                        Text(
                            text = stringResource(R.string.locations_empty),
                            style = MaterialTheme.typography.bodyLarge,
                            color = WijhaTheme.colors.textSecondary,
                        )
                    }
                } else {
                    FilterChipRow(
                        allLabel = stringResource(R.string.all_types),
                        types = state.types,
                        selectedType = selectedType,
                        onSelect = onSelectType,
                    )
                }
            }

            if (showSavedConfirmation) {
                item(key = "saved") {
                    Text(
                        text = stringResource(R.string.location_saved),
                        style = MaterialTheme.typography.bodyMedium,
                        color = WijhaTheme.colors.primary,
                    )
                }
            }

            item(key = "import_status") {
                ImportStatus(state = state)
            }

            state.groups.forEach { group ->
                item(key = "type-${group.type}") {
                    SectionHeader(
                        title = group.type,
                        tagColor = categoryColorForTheme(group.type, isNightMode),
                    )
                }
                items(
                    items = group.locations,
                    key = { location -> location.id ?: location.hashCode() },
                ) { location ->
                    WijhaCard(onClick = { onLocationClick(location) }) {
                        ListRow(
                            title = location.name,
                            subtitle = stringResource(
                                R.string.locations_coordinates,
                                leftToRight(location.latitude.toString()),
                                leftToRight(location.longitude.toString()),
                            ),
                            tag = location.type,
                            tagColor = categoryColorForTheme(location.type, isNightMode),
                            onClick = { onLocationClick(location) },
                        )
                    }
                }
            }

            item(key = "actions") {
                Column(
                    modifier = Modifier.padding(top = WijhaSpacing.M.dp),
                    verticalArrangement = Arrangement.spacedBy(WijhaSpacing.XS.dp),
                ) {
                    PrimaryButton(
                        text = stringResource(R.string.list_add_location),
                        onClick = onAddClick,
                    )
                    SecondaryButton(
                        text = stringResource(R.string.locations_export),
                        onClick = onExportClick,
                    )
                }
            }
        }
    }
}
@Composable
private fun ImportStatus(state: LocationsUiState) {
    state.importFileError?.let { reason ->
        Spacer(modifier = Modifier.height(WijhaSpacing.XS.dp))
        Text(
            text = stringResource(R.string.locations_import_malformed) + " (" + reasonText(reason) + ")",
            style = MaterialTheme.typography.bodySmall,
            color = WijhaTheme.colors.accent,
        )
    }

    state.importResult?.let { result ->
        Spacer(modifier = Modifier.height(WijhaSpacing.XS.dp))
        Text(
            text = stringResource(
                R.string.locations_import_result,
                result.addedCount,
                result.skippedCount,
                result.errorCount,
            ),
            style = MaterialTheme.typography.bodySmall,
            color = WijhaTheme.colors.textSecondary,
        )
        result.errors.forEach { error -> ImportErrorLine(error = error) }
    }

    state.exportOutcome?.let { outcome ->
        Spacer(modifier = Modifier.height(WijhaSpacing.XS.dp))
        Text(
            text = stringResource(
                if (outcome == ExportOutcome.SAVED) R.string.locations_export_saved
                else R.string.locations_export_failed,
            ),
            style = MaterialTheme.typography.bodySmall,
            color = WijhaTheme.colors.textSecondary,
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
        color = WijhaTheme.colors.accent,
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
