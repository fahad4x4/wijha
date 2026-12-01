package com.fahad.wijha.ui.locations.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.fahad.wijha.R
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.ui.components.PrimaryButton
import com.fahad.wijha.ui.components.WijhaCard
import com.fahad.wijha.ui.components.WijhaTextButton
import com.fahad.wijha.ui.components.WijhaTopBar
import com.fahad.wijha.ui.theme.WijhaTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LocationFormScreen(
    title: String,
    state: LocationFormUiState,
    onNameChange: (String) -> Unit,
    onTypeChange: (String) -> Unit,
    onLatitudeChange: (String) -> Unit,
    onLongitudeChange: (String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onDelete: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding(),
    ) {
        WijhaTopBar(title = title, onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(WijhaSpacing.M.dp),
            verticalArrangement = Arrangement.spacedBy(WijhaSpacing.S.dp),
        ) {
            WijhaCard {
                FormField(
                    label = stringResource(R.string.form_name_label),
                    value = state.name,
                    onValueChange = onNameChange,
                    error = if (state.nameRequired) stringResource(R.string.form_error_required) else null,
                )
                FormField(
                    label = stringResource(R.string.form_type_label),
                    value = state.type,
                    onValueChange = onTypeChange,
                    error = when {
                        state.typeRequired -> stringResource(R.string.form_error_required)
                        state.nameDuplicate -> stringResource(R.string.form_error_duplicate_name)
                        state.nearbyDuplicateName != null ->
                            stringResource(R.string.form_error_duplicate_nearby, state.nearbyDuplicateName)
                        else -> null
                    },
                )

                if (state.typeSuggestions.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.form_type_suggestions),
                        style = MaterialTheme.typography.labelSmall,
                        color = WijhaTheme.colors.textSecondary,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(WijhaSpacing.XS.dp)) {
                        state.typeSuggestions.forEach { suggestion ->
                            AssistChip(
                                onClick = { onTypeChange(suggestion) },
                                label = {
                                    Text(
                                        text = suggestion,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                            )
                        }
                    }
                }
            }

            WijhaCard {
                FormField(
                    label = stringResource(R.string.form_latitude_label),
                    value = state.latitude,
                    onValueChange = onLatitudeChange,
                    error = when {
                        state.latitudeRequired -> stringResource(R.string.form_error_required)
                        state.latitudeInvalid -> stringResource(R.string.form_error_invalid_coordinate)
                        else -> null
                    },
                    numeric = true,
                )
                FormField(
                    label = stringResource(R.string.form_longitude_label),
                    value = state.longitude,
                    onValueChange = onLongitudeChange,
                    error = when {
                        state.longitudeRequired -> stringResource(R.string.form_error_required)
                        state.longitudeInvalid -> stringResource(R.string.form_error_invalid_coordinate)
                        else -> null
                    },
                    numeric = true,
                )
            }

            PrimaryButton(onClick = onSave, text = stringResource(R.string.form_save))
            if (onDelete != null && state.isEditing) {
                WijhaTextButton(
                    text = stringResource(R.string.location_details_delete),
                    onClick = onDelete,
                    accent = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(modifier = Modifier.height(WijhaSpacing.M.dp))
        }
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    numeric: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label, style = MaterialTheme.typography.labelSmall) },
        isError = error != null,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.merge(
            if (numeric) TextStyle(textDirection = TextDirection.Ltr) else TextStyle.Default,
        ),
        keyboardOptions = if (numeric) {
            KeyboardOptions(keyboardType = KeyboardType.Decimal)
        } else {
            KeyboardOptions.Default
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = WijhaTheme.colors.primary,
            unfocusedBorderColor = WijhaTheme.colors.divider,
            focusedTextColor = WijhaTheme.colors.textPrimary,
            unfocusedTextColor = WijhaTheme.colors.textPrimary,
            focusedLabelColor = WijhaTheme.colors.primary,
            unfocusedLabelColor = WijhaTheme.colors.textSecondary,
            cursorColor = WijhaTheme.colors.primary,
            focusedContainerColor = WijhaTheme.colors.surface,
            unfocusedContainerColor = WijhaTheme.colors.surface,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = WijhaSpacing.XXS.dp),
    )
    if (error != null) {
        Text(
            text = error,
            style = MaterialTheme.typography.bodySmall,
            color = WijhaTheme.colors.accent,
        )
    }
}
