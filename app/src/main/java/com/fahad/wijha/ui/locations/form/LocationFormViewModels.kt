package com.fahad.wijha.ui.locations.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.fahad.wijha.data.repository.LocationRepository
import com.fahad.wijha.ui.navigation.LOCATION_ID_ARGUMENT
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class ManualAddViewModel @Inject constructor(
    locationRepository: LocationRepository,
) : LocationFormViewModel(locationRepository) {

    init {
        loadTypeSuggestions()
        updateState { it.copy(loaded = true) }
    }
}

@HiltViewModel
class EditLocationViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    savedStateHandle: SavedStateHandle,
) : LocationFormViewModel(locationRepository) {

    private val locationId: Long = savedStateHandle.get<Long>(LOCATION_ID_ARGUMENT) ?: 0L

    init {
        loadTypeSuggestions()
        viewModelScope.launch {
            val location = locationRepository.getLocation(locationId)
            updateState { state ->
                if (location == null) {
                    state.copy(loaded = true, locationId = locationId)
                } else {
                    state.withLoadedLocation(location)
                }
            }
        }
    }
}
