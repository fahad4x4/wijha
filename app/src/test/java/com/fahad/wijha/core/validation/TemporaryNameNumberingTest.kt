package com.fahad.wijha.core.validation

import org.junit.Assert.assertEquals
import org.junit.Test

class TemporaryNameNumberingTest {

    private val pattern = "موقع بدون اسم %1\$d"

    @Test
    fun `the first name is number one`() {
        assertEquals(1, nextTemporaryNameNumber(emptyList(), pattern))
    }

    @Test
    fun `the number follows the highest one in use`() {
        assertEquals(
            4,
            nextTemporaryNameNumber(
                listOf("موقع بدون اسم 1", "موقع بدون اسم 2", "موقع بدون اسم 3"),
                pattern,
            ),
        )
    }

    @Test
    fun `a gap is not filled again`() {
        assertEquals(
            4,
            nextTemporaryNameNumber(
                listOf("موقع بدون اسم 1", "موقع بدون اسم 3"),
                pattern,
            ),
        )
    }

    @Test
    fun `other names and other patterns are ignored`() {
        assertEquals(
            2,
            nextTemporaryNameNumber(
                listOf("بير الرمالية", "موقع بدون اسم 1", "موقع بدون اسم ثلاث", "مكان بدون اسم 9"),
                pattern,
            ),
        )
    }

    @Test
    fun `names with surrounding spaces still count`() {
        assertEquals(6, nextTemporaryNameNumber(listOf("  موقع بدون اسم 5  "), pattern))
    }

    @Test
    fun `names that only look similar do not count`() {
        assertEquals(1, nextTemporaryNameNumber(listOf("موقع بدون اسم", "موقع بدون اسم 1b"), pattern))
    }

    @Test
    fun `a pattern without a placeholder yields one`() {
        assertEquals(1, nextTemporaryNameNumber(listOf("anything 7"), "%1\$d"))
    }
}
