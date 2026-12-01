package com.fahad.wijha.core.geo

import com.fahad.wijha.core.model.Coordinates
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/** Initial bearing from [from] to [to] in degrees clockwise from true north, in `0.0 until 360.0`. */
fun initialBearingDegrees(from: Coordinates, to: Coordinates): Double {
    val fromLatitude = from.latitude.toRadians()
    val toLatitude = to.latitude.toRadians()
    val deltaLongitude = (to.longitude - from.longitude).toRadians()

    val east = sin(deltaLongitude) * cos(toLatitude)
    val north = cos(fromLatitude) * sin(toLatitude) -
        sin(fromLatitude) * cos(toLatitude) * cos(deltaLongitude)

    return normalizeDegrees(atan2(east, north).toDegrees())
}
