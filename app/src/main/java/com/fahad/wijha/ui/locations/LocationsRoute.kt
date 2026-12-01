package com.fahad.wijha.ui.locations

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private const val JSON_MIME_TYPE = "application/json"
const val EXPORT_FILE_NAME = "wijha_locations.json"

@Composable
fun LocationsRoute(
    onLocationClick: (Long) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    action: LocationsAction = LocationsAction.NONE,
    showSavedConfirmation: Boolean = false,
    isNightMode: Boolean = false,
    onSavedConfirmationShown: () -> Unit = {},
    viewModel: LocationsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri -> uri?.let(viewModel::importFrom) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(JSON_MIME_TYPE),
    ) { uri -> uri?.let(viewModel::exportTo) }

    LaunchedEffect(showSavedConfirmation) {
        if (showSavedConfirmation) onSavedConfirmationShown()
    }

    var actionHandled by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(action) {
        if (actionHandled || action == LocationsAction.NONE) return@LaunchedEffect
        actionHandled = true
        when (action) {
            LocationsAction.IMPORT -> importLauncher.launch(arrayOf(JSON_MIME_TYPE))
            LocationsAction.EXPORT -> exportLauncher.launch(EXPORT_FILE_NAME)
            LocationsAction.NONE -> Unit
        }
    }

    LocationsScreen(
        state = state,
        onImportClick = { importLauncher.launch(arrayOf(JSON_MIME_TYPE)) },
        onExportClick = { exportLauncher.launch(EXPORT_FILE_NAME) },
        onAddClick = onAddClick,
        onLocationClick = { location -> location.id?.let(onLocationClick) },
        showSavedConfirmation = showSavedConfirmation,
        isNightMode = isNightMode,
        modifier = modifier,
    )
}
