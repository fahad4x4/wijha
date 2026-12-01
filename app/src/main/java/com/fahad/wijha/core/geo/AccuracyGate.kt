package com.fahad.wijha.core.geo

import com.fahad.wijha.core.ACCURACY_DISCARD_THRESHOLD_METERS

/** True when a fix is accurate enough to be saved, meaning at or below the discard threshold. */
fun isAccuracyAcceptable(
    accuracyMeters: Double,
    thresholdMeters: Double = ACCURACY_DISCARD_THRESHOLD_METERS,
): Boolean = accuracyMeters <= thresholdMeters
