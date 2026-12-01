package com.fahad.wijha.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fahad.wijha.core.permissions.LocationPermissionState
import com.fahad.wijha.data.permissions.PermissionReader
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class PermissionsViewModel @Inject constructor(
    private val permissionReader: PermissionReader,
) : ViewModel() {

    private val _state = MutableStateFlow(
        LocationPermissionState(
            preciseLocationGranted = false,
            backgroundLocationGranted = false,
        ),
    )
    val state: StateFlow<LocationPermissionState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch { _state.value = permissionReader.currentState() }
    }
}
