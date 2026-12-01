package com.fahad.wijha.core.geo

import com.fahad.wijha.core.INSTRUCTION_STRAIGHT_MAX_DEGREES
import com.fahad.wijha.core.INSTRUCTION_TURN_AROUND_MIN_DEGREES
import kotlin.math.abs

/** The wording shown under the arrow; the UI translates it into Arabic or English. */
enum class TurnInstruction {
    STRAIGHT_AHEAD,
    TURN_LEFT,
    TURN_RIGHT,
    TURN_AROUND,
}

/**
 * Instruction for [relativeAngleDegrees]: straight ahead within [straightMaxDegrees] of zero,
 * turn around from [turnAroundMinDegrees] upwards, and left or right in between by sign.
 */
fun instructionFor(
    relativeAngleDegrees: Double,
    straightMaxDegrees: Double = INSTRUCTION_STRAIGHT_MAX_DEGREES,
    turnAroundMinDegrees: Double = INSTRUCTION_TURN_AROUND_MIN_DEGREES,
): TurnInstruction {
    val magnitude = abs(relativeAngleDegrees)
    return when {
        magnitude <= straightMaxDegrees -> TurnInstruction.STRAIGHT_AHEAD
        magnitude >= turnAroundMinDegrees -> TurnInstruction.TURN_AROUND
        relativeAngleDegrees > 0 -> TurnInstruction.TURN_RIGHT
        else -> TurnInstruction.TURN_LEFT
    }
}
