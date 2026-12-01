package com.fahad.wijha.ui.locations

import com.fahad.wijha.core.model.SavedLocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationGroupingTest {

    private val well = SavedLocation("بير", "بير", 24.7136, 46.6753, 1)
    private val camp = SavedLocation("خيمة", "تخييم", 24.7743, 46.7386, 2)
    private val tent = SavedLocation("خيمة ثانية", "تخييم", 24.78, 46.74, 3)
    private val dana = SavedLocation("دهنة", "دهنة", 25.1, 46.9, 4)

    @Test
    fun `empty list has no groups`() {
        assertTrue(groupByType(emptyList()).isEmpty())
    }

    @Test
    fun `locations are grouped by type`() {
        val groups = groupByType(listOf(well, camp, dana))

        assertEquals(3, groups.size)
        assertEquals(listOf("بير", "تخييم", "دهنة"), groups.map { it.type })
        assertEquals(listOf("بير"), groups.first().locations.map { it.name })
    }

    @Test
    fun `items inside a group are ordered by name`() {
        val groups = groupByType(listOf(tent, camp))

        assertEquals(1, groups.size)
        assertEquals(listOf("خيمة", "خيمة ثانية"), groups.single().locations.map { it.name })
    }

    @Test
    fun `every location appears exactly once`() {
        val all = listOf(well, camp, tent, dana)

        val flattened = groupByType(all).flatMap { it.locations }

        assertEquals(all.size, flattened.size)
        assertEquals(all.toSet(), flattened.toSet())
    }
}
