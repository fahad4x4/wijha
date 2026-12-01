package com.fahad.wijha.ui.format

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TextDirectionTest {

    private val arabicTemplate = "%1\$s، %2\$s"
    private val englishTemplate = "%1\$s, %2\$s"

    @Test
    fun `value is wrapped in marks at both ends`() {
        assertEquals("\u200E11.111111\u200E", leftToRight("11.111111"))
    }

    @Test
    fun `wrapping adds no other characters`() {
        val wrapped = leftToRight("22.222222")

        assertEquals(LEFT_TO_RIGHT_MARK, wrapped.substring(0, 1))
        assertEquals(LEFT_TO_RIGHT_MARK, wrapped.takeLast(1))
        assertEquals("22.222222", wrapped.removeSurrounding(LEFT_TO_RIGHT_MARK))
    }

    @Test
    fun `latitude keeps its place before longitude in the arabic template`() {
        val line = String.format(
            Locale.ROOT,
            arabicTemplate,
            leftToRight("11.111111"),
            leftToRight("22.222222"),
        )

        assertTrue("missing marks: $line", line.contains(LEFT_TO_RIGHT_MARK))
        assertTrue("latitude not first: $line", line.indexOf("11.111111") < line.indexOf("22.222222"))
    }

    @Test
    fun `each coordinate carries its own pair of marks`() {
        val line = String.format(
            Locale.ROOT,
            arabicTemplate,
            leftToRight("11.111111"),
            leftToRight("22.222222"),
        )

        assertEquals(4, line.count { it.toString() == LEFT_TO_RIGHT_MARK })
        assertTrue(line.contains("${LEFT_TO_RIGHT_MARK}11.111111"))
        assertTrue(line.contains("${LEFT_TO_RIGHT_MARK}22.222222"))
    }

    @Test
    fun `english template keeps the same order`() {
        val line = String.format(
            Locale.ROOT,
            englishTemplate,
            leftToRight("11.111111"),
            leftToRight("22.222222"),
        )

        assertTrue(line.indexOf("11.111111") < line.indexOf("22.222222"))
        assertEquals(4, line.count { it.toString() == LEFT_TO_RIGHT_MARK })
    }

    @Test
    fun `negative and integer coordinates are wrapped too`() {
        val line = String.format(
            Locale.ROOT,
            arabicTemplate,
            leftToRight((-33.8688).toString()),
            leftToRight(151.0.toString()),
        )

        assertTrue(line.indexOf("-33.8688") < line.indexOf("151.0"))
        assertEquals(4, line.count { it.toString() == LEFT_TO_RIGHT_MARK })
    }

    @Test
    fun `separator between the two marks is left untouched`() {
        val line = String.format(
            Locale.ROOT,
            arabicTemplate,
            leftToRight("11.111111"),
            leftToRight("22.222222"),
        )

        assertTrue(line.contains("$LEFT_TO_RIGHT_MARK، $LEFT_TO_RIGHT_MARK"))
    }
}
