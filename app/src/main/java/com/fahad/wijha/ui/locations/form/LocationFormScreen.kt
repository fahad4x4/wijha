package com.fahad.wijha.ui.locations.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.ui.text.input.KeyboardType
import com.fahad.wijha.R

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
    actions: @Composable () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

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
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.typeSuggestions.forEach { suggestion ->
                    AssistChip(
                        onClick = { onTypeChange(suggestion) },
                        label = { Text(text = suggestion) },
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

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

        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.form_save))
        }
        actions()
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
        label = { Text(text = label) },
        isError = error != null,
        singleLine = true,
        textStyle = if (numeric) TextStyle(textDirection = TextDirection.Ltr) else TextStyle.Default,
        keyboardOptions = if (numeric) {
            KeyboardOptions(keyboardType = KeyboardType.Decimal)
        } else {
            KeyboardOptions.Default
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
    )
    if (error != null) {
        Text(
            text = error,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
    }
    Spacer(modifier = Modifier.height(12.dp))
}
