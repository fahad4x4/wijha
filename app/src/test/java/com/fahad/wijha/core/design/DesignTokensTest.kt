package com.fahad.wijha.core.design

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DesignTokensTest {

    @Test
    fun `both palettes define every role`() {
        WijhaPalettes.roleNames.forEach { role ->
            assertEquals(role, true, WijhaPalettes.valuesOf(WijhaPalettes.Light).containsKey(role))
            assertEquals(role, true, WijhaPalettes.valuesOf(WijhaPalettes.Dark).containsKey(role))
        }
    }

    @Test
    fun `every colour is fully opaque`() {
        listOf(WijhaPalettes.Light, WijhaPalettes.Dark).forEach { palette ->
            WijhaPalettes.valuesOf(palette).forEach { (role, color) ->
                assertEquals("$role alpha", 0xFF, (color shr 24) and 0xFF)
            }
        }
    }

    @Test
    fun `palette values match the approved light design`() {
        val light = WijhaPalettes.Light
        assertEquals(0xFFF5F0E8, light.background)
        assertEquals(0xFFF2E4C4, light.surface)
        assertEquals(0xFFEBDDBF, light.surfaceVariant)
        assertEquals(0xFF7A5628, light.primary)
        assertEquals(0xFFFFFFFF, light.onPrimary)
        assertEquals(0xFFA33B2F, light.accent)
        assertEquals(0xFF3B2A16, light.textPrimary)
        assertEquals(0xFF8A7A66, light.textSecondary)
        assertEquals(0xFFC8BBA8, light.ringTrack)
        assertEquals(0xFFE3D6BE, light.divider)
        assertEquals(0xFFE7DCC6, light.nightSurface)
    }

    @Test
    fun `palette values match the approved dark design`() {
        val dark = WijhaPalettes.Dark
        assertEquals(0xFF1E1812, dark.background)
        assertEquals(0xFF2C2419, dark.surface)
        assertEquals(0xFF3A2F21, dark.surfaceVariant)
        assertEquals(0xFFD9A86A, dark.primary)
        assertEquals(0xFF1E1812, dark.onPrimary)
        assertEquals(0xFFD2644F, dark.accent)
        assertEquals(0xFFF3E9D8, dark.textPrimary)
        assertEquals(0xFFB9A88E, dark.textSecondary)
        assertEquals(0xFF5A4C3A, dark.ringTrack)
        assertEquals(0xFF4A3D2C, dark.divider)
    }

    @Test
    fun `dark palette is its own design and not an inversion`() {
        assertNotEquals(WijhaPalettes.Light.background.inv(), WijhaPalettes.Dark.background)
        assertNotEquals(WijhaPalettes.Light.primary.inv(), WijhaPalettes.Dark.primary)
    }

    @Test
    fun `spacing scale holds only the approved values`() {
        assertEquals(listOf(4, 8, 12, 16, 24, 32), WijhaSpacing.all)
    }

    @Test
    fun `shape scale holds only the approved values`() {
        assertEquals(listOf(12, 16, 24, 999), WijhaShapes.all)
    }

    @Test
    fun `elevation is zero`() {
        assertEquals(0, WijhaElevation.NONE)
    }

    @Test
    fun `known types map to categories`() {
        assertEquals(PlaceCategory.WELL, categoryFor("بير"))
        assertEquals(PlaceCategory.CAMP, categoryFor("تخييم"))
        assertEquals(PlaceCategory.FARM, categoryFor("دهنة"))
        assertEquals(PlaceCategory.WELL, categoryFor("Well"))
        assertEquals(PlaceCategory.CAMP, categoryFor("  camp  "))
    }

    @Test
    fun `unknown types fall back to the secondary text colour`() {
        assertEquals(PlaceCategory.OTHER, categoryFor("غير مصنّف"))
        assertEquals(PlaceCategory.OTHER, categoryFor(""))
        assertEquals(PlaceCategory.OTHER, categoryFor("استراحة عائلية"))

        assertEquals(
            WijhaPalettes.Light.textSecondary,
            categoryColorFor("استراحة عائلية", WijhaPalettes.Light),
        )
        assertEquals(
            WijhaPalettes.Dark.textSecondary,
            categoryColorFor("whatever", WijhaPalettes.Dark),
        )
    }

    @Test
    fun `known categories keep their own colours`() {
        assertEquals(0xFF6E8B8A, categoryColorFor("بير", WijhaPalettes.Light))
        assertEquals(0xFFA36B3E, categoryColorFor("تخييم", WijhaPalettes.Light))
        assertEquals(0xFF7D8F4E, categoryColorFor("دهنة", WijhaPalettes.Light))
    }

    @Test
    fun `type filter keeps all first and removes duplicates`() {
        val filter = buildTypeFilter("الكل", listOf("تخييم", "دهنة", "تخييم", "  ", "بير"))

        assertEquals("الكل", filter.allLabel)
        assertTrue(filter.types.isNotEmpty())
        assertEquals(filter.types.distinct(), filter.types)
        assertEquals(listOf("بير", "تخييم", "دهنة"), filter.types)
    }

    @Test
    fun `type filter with no data only offers all`() {
        val filter = buildTypeFilter("الكل", emptyList())

        assertEquals("الكل", filter.allLabel)
        assertTrue(filter.types.isEmpty())
    }
}
