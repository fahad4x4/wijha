package com.fahad.wijha.ui.locations.form

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fahad.wijha.R

@Composable
fun ManualAddRoute(
    onDone: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ManualAddViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.exit) {
        if (state.exit != null) {
            viewModel.consumeExit()
            onDone()
        }
    }

    LocationFormScreen(
        title = stringResource(R.string.add_location_title),
        state = state,
        onNameChange = viewModel::onNameChange,
        onTypeChange = viewModel::onTypeChange,
        onLatitudeChange = viewModel::onLatitudeChange,
        onLongitudeChange = viewModel::onLongitudeChange,
        onSave = viewModel::save,
        modifier = modifier,
    )
}

@Composable
fun EditLocationRoute(
    onBack: () -> Unit,
    onDeleted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditLocationViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.exit) {
        when (state.exit) {
            FormExit.SAVED, FormExit.DELETED -> {
                viewModel.consumeExit()
                if (state.exit == FormExit.DELETED) onDeleted() else onBack()
            }

            null -> Unit
        }
    }

    LocationFormScreen(
        title = stringResource(R.string.edit_location_title),
        state = state,
        onNameChange = viewModel::onNameChange,
        onTypeChange = viewModel::onTypeChange,
        onLatitudeChange = viewModel::onLatitudeChange,
        onLongitudeChange = viewModel::onLongitudeChange,
        onSave = viewModel::save,
        modifier = modifier,
        actions = {
            if (state.isEditing) {
                TextButton(
                    onClick = viewModel::requestDelete,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.location_details_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
    )

    state.deleteCandidateName?.let { name ->
        DeleteLocationDialog(
            locationName = name,
            onConfirm = viewModel::confirmDelete,
            onDismiss = viewModel::cancelDelete,
        )
    }
}
