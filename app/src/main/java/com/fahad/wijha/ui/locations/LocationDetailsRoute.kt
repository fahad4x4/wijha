package com.fahad.wijha.ui.locations

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LocationDetailsRoute(
    onOpenArrow: () -> Unit,
    onEdit: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    isNightMode: Boolean = false,
    viewModel: LocationDetailsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.exit) {
        when (state.exit) {
            DetailsExit.TO_ARROW -> {
                viewModel.exitHandled()
                onOpenArrow()
            }

            DetailsExit.BACK -> {
                viewModel.exitHandled()
                onBack()
            }

            null -> Unit
        }
    }

    LocationDetailsScreen(
        state = state,
        onRouteHere = viewModel::routeToLocation,
        onEdit = onEdit,
        onBack = onBack,
        isNightMode = isNightMode,
        onDelete = viewModel::requestDelete,
        onConfirmDelete = viewModel::confirmDelete,
        onCancelDelete = viewModel::cancelDelete,
        modifier = modifier,
    )
}
