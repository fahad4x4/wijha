package com.fahad.wijha.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SavedLocationTest {

    @Test
    fun `name and type are kept exactly as written`() {
        val well = SavedLocation(name = "بير", type = "بير", latitude = 24.7136, longitude = 46.6753)
        assertEquals("بير", well.name)
        assertEquals("بير", well.type)
    }

    @Test
    fun `coordinates are exposed as a value object`() {
        val camp = SavedLocation(name = "خيمة", type = "تخييم", latitude = 24.7743, longitude = 46.7386)
        assertEquals(Coordinates(24.7743, 46.7386), camp.coordinates)
    }

    @Test
    fun `equality follows the four fields`() {
        val first = SavedLocation("خيمة", "تخييم", 24.7743, 46.7386)
        val second = SavedLocation("خيمة", "تخييم", 24.7743, 46.7386)
        assertEquals(first, second)
        assertFalse(first == second.copy(latitude = 24.7744))
    }

    @Test
    fun `failed import is described by field and reason`() {
        val missing = ImportError(
            index = 3,
            field = LocationField.LATITUDE,
            reason = ImportErrorReason.MISSING_FIELD,
        )
        assertEquals(3, missing.index)
        assertEquals(LocationField.LATITUDE, missing.field)
        assertEquals(ImportErrorReason.MISSING_FIELD, missing.reason)
        assertNull(missing.locationName)
    }

    @Test
    fun `import result counts added and rejected entries`() {
        val result = ImportResult(
            addedCount = 7,
            errors = listOf(
                ImportError(1, LocationField.LONGITUDE, ImportErrorReason.OUT_OF_RANGE, "ber"),
                ImportError(2, LocationField.NAME, ImportErrorReason.MISSING_FIELD),
            ),
        )
        assertEquals(2, result.errorCount)
        assertEquals(7, result.addedCount)
        assertFalse(result.isFullySuccessful)
    }

    @Test
    fun `import without errors is fully successful`() {
        val result = ImportResult(addedCount = 4, errors = emptyList())
        assertEquals(0, result.errorCount)
        assertTrue(result.isFullySuccessful)
    }
}
