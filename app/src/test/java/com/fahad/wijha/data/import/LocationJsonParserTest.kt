package com.fahad.wijha.data.import

import com.fahad.wijha.core.model.ImportError
import com.fahad.wijha.core.model.ImportErrorReason
import com.fahad.wijha.core.model.LocationField
import com.fahad.wijha.core.model.SavedLocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationJsonParserTest {

    private fun parsed(json: String): ParsedLocations =
        (LocationJsonParser.parse(json) as LocationFileParseResult.Parsed).value

    @Test
    fun `valid file yields every location`() {
        val result = parsed(
            """
            {
              "locations": [
                { "name": "بير", "type": "بير", "latitude": 24.7136, "longitude": 46.6753 },
                { "name": "خيمة", "type": "تخييم", "latitude": 24.7743, "longitude": 46.7386 },
                { "name": "دهنة", "type": "دهنة", "latitude": 25.1, "longitude": 46.9 }
              ]
            }
            """.trimIndent(),
        )

        assertEquals(3, result.locations.size)
        assertTrue(result.errors.isEmpty())
        assertEquals(
            SavedLocation("بير", "بير", 24.7136, 46.6753),
            result.locations.first(),
        )
    }

    @Test
    fun `empty array is a valid empty file`() {
        val result = parsed("""{ "locations": [] }""")

        assertTrue(result.locations.isEmpty())
        assertTrue(result.errors.isEmpty())
    }

    @Test
    fun `missing name is reported and the rest is kept`() {
        val result = parsed(
            """
            {
              "locations": [
                { "type": "بير", "latitude": 24.7136, "longitude": 46.6753 },
                { "name": "خيمة", "type": "تخييم", "latitude": 24.7743, "longitude": 46.7386 }
              ]
            }
            """.trimIndent(),
        )

        assertEquals(1, result.locations.size)
        assertEquals(listOf(ImportError(0, LocationField.NAME, ImportErrorReason.MISSING_FIELD)), result.errors)
    }

    @Test
    fun `blank name and blank type are treated as missing`() {
        val result = parsed(
            """
            {
              "locations": [
                { "name": "   ", "type": "بير", "latitude": 24.7, "longitude": 46.6 },
                { "name": "خيمة", "type": "", "latitude": 24.7, "longitude": 46.6 }
              ]
            }
            """.trimIndent(),
        )

        assertEquals(0, result.locations.size)
        assertEquals(LocationField.NAME, result.errors[0].field)
        assertEquals(LocationField.TYPE, result.errors[1].field)
    }

    @Test
    fun `missing coordinate is reported as missing field`() {
        val result = parsed(
            """
            { "locations": [ { "name": "بير", "type": "بير", "longitude": 46.6753 } ] }
            """.trimIndent(),
        )

        assertEquals(LocationField.LATITUDE, result.errors.single().field)
        assertEquals(ImportErrorReason.MISSING_FIELD, result.errors.single().reason)
    }

    @Test
    fun `null coordinate is reported as missing field`() {
        val result = parsed(
            """
            { "locations": [ { "name": "بير", "type": "بير", "latitude": null, "longitude": 46.6753 } ] }
            """.trimIndent(),
        )

        assertEquals(ImportErrorReason.MISSING_FIELD, result.errors.single().reason)
    }

    @Test
    fun `out of range latitude is reported`() {
        val result = parsed(
            """
            { "locations": [ { "name": "بير", "type": "بير", "latitude": 91.0, "longitude": 46.6753 } ] }
            """.trimIndent(),
        )

        assertEquals(ImportError(0, LocationField.LATITUDE, ImportErrorReason.OUT_OF_RANGE, "بير"), result.errors.single())
        assertTrue(result.locations.isEmpty())
    }

    @Test
    fun `out of range longitude is reported`() {
        val result = parsed(
            """
            { "locations": [ { "name": "بير", "type": "بير", "latitude": 24.7, "longitude": -181.0 } ] }
            """.trimIndent(),
        )

        assertEquals(LocationField.LONGITUDE, result.errors.single().field)
        assertEquals(ImportErrorReason.OUT_OF_RANGE, result.errors.single().reason)
    }

    @Test
    fun `degree minute second text is rejected`() {
        val result = parsed(
            """
            { "locations": [ { "name": "بير", "type": "بير", "latitude": "24\u00b042'49\"N", "longitude": 46.6753 } ] }
            """.trimIndent(),
        )

        assertEquals(LocationField.LATITUDE, result.errors.single().field)
        assertEquals(ImportErrorReason.NOT_A_NUMBER, result.errors.single().reason)
    }

    @Test
    fun `arabic indic digits are rejected`() {
        val result = parsed(
            """
            { "locations": [ { "name": "بير", "type": "بير", "latitude": "٢٤.٧", "longitude": 46.6753 } ] }
            """.trimIndent(),
        )

        assertEquals(ImportErrorReason.NOT_A_NUMBER, result.errors.single().reason)
    }

    @Test
    fun `numeric text is accepted as a decimal`() {
        val result = parsed(
            """
            { "locations": [ { "name": "بير", "type": "بير", "latitude": "24.7136", "longitude": "46.6753" } ] }
            """.trimIndent(),
        )

        assertEquals(24.7136, result.locations.single().latitude, 0.0)
        assertEquals(46.6753, result.locations.single().longitude, 0.0)
    }

    @Test
    fun `boolean coordinate is rejected as not a number`() {
        val result = parsed(
            """
            { "locations": [ { "name": "بير", "type": "بير", "latitude": true, "longitude": 46.6753 } ] }
            """.trimIndent(),
        )

        assertEquals(ImportErrorReason.NOT_A_NUMBER, result.errors.single().reason)
    }

    @Test
    fun `non numeric infinity is reported as not finite`() {
        val result = parsed(
            """
            { "locations": [ { "name": "بير", "type": "بير", "latitude": 1e999, "longitude": 46.6753 } ] }
            """.trimIndent(),
        )

        assertEquals(ImportErrorReason.NOT_FINITE, result.errors.single().reason)
    }

    @Test
    fun `entry that is not an object is rejected without stopping the file`() {
        val result = parsed(
            """
            {
              "locations": [
                42,
                { "name": "بير", "type": "بير", "latitude": 24.7, "longitude": 46.6 }
              ]
            }
            """.trimIndent(),
        )

        assertEquals(1, result.locations.size)
        assertEquals(ImportError(0, null, ImportErrorReason.MISSING_FIELD), result.errors.single())
    }

    @Test
    fun `three valid and one invalid entry are reported separately`() {
        val result = parsed(
            """
            {
              "locations": [
                { "name": "بير", "type": "بير", "latitude": 24.7136, "longitude": 46.6753 },
                { "name": "خيمة", "type": "تخييم", "latitude": 24.7743, "longitude": 46.7386 },
                { "name": "دهنة", "type": "دهنة", "latitude": 25.1, "longitude": 46.9 },
                { "name": "خطأ", "type": "دهنة", "latitude": 100.0, "longitude": 46.9 }
              ]
            }
            """.trimIndent(),
        )

        assertEquals(3, result.locations.size)
        assertEquals(ImportError(3, LocationField.LATITUDE, ImportErrorReason.OUT_OF_RANGE, "خطأ"), result.errors.single())
    }

    @Test
    fun `malformed json is reported as a file error`() {
        val result = LocationJsonParser.parse("""{ "locations": [ { "name": "بير" } """)

        assertEquals(LocationFileParseResult.MalformedFile(ImportErrorReason.MALFORMED_FILE), result)
    }

    @Test
    fun `top level array is a file error`() {
        val result = LocationJsonParser.parse("""[ { "name": "بير" } ]""")

        assertEquals(LocationFileParseResult.MalformedFile(ImportErrorReason.MALFORMED_FILE), result)
    }

    @Test
    fun `locations that is not an array is a file error`() {
        val result = LocationJsonParser.parse("""{ "locations": "بير" }""")

        assertEquals(LocationFileParseResult.MalformedFile(ImportErrorReason.MALFORMED_FILE), result)
    }

    @Test
    fun `missing locations key is a file error`() {
        val result = LocationJsonParser.parse("""{ "places": [] }""")

        assertEquals(LocationFileParseResult.MalformedFile(ImportErrorReason.MALFORMED_FILE), result)
    }

    @Test
    fun `empty text is a file error`() {
        val result = LocationJsonParser.parse("")

        assertEquals(LocationFileParseResult.MalformedFile(ImportErrorReason.MALFORMED_FILE), result)
    }

    @Test
    fun `unknown keys are ignored`() {
        val result = parsed(
            """
            { "version": 1, "locations": [ { "name": "بير", "type": "بير", "latitude": 24.7, "longitude": 46.6, "note": "x" } ] }
            """.trimIndent(),
        )

        assertEquals(1, result.locations.size)
        assertTrue(result.errors.isEmpty())
    }
}
