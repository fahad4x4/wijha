package com.fahad.wijha.core.guidance

import com.fahad.wijha.core.model.SavedLocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RestoredTargetTest {

    private val camp = SavedLocation("خيمة", "تخييم", 24.7743, 46.7386, id = 7)
    private val well = SavedLocation("بير", "بير", 24.7136, 46.6753, id = 9)
    private val existing = listOf(camp, well)

    @Test
    fun `a valid id restores its location`() {
        assertEquals(RestoredTarget.Restore(camp), resolveRestoredTarget(7L, existing))
    }

    @Test
    fun `a missing location clears the stored id`() {
        assertEquals(RestoredTarget.Clear, resolveRestoredTarget(99L, existing))
    }

    @Test
    fun `a null id leaves the no destination state`() {
        assertEquals(RestoredTarget.None, resolveRestoredTarget(null, existing))
        assertEquals(RestoredTarget.None, resolveRestoredTarget(null, emptyList()))
    }

    @Test
    fun `an empty saved list clears a stored id`() {
        assertEquals(RestoredTarget.Clear, resolveRestoredTarget(7L, emptyList()))
    }

    @Test
    fun `a missing stored value parses to null`() {
        assertNull(parseActiveTargetId(null))
    }

    @Test
    fun `a blank or corrupted value parses to null`() {
        listOf("", "   ", "abc", "7.5", "-3", "0", "999999999999999999999").forEach { raw ->
            assertNull("raw=$raw", parseActiveTargetId(raw))
        }
    }

    @Test
    fun `a numeric value parses`() {
        assertEquals(7L, parseActiveTargetId("7"))
        assertEquals(7L, parseActiveTargetId("  7  "))
        assertEquals(123456789L, parseActiveTargetId("123456789"))
    }

    @Test
    fun `the active target is still saved while its row exists`() {
        assertTrue(isTargetStillSaved(camp, existing))
        assertTrue(isTargetStillSaved(null, existing))
    }

    @Test
    fun `the active target is gone once its row is deleted`() {
        val deleted = existing.filterNot { it.id == camp.id }

        assertEquals(false, isTargetStillSaved(camp, deleted))
    }
}
