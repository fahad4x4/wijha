package com.fahad.wijha.core.design

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContrastTest {

    @Test
    fun `black on white is the maximum ratio`() {
        assertEquals(21.0, contrastRatio(0xFF000000, 0xFFFFFFFF), 0.01)
    }

    @Test
    fun `a colour against itself is one to one`() {
        assertEquals(1.0, contrastRatio(0xFF7A5628, 0xFF7A5628), 0.001)
    }

    @Test
    fun `order of the pair does not matter`() {
        val forward = contrastRatio(WijhaPalettes.Light.textPrimary, WijhaPalettes.Light.background)
        val backward = contrastRatio(WijhaPalettes.Light.background, WijhaPalettes.Light.textPrimary)
        assertEquals(forward, backward, 0.0001)
    }

    @Test
    fun `known pair of mid grey on white is about 3_9`() {
        assertEquals(3.94, contrastRatio(0xFF808080, 0xFFFFFFFF), 0.05)
    }

    @Test
    fun `light text on background passes AA`() {
        assertTrue(meetsTextContrast(WijhaPalettes.Light.textPrimary, WijhaPalettes.Light.background))
    }

    @Test
    fun `light onPrimary on primary passes AA`() {
        assertTrue(meetsTextContrast(WijhaPalettes.Light.onPrimary, WijhaPalettes.Light.primary))
    }

    @Test
    fun `dark text on background passes AA`() {
        assertTrue(meetsTextContrast(WijhaPalettes.Dark.textPrimary, WijhaPalettes.Dark.background))
    }

    @Test
    fun `dark onPrimary on primary passes AA`() {
        assertTrue(meetsTextContrast(WijhaPalettes.Dark.onPrimary, WijhaPalettes.Dark.primary))
    }

    @Test
    fun `dark secondary text passes AA`() {
        assertTrue(meetsTextContrast(WijhaPalettes.Dark.textSecondary, WijhaPalettes.Dark.background))
    }

    @Test
    fun `light secondary text keeps the approved measured ratio`() {
        assertEquals(
            3.66,
            contrastRatio(WijhaPalettes.Light.textSecondary, WijhaPalettes.Light.background),
            0.05,
        )
    }

    @Test
    fun `accent text on background passes AA in both palettes`() {
        assertTrue(meetsTextContrast(WijhaPalettes.Light.accent, WijhaPalettes.Light.background))
        assertTrue(meetsTextContrast(WijhaPalettes.Dark.accent, WijhaPalettes.Dark.background))
    }

    @Test
    fun `textPrimary on cards passes AA in both palettes`() {
        assertTrue(meetsTextContrast(WijhaPalettes.Light.textPrimary, WijhaPalettes.Light.surface))
        assertTrue(meetsTextContrast(WijhaPalettes.Dark.textPrimary, WijhaPalettes.Dark.surface))
    }

    @Test
    fun `a weak pair is rejected`() {
        assertTrue(!meetsTextContrast(0xFFC8BBA8, 0xFFF5F0E8))
    }
}
