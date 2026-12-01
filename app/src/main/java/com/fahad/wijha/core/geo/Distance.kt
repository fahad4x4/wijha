package com.fahad.wijha.core.geo

import com.fahad.wijha.core.EARTH_MEAN_RADIUS_METERS
import com.fahad.wijha.core.model.Coordinates
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/** Great-circle distance between [from] and [to] in meters, using the haversine formula. */
fun haversineDistanceMeters(from: Coordinates, to: Coordinates): Double {
    val fromLatitude = from.latitude.toRadians()
    val toLatitude = to.latitude.toRadians()
    val halfDeltaLatitude = (to.latitude - from.latitude).toRadians() / 2
    val halfDeltaLongitude = (to.longitude - from.longitude).toRadians() / 2

    val sinHalfDeltaLatitude = sin(halfDeltaLatitude)
    val sinHalfDeltaLongitude = sin(halfDeltaLongitude)
    val a = sinHalfDeltaLatitude * sinHalfDeltaLatitude +
        cos(fromLatitude) * cos(toLatitude) * sinHalfDeltaLongitude * sinHalfDeltaLongitude

    return 2 * EARTH_MEAN_RADIUS_METERS * asin(min(1.0, sqrt(a)))
}
