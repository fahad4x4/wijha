package com.fahad.wijha.core.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class TextNormalizationTest {

    @Test
    fun `outer whitespace is trimmed`() {
        assertEquals("بير", normalizeWhitespace("  بير  "))
        assertEquals("well", normalizeWhitespace("\twell\n"))
    }

    @Test
    fun `internal whitespace runs collapse to one space`() {
        assertEquals("بير الشمالي", normalizeWhitespace("بير    الشمالي"))
        assertEquals("a b c", normalizeWhitespace("a \t\n b   c"))
    }

    @Test
    fun `blank input normalizes to empty`() {
        assertEquals("", normalizeWhitespace(""))
        assertEquals("", normalizeWhitespace("    "))
        assertEquals("", normalizeWhitespace("\n\t "))
    }

    @Test
    fun `case is folded in latin text`() {
        assertEquals("camp north", nameComparisonKey("Camp  NORTH"))
        assertEquals("well", nameComparisonKey("WELL"))
    }

    @Test
    fun `arabic text is unchanged apart from whitespace`() {
        assertEquals("مزرعة الرملية", nameComparisonKey("  مزرعة   الرملية "))
        assertEquals("دهنة", nameComparisonKey("دهنة"))
    }

    @Test
    fun `different whitespace gives the same key`() {
        assertEquals(nameComparisonKey("بير   الرمالية"), nameComparisonKey(" بير الرمالية "))
        assertEquals(nameComparisonKey("Camp North"), nameComparisonKey("camp   north"))
    }

    @Test
    fun `different names keep different keys`() {
        assertNotEquals(nameComparisonKey("بير"), nameComparisonKey("بير الشمالي"))
        assertNotEquals(nameComparisonKey("دهنة"), nameComparisonKey("تخييم"))
    }
}
