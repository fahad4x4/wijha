package com.fahad.wijha.core.geo

import com.fahad.wijha.core.ACCURACY_DISCARD_THRESHOLD_METERS
import com.fahad.wijha.core.ARRIVAL_RADIUS_METERS
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArrivalTest {

    @Test
    fun `zero distance with a good fix means arrived`() {
        assertTrue(hasArrived(distanceMeters = 0.0, accuracyMeters = 3.0))
    }

    @Test
    fun `inside the radius with good accuracy means arrived`() {
        assertTrue(hasArrived(distanceMeters = 19.99, accuracyMeters = 5.0))
        assertTrue(hasArrived(distanceMeters = 0.5, accuracyMeters = ACCURACY_DISCARD_THRESHOLD_METERS))
    }

    @Test
    fun `inside the radius with poor accuracy is not arrived`() {
        assertFalse(hasArrived(distanceMeters = 5.0, accuracyMeters = 35.0))
        assertFalse(hasArrived(distanceMeters = 0.0, accuracyMeters = 100.0))
        assertFalse(
            hasArrived(
                distanceMeters = 1.0,
                accuracyMeters = ACCURACY_DISCARD_THRESHOLD_METERS + 0.1,
            ),
        )
    }

    @Test
    fun `outside the radius is not arrived even with good accuracy`() {
        assertFalse(hasArrived(distanceMeters = 20.0, accuracyMeters = 1.0))
        assertFalse(hasArrived(distanceMeters = 20.01, accuracyMeters = 1.0))
        assertFalse(hasArrived(distanceMeters = 9_296.19, accuracyMeters = 1.0))
    }

    @Test
    fun `outside the radius with poor accuracy is not arrived`() {
        assertFalse(hasArrived(distanceMeters = 500.0, accuracyMeters = 50.0))
    }

    @Test
    fun `a fix without accuracy is not trusted`() {
        assertFalse(hasArrived(distanceMeters = 1.0, accuracyMeters = Double.NaN))
    }

    @Test
    fun `thresholds are inclusive at accuracy and exclusive at distance`() {
        assertTrue(hasArrived(distanceMeters = ARRIVAL_RADIUS_METERS - 0.001, accuracyMeters = 30.0))
        assertFalse(hasArrived(distanceMeters = ARRIVAL_RADIUS_METERS, accuracyMeters = 30.0))
    }

    @Test
    fun `custom radius and accuracy are honoured`() {
        assertTrue(
            hasArrived(
                distanceMeters = 45.0,
                accuracyMeters = 10.0,
                arrivalRadiusMeters = 50.0,
                accuracyThresholdMeters = 15.0,
            ),
        )
        assertFalse(
            hasArrived(
                distanceMeters = 45.0,
                accuracyMeters = 20.0,
                arrivalRadiusMeters = 50.0,
                accuracyThresholdMeters = 15.0,
            ),
        )
        assertFalse(
            hasArrived(
                distanceMeters = 55.0,
                accuracyMeters = 10.0,
                arrivalRadiusMeters = 50.0,
                accuracyThresholdMeters = 15.0,
            ),
        )
    }
}
