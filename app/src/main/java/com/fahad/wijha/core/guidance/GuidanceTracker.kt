package com.fahad.wijha.core.guidance

import com.fahad.wijha.core.ACCURACY_DISCARD_THRESHOLD_METERS
import com.fahad.wijha.core.geo.CircularMovingAverage
import com.fahad.wijha.core.geo.TurnInstruction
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
import kotlin.math.roundToInt

/** One reading of everything guidance shows at a moment: distance, arrow, instruction, arrival. */
data class GuidanceSnapshot(
    val target: SavedLocation?,
    val hasPosition: Boolean,
    val distanceMeters: Double?,
    val arrowAngleDegrees: Double,
    val instruction: TurnInstruction?,
    val arrived: Boolean,
    val accuracyMeters: Double,
    val isAccuracyWeak: Boolean,
    val remainingFraction: Float,
    val remainingPercent: Int,
)

/**
 * Turns a stream of position fixes and headings into guidance for one target. The screen and the
 * foreground service both use this, so the arrow and the notification can never disagree.
 */
class GuidanceTracker {

    private val smoother = CircularMovingAverage()
    private var lastTrustedFix: PositionFix? = null
    private var lastTarget: SavedLocation? = null
    private var lastArrowAngleDegrees = 0.0
    private var targetBaselineMeters: Double? = null
    private var lastSnapshot: GuidanceSnapshot? = null

    fun update(
        target: SavedLocation?,
        fix: PositionFix,
        compassHeadingDegrees: Double,
    ): GuidanceSnapshot {
        val accuracyMeters = fix.accuracyMeters
        val isAccuracyWeak = accuracyMeters > ACCURACY_DISCARD_THRESHOLD_METERS
        if (!isAccuracyWeak) {
            lastTrustedFix = fix
        }

        if (target == null) {
            lastTarget = null
            smoother.reset()
            lastArrowAngleDegrees = 0.0
            targetBaselineMeters = null
            return snapshot(
                GuidanceSnapshot(
                    target = null,
                    hasPosition = lastTrustedFix != null,
                    distanceMeters = null,
                    arrowAngleDegrees = 0.0,
                    instruction = null,
                    arrived = false,
                    accuracyMeters = accuracyMeters,
                    isAccuracyWeak = isAccuracyWeak,
                    remainingFraction = 1f,
                    remainingPercent = 100,
                ),
            )
        }

        if (target != lastTarget) {
            lastTarget = target
            smoother.reset()
            lastArrowAngleDegrees = 0.0
            targetBaselineMeters = null
        }

        if (isAccuracyWeak) {
            val previous = lastSnapshot ?: GuidanceSnapshot(
                target = target,
                hasPosition = lastTrustedFix != null,
                distanceMeters = null,
                arrowAngleDegrees = 0.0,
                instruction = null,
                arrived = false,
                accuracyMeters = accuracyMeters,
                isAccuracyWeak = true,
                remainingFraction = 1f,
                remainingPercent = 100,
            )
            return snapshot(
                previous.copy(
                    target = target,
                    hasPosition = lastTrustedFix != null,
                    accuracyMeters = accuracyMeters,
                    isAccuracyWeak = true,
                ),
            )
        }

        val distanceMeters = haversineDistanceMeters(from = fix.coordinates, to = target.coordinates)
        if (targetBaselineMeters == null || distanceMeters > targetBaselineMeters!!) {
            targetBaselineMeters = distanceMeters
        }
        val baseline = targetBaselineMeters ?: distanceMeters
        val remainingFraction = if (baseline <= 0.0) 0f else (distanceMeters / baseline).toFloat()
        val arrived = hasArrived(distanceMeters = distanceMeters, accuracyMeters = accuracyMeters)
        if (!arrived) {
            lastArrowAngleDegrees = arrowAngleFor(
                fix = fix,
                target = target,
                compassHeadingDegrees = compassHeadingDegrees,
            )
        }

        return snapshot(
            GuidanceSnapshot(
                target = target,
                hasPosition = true,
                distanceMeters = distanceMeters,
                arrowAngleDegrees = lastArrowAngleDegrees,
                instruction = if (arrived) null else instructionFor(lastArrowAngleDegrees),
                arrived = arrived,
                accuracyMeters = accuracyMeters,
                isAccuracyWeak = false,
                remainingFraction = remainingFraction.coerceIn(0f, 1f),
                remainingPercent = (remainingFraction.coerceIn(0f, 1f) * 100).roundToInt(),
            ),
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

    private fun snapshot(value: GuidanceSnapshot): GuidanceSnapshot {
        lastSnapshot = value
        return value
    }
}
