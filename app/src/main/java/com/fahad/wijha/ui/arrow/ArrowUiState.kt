package com.fahad.wijha.ui.arrow

import com.fahad.wijha.core.geo.TurnInstruction
import com.fahad.wijha.core.model.SavedLocation

data class ArrowUiState(
    val target: SavedLocation? = null,
    val hasPosition: Boolean = false,
    val distanceMeters: Double? = null,
    val arrowAngleDegrees: Float = 0f,
    val instruction: TurnInstruction? = null,
    val arrived: Boolean = false,
    val accuracyMeters: Double? = null,
    val isAccuracyWeak: Boolean = false,
    val remainingFraction: Float = 1f,
    val remainingPercent: Int = 100,
)
