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
        assertEquals(0xFFF1ECEA, light.background)
        assertEquals(0xFFFBFAF8, light.surface)
        assertEquals(0xFFE8E2DC, light.surfaceVariant)
        assertEquals(0xFF35659F, light.primary)
        assertEquals(0xFFFFFFFF, light.onPrimary)
        assertEquals(0xFFC08E52, light.accent)
        assertEquals(0xFF14202B, light.onAccent)
        assertEquals(0xFFA93B32, light.danger)
        assertEquals(0xFF262F39, light.textPrimary)
        assertEquals(0xFF6F6862, light.textSecondary)
        assertEquals(0xFFDAD2CA, light.ringTrack)
        assertEquals(0xFFE4DEDA, light.divider)
        assertEquals(0xFFE8E2DC, light.nightSurface)
    }

    @Test
    fun `palette values match the approved dark design`() {
        val dark = WijhaPalettes.Dark
        assertEquals(0xFF0F1926, dark.background)
        assertEquals(0xFF182436, dark.surface)
        assertEquals(0xFF1F2E45, dark.surfaceVariant)
        assertEquals(0xFF6B9ED4, dark.primary)
        assertEquals(0xFF0F1926, dark.onPrimary)
        assertEquals(0xFFD9AA63, dark.accent)
        assertEquals(0xFF14202B, dark.onAccent)
        assertEquals(0xFFE0766A, dark.danger)
        assertEquals(0xFFF2EDE6, dark.textPrimary)
        assertEquals(0xFFA9B6C4, dark.textSecondary)
        assertEquals(0xFF2C3D52, dark.ringTrack)
        assertEquals(0xFF24334A, dark.divider)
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
