package com.fahad.wijha.ui.quickSave

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fahad.wijha.R

@Composable
fun QuickSaveRoute(
    onOpenEdit: (Long) -> Unit,
    onOpenExisting: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    isNightMode: Boolean = false,
    viewModel: QuickSaveViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val namePattern = stringResource(R.string.quick_save_default_name)
    val defaultType = stringResource(R.string.quick_save_default_type)

    LaunchedEffect(Unit) {
        viewModel.start(defaultNamePattern = namePattern, defaultType = defaultType)
    }

    QuickSaveScreen(
        state = state,
        onOpenEdit = onOpenEdit,
        onOpenExisting = onOpenExisting,
        onBack = onBack,
        modifier = modifier,
        isNightMode = isNightMode,
    )
}
