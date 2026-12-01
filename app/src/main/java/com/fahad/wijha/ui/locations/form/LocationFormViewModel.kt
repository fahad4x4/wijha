package com.fahad.wijha.ui.locations.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fahad.wijha.core.model.SavedLocation
import com.fahad.wijha.core.validation.LocationDuplicate
import com.fahad.wijha.core.validation.LocationFormField
import com.fahad.wijha.core.validation.LocationFormProblem
import com.fahad.wijha.core.validation.LocationFormResult
import com.fahad.wijha.core.validation.findDuplicate
import com.fahad.wijha.core.validation.validateLocationForm
import com.fahad.wijha.data.repository.LocationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Form behaviour shared by the manual add and edit screens. */
abstract class LocationFormViewModel(
    private val locationRepository: LocationRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(LocationFormUiState())
    val state: StateFlow<LocationFormUiState> = _state.asStateFlow()

    protected fun updateState(transform: (LocationFormUiState) -> LocationFormUiState) {
        _state.update(transform)
    }

    protected fun loadTypeSuggestions() {
        viewModelScope.launch {
            val suggestions = locationRepository.observeLocations().first()
                .map { location -> location.type }
                .distinct()
                .sorted()
            _state.update { it.copy(typeSuggestions = suggestions) }
        }
    }

    fun onNameChange(value: String) = updateState { it.copy(name = value, nameDuplicate = false) }

    fun onTypeChange(value: String) = updateState { it.copy(type = value) }

    fun onLatitudeChange(value: String) =
        updateState { it.copy(latitude = value, latitudeInvalid = false) }

    fun onLongitudeChange(value: String) =
        updateState { it.copy(longitude = value, longitudeInvalid = false) }

    fun consumeExit() = updateState { it.copy(exit = null) }

    fun requestDelete() {
        val current = _state.value
        if (current.locationId == null || current.name.isBlank()) return
        updateState { it.copy(deleteCandidateName = current.name) }
    }

    fun cancelDelete() = updateState { it.copy(deleteCandidateName = null) }

    fun confirmDelete() {
        val id = _state.value.locationId ?: return
        val name = _state.value.name
        viewModelScope.launch {
            locationRepository.deleteLocation(id)
            updateState { it.copy(deleteCandidateName = null, deletedName = name, exit = FormExit.DELETED) }
        }
    }

    fun save() {
        val current = _state.value
        val validation = validateLocationForm(
            name = current.name,
            type = current.type,
            latitude = current.latitude,
            longitude = current.longitude,
        )

        if (validation is LocationFormResult.Invalid) {
            updateState { it.withErrors(validation.errors) }
            return
        }

        val location = (validation as LocationFormResult.Valid).location
        viewModelScope.launch {
            val existing = locationRepository.observeLocations().first()
            val duplicate = findDuplicate(
                name = location.name,
                candidate = location.coordinates,
                existing = existing,
                excludedId = current.locationId,
            )
            when (duplicate) {
                is LocationDuplicate.SameName ->
                    updateState { it.copy(nameDuplicate = true, nearbyDuplicateName = null) }

                is LocationDuplicate.Nearby ->
                    updateState {
                        it.copy(nameDuplicate = false, nearbyDuplicateName = duplicate.location.name)
                    }

                LocationDuplicate.None -> persist(location, current.locationId)
            }
        }
    }

    private suspend fun persist(location: SavedLocation, existingId: Long?) {
        if (existingId == null) {
            locationRepository.addLocation(location)
        } else {
            locationRepository.updateLocation(location.copy(id = existingId))
        }
        updateState { it.copy(exit = FormExit.SAVED) }
    }
}

private fun LocationFormUiState.withErrors(
    errors: List<com.fahad.wijha.core.validation.LocationFormError>,
): LocationFormUiState {
    fun has(field: LocationFormField, problem: LocationFormProblem) =
        errors.any { it.field == field && it.problem == problem }

    return copy(
        nameRequired = has(LocationFormField.NAME, LocationFormProblem.MISSING),
        typeRequired = has(LocationFormField.TYPE, LocationFormProblem.MISSING),
        latitudeRequired = has(LocationFormField.LATITUDE, LocationFormProblem.MISSING),
        longitudeRequired = has(LocationFormField.LONGITUDE, LocationFormProblem.MISSING),
        latitudeInvalid = has(LocationFormField.LATITUDE, LocationFormProblem.NOT_A_NUMBER) ||
            has(LocationFormField.LATITUDE, LocationFormProblem.OUT_OF_RANGE),
        longitudeInvalid = has(LocationFormField.LONGITUDE, LocationFormProblem.NOT_A_NUMBER) ||
            has(LocationFormField.LONGITUDE, LocationFormProblem.OUT_OF_RANGE),
        nameDuplicate = false,
        nearbyDuplicateName = null,
    )
}
