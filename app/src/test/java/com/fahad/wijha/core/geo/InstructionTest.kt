package com.fahad.wijha.core.geo

import com.fahad.wijha.core.geo.TurnInstruction.STRAIGHT_AHEAD
import com.fahad.wijha.core.geo.TurnInstruction.TURN_AROUND
import com.fahad.wijha.core.geo.TurnInstruction.TURN_LEFT
import com.fahad.wijha.core.geo.TurnInstruction.TURN_RIGHT
import org.junit.Assert.assertEquals
import org.junit.Test

class InstructionTest {

    @Test
    fun `zero degrees reads straight ahead`() {
        assertEquals(STRAIGHT_AHEAD, instructionFor(0.0))
    }

    @Test
    fun `the straight ahead band is inclusive`() {
        assertEquals(STRAIGHT_AHEAD, instructionFor(20.0))
        assertEquals(STRAIGHT_AHEAD, instructionFor(-20.0))
    }

    @Test
    fun `just past the straight ahead band turns right or left`() {
        assertEquals(TURN_RIGHT, instructionFor(20.1))
        assertEquals(TURN_LEFT, instructionFor(-20.1))
    }

    @Test
    fun `a quarter turn reads right or left`() {
        assertEquals(TURN_RIGHT, instructionFor(45.0))
        assertEquals(TURN_LEFT, instructionFor(-45.0))
        assertEquals(TURN_RIGHT, instructionFor(90.0))
        assertEquals(TURN_LEFT, instructionFor(-90.0))
    }

    @Test
    fun `the turn around band starts at one hundred fifty degrees`() {
        assertEquals(TURN_RIGHT, instructionFor(149.9))
        assertEquals(TURN_LEFT, instructionFor(-149.9))
        assertEquals(TURN_AROUND, instructionFor(150.0))
        assertEquals(TURN_AROUND, instructionFor(-150.0))
    }

    @Test
    fun `angles behind the user read turn around`() {
        assertEquals(TURN_AROUND, instructionFor(179.0))
        assertEquals(TURN_AROUND, instructionFor(-179.0))
        assertEquals(TURN_AROUND, instructionFor(-180.0))
    }

    @Test
    fun `custom thresholds are honoured`() {
        assertEquals(STRAIGHT_AHEAD, instructionFor(30.0, straightMaxDegrees = 30.0))
        assertEquals(TURN_RIGHT, instructionFor(31.0, straightMaxDegrees = 30.0))
        assertEquals(TURN_AROUND, instructionFor(100.0, turnAroundMinDegrees = 100.0))
        assertEquals(TURN_RIGHT, instructionFor(99.0, turnAroundMinDegrees = 100.0))
    }
}
