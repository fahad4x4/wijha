package com.fahad.wijha.core.guidance

import com.fahad.wijha.core.ACCURACY_DISCARD_THRESHOLD_METERS
import com.fahad.wijha.core.geo.TurnInstruction
import com.fahad.wijha.core.model.PositionFix
import com.fahad.wijha.core.model.SavedLocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GuidanceTrackerTest {

    private val camp = SavedLocation("خيمة", "تخييم", 24.7743, 46.7386)
    private val start = PositionFix(latitude = 24.7136, longitude = 46.6753, accuracyMeters = 5.0)

    @Test
    fun `without a target there is no distance`() {
        val snapshot = GuidanceTracker().update(target = null, fix = start, compassHeadingDegrees = 0.0)

        assertNull(snapshot.target)
        assertNull(snapshot.distanceMeters)
        assertNull(snapshot.instruction)
        assertTrue(snapshot.hasPosition)
        assertEquals(100, snapshot.remainingPercent)
    }

    @Test
    fun `a target gives distance, arrow and instruction`() {
        val snapshot = GuidanceTracker().update(target = camp, fix = start, compassHeadingDegrees = 0.0)

        assertEquals(9_296.19, snapshot.distanceMeters!!, 1.0)
        assertEquals(43.43, snapshot.arrowAngleDegrees, 0.05)
        assertEquals(TurnInstruction.TURN_RIGHT, snapshot.instruction)
        assertFalse(snapshot.arrived)
        assertFalse(snapshot.isAccuracyWeak)
        assertEquals(100, snapshot.remainingPercent)
    }

    @Test
    fun `a weak fix keeps the last good guidance`() {
        val tracker = GuidanceTracker()
        val good = tracker.update(target = camp, fix = start, compassHeadingDegrees = 0.0)

        val weak = tracker.update(
            target = camp,
            fix = PositionFix(0.0, 0.0, accuracyMeters = ACCURACY_DISCARD_THRESHOLD_METERS + 20),
            compassHeadingDegrees = 0.0,
        )

        assertTrue(weak.isAccuracyWeak)
        assertEquals(good.distanceMeters!!, weak.distanceMeters!!, 0.5)
        assertEquals(good.arrowAngleDegrees, weak.arrowAngleDegrees, 0.01)
    }

    @Test
    fun `a weak fix with no earlier reading reports no distance`() {
        val snapshot = GuidanceTracker().update(
            target = camp,
            fix = PositionFix(0.0, 0.0, accuracyMeters = 100.0),
            compassHeadingDegrees = 0.0,
        )

        assertTrue(snapshot.isAccuracyWeak)
        assertNull(snapshot.distanceMeters)
        assertFalse(snapshot.hasPosition)
    }

    @Test
    fun `arrival is reported inside the radius`() {
        val snapshot = GuidanceTracker().update(
            target = camp,
            fix = PositionFix(latitude = camp.latitude + 0.00003, longitude = camp.longitude, accuracyMeters = 3.0),
            compassHeadingDegrees = 0.0,
        )

        assertTrue(snapshot.arrived)
        assertNull(snapshot.instruction)
        assertTrue(snapshot.distanceMeters!! < 20.0)
    }

    @Test
    fun `the arrow angle freezes once arrived`() {
        val tracker = GuidanceTracker()
        val moving = tracker.update(target = camp, fix = start, compassHeadingDegrees = 0.0)
        val arrived = tracker.update(
            target = camp,
            fix = PositionFix(latitude = camp.latitude, longitude = camp.longitude, accuracyMeters = 3.0),
            compassHeadingDegrees = 90.0,
        )

        assertTrue(arrived.arrived)
        assertEquals(moving.arrowAngleDegrees, arrived.arrowAngleDegrees, 0.001)
    }

    @Test
    fun `consecutive headings are smoothed`() {
        val tracker = GuidanceTracker()
        tracker.update(target = camp, fix = start, compassHeadingDegrees = 0.0)

        val smoothed = tracker.update(target = camp, fix = start, compassHeadingDegrees = 20.0)

        assertEquals(33.43, smoothed.arrowAngleDegrees, 0.5)
    }

    @Test
    fun `a new target resets the smoothing window`() {
        val tracker = GuidanceTracker()
        tracker.update(target = camp, fix = start, compassHeadingDegrees = 0.0)

        val well = SavedLocation("بير", "بير", 24.7, 46.6)
        val switched = tracker.update(target = well, fix = start, compassHeadingDegrees = 0.0)

        assertEquals(well, switched.target)
        assertNotNull(switched.distanceMeters)
        assertEquals(-101.23, switched.arrowAngleDegrees, 0.5)
    }

    @Test
    fun `movement bearing drives the arrow when moving fast`() {
        val snapshot = GuidanceTracker().update(
            target = camp,
            fix = start.copy(speedMetersPerSecond = 5.0, bearingDegrees = 43.43),
            compassHeadingDegrees = 200.0,
        )

        assertEquals(0.0, snapshot.arrowAngleDegrees, 0.05)
        assertEquals(TurnInstruction.STRAIGHT_AHEAD, snapshot.instruction)
    }

    @Test
    fun `the remaining percentage shrinks as the distance closes`() {
        val tracker = GuidanceTracker()
        val far = tracker.update(target = camp, fix = start, compassHeadingDegrees = 0.0)
        val closer = tracker.update(
            target = camp,
            fix = PositionFix(latitude = camp.latitude - 0.05, longitude = camp.longitude, accuracyMeters = 5.0),
            compassHeadingDegrees = 0.0,
        )

        assertEquals(100, far.remainingPercent)
        assertTrue(closer.remainingPercent < far.remainingPercent)
        assertTrue(closer.remainingFraction < far.remainingFraction)
    }
}
