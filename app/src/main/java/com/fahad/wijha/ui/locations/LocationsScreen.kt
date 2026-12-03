package com.fahad.wijha.ui.locations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fahad.wijha.R
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.core.model.ImportError
import com.fahad.wijha.core.model.ImportErrorReason
import com.fahad.wijha.core.model.ImportResult
import com.fahad.wijha.core.model.LocationField
import com.fahad.wijha.core.model.SavedLocation
import com.fahad.wijha.ui.components.FabButton
import com.fahad.wijha.ui.components.FilterChipRow
import com.fahad.wijha.ui.components.LocationRow
import com.fahad.wijha.ui.components.PrimaryButton
import com.fahad.wijha.ui.components.SectionHeader
import com.fahad.wijha.ui.components.WijhaCard
import com.fahad.wijha.ui.components.WijhaIconButton
import com.fahad.wijha.ui.theme.WijhaTheme
import com.fahad.wijha.ui.format.leftToRight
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
    Box(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = WijhaSpacing.S.dp),
            ) {
                Text(
                    text = stringResource(R.string.tab_locations),
                    style = MaterialTheme.typography.titleLarge,
                    color = WijhaTheme.colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(
                        R.string.locations_count,
                        leftToRight(state.groups.sumOf { it.locations.size }.toString()),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = WijhaTheme.colors.textSecondary,
                )
                WijhaIconButton(
                    painter = painterResource(R.drawable.ic_import),
                    contentDescription = stringResource(R.string.locations_import),
                    onClick = onImportClick,
                    tint = WijhaTheme.colors.textSecondary,
                )
                WijhaIconButton(
                    painter = painterResource(R.drawable.ic_export),
                    contentDescription = stringResource(R.string.locations_export),
                    onClick = onExportClick,
                    tint = WijhaTheme.colors.textSecondary,
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = WijhaSpacing.M.dp,
                    end = WijhaSpacing.M.dp,
                    top = WijhaSpacing.XXS.dp,
                    bottom = WijhaSpacing.XL.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(WijhaSpacing.XXS.dp),
            ) {
                item(key = "filters") {
                    if (state.isEmpty) {
                        WijhaCard {
                            Text(
                                text = stringResource(R.string.locations_empty),
                                style = MaterialTheme.typography.bodyLarge,
                                color = WijhaTheme.colors.textSecondary,
                            )
                            Spacer(modifier = Modifier.height(WijhaSpacing.S.dp))
                            PrimaryButton(
                                text = stringResource(R.string.list_add_location),
                                onClick = onAddClick,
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
                            modifier = Modifier.padding(vertical = WijhaSpacing.XXS.dp),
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
                    item(key = "rows-${group.type}") {
                        WijhaCard(contentPadding = PaddingValues(vertical = WijhaSpacing.XS.dp)) {
                            group.locations.forEachIndexed { index, location ->
                                if (index > 0) {
                                    HorizontalDivider(
                                        color = WijhaTheme.colors.divider,
                                        modifier = Modifier.padding(start = 80.dp),
                                    )
                                }
                                LocationRow(
                                    name = location.name,
                                    type = location.type,
                                    typeColor = categoryColorForTheme(location.type, isNightMode),
                                    isDark = isNightMode,
                                    onClick = { onLocationClick(location) },
                                )
                            }
                        }
                    }
                }
            }
        }

        FabButton(
            painter = painterResource(R.drawable.ic_plus),
            contentDescription = stringResource(R.string.list_add_location),
            onClick = onAddClick,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(WijhaSpacing.L.dp),
        )
    }
}

@Composable
private fun ImportStatus(state: LocationsUiState) {
    state.importFileError?.let { reason ->
        Spacer(modifier = Modifier.height(WijhaSpacing.XS.dp))
        Text(
            text = stringResource(R.string.locations_import_malformed) + " (" + reasonText(reason) + ")",
            style = MaterialTheme.typography.bodySmall,
            color = WijhaTheme.colors.danger,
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
        color = WijhaTheme.colors.danger,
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
