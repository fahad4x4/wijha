package com.fahad.wijha.ui.quickSave

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fahad.wijha.core.geo.isAccuracyAcceptable
import com.fahad.wijha.core.model.SavedLocation
import com.fahad.wijha.core.validation.LocationDuplicate
import com.fahad.wijha.core.validation.findPositionDuplicate
import com.fahad.wijha.core.validation.nextTemporaryNameNumber
import com.fahad.wijha.data.repository.LocationRepository
import com.fahad.wijha.data.source.LocationSource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Saves the place the user is standing at, using the first fix received after the screen opens. */
@HiltViewModel
class QuickSaveViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    private val locationSource: LocationSource,
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuickSaveUiState())
    val uiState: StateFlow<QuickSaveUiState> = _uiState.asStateFlow()

    private var started = false

    fun start(defaultNamePattern: String, defaultType: String) {
        if (started) return
        started = true
        _uiState.value = QuickSaveUiState(QuickSaveStatus.Saving)

        viewModelScope.launch {
            val fix = locationSource.positionUpdates().first()

            if (!isAccuracyAcceptable(fix.accuracyMeters)) {
                _uiState.value = QuickSaveUiState(QuickSaveStatus.WeakAccuracy)
                return@launch
            }

            val existing = locationRepository.observeLocations().first()
            val duplicate = findPositionDuplicate(candidate = fix.coordinates, existing = existing)
            if (duplicate is LocationDuplicate.Nearby) {
                _uiState.value = QuickSaveUiState(QuickSaveStatus.NearbyExists(duplicate.location))
                return@launch
            }

            val location = SavedLocation(
                name = defaultNamePattern.format(
                    nextTemporaryNameNumber(
                        existingNames = existing.map { it.name },
                        pattern = defaultNamePattern,
                    ),
                ),
                type = defaultType,
                latitude = fix.latitude,
                longitude = fix.longitude,
            )
            val id = locationRepository.addLocation(location)
            _uiState.value = QuickSaveUiState(
                QuickSaveStatus.Saved(
                    location = location.copy(id = id),
                    accuracyMeters = fix.accuracyMeters,
                ),
            )
        }
    }
}
