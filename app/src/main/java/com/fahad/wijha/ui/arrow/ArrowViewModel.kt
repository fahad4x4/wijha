package com.fahad.wijha.ui.arrow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fahad.wijha.core.guidance.GuidanceSnapshot
import com.fahad.wijha.core.guidance.GuidanceTracker
import com.fahad.wijha.core.guidance.RestoredTarget
import com.fahad.wijha.core.guidance.isTargetStillSaved
import com.fahad.wijha.core.guidance.resolveRestoredTarget
import com.fahad.wijha.data.repository.GuidanceStopper
import com.fahad.wijha.data.repository.LocationRepository
import com.fahad.wijha.data.settings.SettingsRepository
import com.fahad.wijha.data.source.CompassSource
import com.fahad.wijha.data.source.LocationSource
import com.fahad.wijha.service.GuidanceServiceStarter
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@HiltViewModel
class ArrowViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    private val settingsRepository: SettingsRepository,
    private val guidanceStopper: GuidanceStopper,
    private val guidanceService: GuidanceServiceStarter,
    locationSource: LocationSource,
    compassSource: CompassSource,
) : ViewModel() {

    private val tracker = GuidanceTracker()
    private var guidanceRunning = false

    private val _uiState = MutableStateFlow(ArrowUiState())
    val uiState: StateFlow<ArrowUiState> = _uiState.asStateFlow()

    init {
        restoreActiveTarget()
        viewModelScope.launch {
            combine(
                locationRepository.selectedTarget,
                locationSource.positionUpdates(),
                compassSource.headingUpdates(),
            ) { target, fix, headingDegrees -> Reading(target, fix, headingDegrees) }
                .collect { reading ->
                    syncService(hasTarget = reading.target != null)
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

    fun stopGuidance() {
        guidanceStopper.stop()
    }

    /**
     * On the first saved-locations emission, bring back the stored target if it still exists, and
     * from then on clear guidance as soon as the active target is deleted. Never starts the
     * foreground service by itself: that only happens when guidance is selected in the app.
     */
    private fun restoreActiveTarget() {
        viewModelScope.launch {
            var firstEmission = true
            locationRepository.observeLocations().collect { locations ->
                if (firstEmission) {
                    firstEmission = false
                    when (val restored = resolveRestoredTarget(settingsRepository.activeTargetId.first(), locations)) {
                        is RestoredTarget.Restore -> locationRepository.selectTarget(restored.location)
                        RestoredTarget.Clear -> {
                            settingsRepository.setActiveTargetId(null)
                            locationRepository.clearTarget()
                        }

                        RestoredTarget.None -> Unit
                    }
                    return@collect
                }

                val target = locationRepository.selectedTarget.value
                if (!isTargetStillSaved(target, locations)) {
                    locationRepository.clearTarget()
                    settingsRepository.setActiveTargetId(null)
                }
            }
        }
    }

    private fun syncService(hasTarget: Boolean) {
        if (hasTarget && !guidanceRunning) {
            guidanceRunning = true
            guidanceService.start()
        } else if (!hasTarget && guidanceRunning) {
            guidanceRunning = false
            guidanceService.stop()
        }
    }

    override fun onCleared() {
        super.onCleared()
        guidanceRunning = false
        guidanceService.stop()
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
