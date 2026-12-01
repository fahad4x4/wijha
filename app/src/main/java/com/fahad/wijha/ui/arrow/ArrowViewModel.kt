package com.fahad.wijha.ui.arrow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fahad.wijha.core.guidance.GuidanceSnapshot
import com.fahad.wijha.core.guidance.GuidanceTracker
import com.fahad.wijha.data.repository.LocationRepository
import com.fahad.wijha.data.source.CompassSource
import com.fahad.wijha.data.source.LocationSource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@HiltViewModel
class ArrowViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    locationSource: LocationSource,
    compassSource: CompassSource,
) : ViewModel() {

    private val tracker = GuidanceTracker()

    private val _uiState = MutableStateFlow(ArrowUiState())
    val uiState: StateFlow<ArrowUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                locationRepository.selectedTarget,
                locationSource.positionUpdates(),
                compassSource.headingUpdates(),
            ) { target, fix, headingDegrees -> Reading(target, fix, headingDegrees) }
                .collect { reading ->
                    _uiState.value = tracker
                        .update(
                            target = reading.target,
                            fix = reading.fix,
                            compassHeadingDegrees = reading.headingDegrees,
                        )
                        .toUiState()
                }
        }
    }

    private data class Reading(
        val target: com.fahad.wijha.core.model.SavedLocation?,
        val fix: com.fahad.wijha.core.model.PositionFix,
        val headingDegrees: Double,
    )
}

private fun GuidanceSnapshot.toUiState(): ArrowUiState = ArrowUiState(
    target = target,
    hasPosition = hasPosition,
    distanceMeters = distanceMeters,
    arrowAngleDegrees = arrowAngleDegrees.toFloat(),
    instruction = instruction,
    arrived = arrived,
    accuracyMeters = accuracyMeters,
    isAccuracyWeak = isAccuracyWeak,
    remainingFraction = remainingFraction,
    remainingPercent = remainingPercent,
)
