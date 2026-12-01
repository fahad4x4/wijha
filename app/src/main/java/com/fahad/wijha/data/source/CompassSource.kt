package com.fahad.wijha.data.source

import kotlinx.coroutines.flow.Flow

interface CompassSource {
    /** Device heading in degrees clockwise from north, in `0.0 until 360.0`. */
    fun headingUpdates(): Flow<Double>
}
