package com.fahad.wijha.ui.locations

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fahad.wijha.data.repository.LocationRepository
import com.fahad.wijha.data.settings.SettingsRepository
import com.fahad.wijha.ui.navigation.LOCATION_ID_ARGUMENT
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class LocationDetailsViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    private val settingsRepository: SettingsRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val locationId: Long = savedStateHandle.get<Long>(LOCATION_ID_ARGUMENT) ?: 0L

    private val _uiState = MutableStateFlow(LocationDetailsUiState())
    val uiState: StateFlow<LocationDetailsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            locationRepository.observeLocations()
                .map { locations -> locations.firstOrNull { location -> location.id == locationId } }
                .collect { location ->
                    _uiState.update { it.copy(location = location, isLoading = false) }
                }
        }
    }

    fun routeToLocation() {
        val location = _uiState.value.location ?: return
        locationRepository.selectTarget(location)
        viewModelScope.launch { settingsRepository.setActiveTargetId(location.id) }
        _uiState.update { it.copy(exit = DetailsExit.TO_ARROW) }
    }

    fun requestDelete() {
        val name = _uiState.value.location?.name ?: return
        _uiState.update { it.copy(deleteCandidateName = name) }
    }

    fun cancelDelete() {
        _uiState.update { it.copy(deleteCandidateName = null) }
    }

    fun confirmDelete() {
        viewModelScope.launch {
            locationRepository.deleteLocation(locationId)
            _uiState.update { it.copy(deleteCandidateName = null, exit = DetailsExit.BACK) }
        }
    }

    fun exitHandled() {
        _uiState.update { it.copy(exit = null) }
    }
}
