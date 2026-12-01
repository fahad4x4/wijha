package com.fahad.wijha.data.import

import com.fahad.wijha.core.model.SavedLocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImportPlannerTest {

    private val well = SavedLocation("بير", "بير", 24.7136, 46.6753)
    private val camp = SavedLocation("خيمة", "تخييم", 24.7743, 46.7386)
    private val dana = SavedLocation("دهنة", "دهنة", 25.1, 46.9)

    @Test
    fun `everything is new when nothing is stored`() {
        val plan = planImport(candidates = listOf(well, camp), existing = emptyList())

        assertEquals(listOf(well, camp), plan.toInsert)
        assertEquals(0, plan.skippedCount)
    }

    @Test
    fun `stored entries are skipped`() {
        val plan = planImport(candidates = listOf(well, camp), existing = listOf(well, camp))

        assertTrue(plan.toInsert.isEmpty())
        assertEquals(2, plan.skippedCount)
    }

    @Test
    fun `only the new entries are planned for insert`() {
        val plan = planImport(candidates = listOf(well, camp, dana), existing = listOf(camp))

        assertEquals(listOf(well, dana), plan.toInsert)
        assertEquals(1, plan.skippedCount)
    }

    @Test
    fun `repeated entries inside one file are skipped once`() {
        val plan = planImport(candidates = listOf(well, well, camp), existing = emptyList())

        assertEquals(listOf(well, camp), plan.toInsert)
        assertEquals(1, plan.skippedCount)
    }

    @Test
    fun `stored ids do not affect the duplicate check`() {
        val storedWithId = well.copy(id = 42L)

        val plan = planImport(candidates = listOf(well), existing = listOf(storedWithId))

        assertTrue(plan.toInsert.isEmpty())
        assertEquals(1, plan.skippedCount)
    }

    @Test
    fun `a different coordinate is a different location`() {
        val movedWell = well.copy(latitude = well.latitude + 0.0001)

        val plan = planImport(candidates = listOf(movedWell), existing = listOf(well))

        assertEquals(listOf(movedWell), plan.toInsert)
        assertEquals(0, plan.skippedCount)
    }

    @Test
    fun `a different type is a different location`() {
        val retyped = well.copy(type = "دهنة")

        val plan = planImport(candidates = listOf(retyped), existing = listOf(well))

        assertEquals(listOf(retyped), plan.toInsert)
        assertEquals(0, plan.skippedCount)
    }

    @Test
    fun `empty candidates produce an empty plan`() {
        val plan = planImport(candidates = emptyList(), existing = listOf(well))

        assertTrue(plan.toInsert.isEmpty())
        assertEquals(0, plan.skippedCount)
    }
}
