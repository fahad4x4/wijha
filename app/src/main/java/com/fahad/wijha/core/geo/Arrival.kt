package com.fahad.wijha.core.geo

import com.fahad.wijha.core.ACCURACY_DISCARD_THRESHOLD_METERS
import com.fahad.wijha.core.ARRIVAL_RADIUS_METERS

/**
 * True when the user is inside [arrivalRadiusMeters] of the target and the fix is trustworthy,
 * meaning its [accuracyMeters] is at or below [accuracyThresholdMeters].
 */
fun hasArrived(
    distanceMeters: Double,
    accuracyMeters: Double,
    arrivalRadiusMeters: Double = ARRIVAL_RADIUS_METERS,
    accuracyThresholdMeters: Double = ACCURACY_DISCARD_THRESHOLD_METERS,
): Boolean = distanceMeters < arrivalRadiusMeters && accuracyMeters <= accuracyThresholdMeters
