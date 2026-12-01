package com.fahad.wijha.ui.arrow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fahad.wijha.core.ACCURACY_DISCARD_THRESHOLD_METERS
import com.fahad.wijha.core.geo.CircularMovingAverage
import com.fahad.wijha.core.geo.applyArrowDeadZone
import com.fahad.wijha.core.geo.hasArrived
import com.fahad.wijha.core.geo.haversineDistanceMeters
import com.fahad.wijha.core.geo.initialBearingDegrees
import com.fahad.wijha.core.geo.instructionFor
import com.fahad.wijha.core.geo.movementHeadingDegrees
import com.fahad.wijha.core.geo.normalizeSignedDegrees
import com.fahad.wijha.core.geo.relativeAngleDegrees
import com.fahad.wijha.core.model.PositionFix
import com.fahad.wijha.core.model.SavedLocation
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

    private val smoother = CircularMovingAverage()
    private var lastTrustedFix: PositionFix? = null
    private var lastTarget: SavedLocation? = null
    private var lastArrowAngleDegrees = 0.0

    private val _uiState = MutableStateFlow(ArrowUiState())
    val uiState: StateFlow<ArrowUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                locationRepository.selectedTarget,
                locationSource.positionUpdates(),
                compassSource.headingUpdates(),
            ) { target, fix, headingDegrees -> Reading(target, fix, headingDegrees) }
                .collect { reading -> _uiState.value = stateFor(reading) }
        }
    }

    /** Temporary Phase 2 affordance: makes the last trusted fix the destination. */
    fun setTargetAtCurrentPosition(name: String, type: String) {
        val fix = lastTrustedFix ?: return
        locationRepository.selectTarget(
            SavedLocation(
                name = name,
                type = type,
                latitude = fix.latitude,
                longitude = fix.longitude,
            ),
        )
    }

    private fun stateFor(reading: Reading): ArrowUiState {
        val accuracyMeters = reading.fix.accuracyMeters
        val isAccuracyWeak = accuracyMeters > ACCURACY_DISCARD_THRESHOLD_METERS
        if (!isAccuracyWeak) {
            lastTrustedFix = reading.fix
        }

        val target = reading.target
        if (target == null) {
            lastTarget = null
            smoother.reset()
            lastArrowAngleDegrees = 0.0
            return ArrowUiState(
                hasPosition = lastTrustedFix != null,
                accuracyMeters = accuracyMeters,
                isAccuracyWeak = isAccuracyWeak,
            )
        }

        if (target != lastTarget) {
            lastTarget = target
            smoother.reset()
            lastArrowAngleDegrees = 0.0
        }

        if (isAccuracyWeak) {
            return _uiState.value.copy(
                target = target,
                hasPosition = lastTrustedFix != null,
                accuracyMeters = accuracyMeters,
                isAccuracyWeak = true,
            )
        }

        val fix = reading.fix
        val distanceMeters = haversineDistanceMeters(from = fix.coordinates, to = target.coordinates)
        val arrived = hasArrived(distanceMeters = distanceMeters, accuracyMeters = accuracyMeters)
        if (!arrived) {
            lastArrowAngleDegrees = arrowAngleFor(
                fix = fix,
                target = target,
                compassHeadingDegrees = reading.headingDegrees,
            )
        }

        return ArrowUiState(
            target = target,
            hasPosition = true,
            distanceMeters = distanceMeters,
            arrowAngleDegrees = lastArrowAngleDegrees.toFloat(),
            instruction = if (arrived) null else instructionFor(lastArrowAngleDegrees),
            arrived = arrived,
            accuracyMeters = accuracyMeters,
            isAccuracyWeak = false,
        )
    }

    private fun arrowAngleFor(
        fix: PositionFix,
        target: SavedLocation,
        compassHeadingDegrees: Double,
    ): Double {
        val targetBearingDegrees = initialBearingDegrees(from = fix.coordinates, to = target.coordinates)
        val headingDegrees = movementHeadingDegrees(
            compassHeadingDegrees = compassHeadingDegrees,
            movementBearingDegrees = fix.bearingDegrees,
            speedMetersPerSecond = fix.speedMetersPerSecond,
        )
        val relativeDegrees = relativeAngleDegrees(
            targetBearing = targetBearingDegrees,
            deviceHeading = headingDegrees,
        )
        val smoothedDegrees = normalizeSignedDegrees(smoother.add(relativeDegrees))
        return applyArrowDeadZone(smoothedDegrees)
    }

    private data class Reading(
        val target: SavedLocation?,
        val fix: PositionFix,
        val headingDegrees: Double,
    )
}
