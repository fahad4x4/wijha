package com.fahad.wijha.data.json

import com.fahad.wijha.core.model.SavedLocation
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.double
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationJsonWriterTest {

    private val well = SavedLocation("بير", "بير", 24.7136, 46.6753)
    private val camp = SavedLocation("خيمة", "تخييم", 24.7743, 46.7386)
    private val dana = SavedLocation("دهنة", "دهنة", 25.1, 46.9)

    @Test
    fun `exported file has the documented schema and no extra fields`() {
        val root = Json.parseToJsonElement(encodeLocations(listOf(well))).jsonObject

        val entries = root["locations"]!!.jsonArray
        assertEquals(1, entries.size)
        val entry = entries[0].jsonObject
        assertEquals(setOf("name", "type", "latitude", "longitude"), entry.keys)
        assertEquals("بير", entry["name"]!!.jsonPrimitive.content)
        assertEquals("بير", entry["type"]!!.jsonPrimitive.content)
        assertEquals(24.7136, entry["latitude"]!!.jsonPrimitive.double, 0.0)
        assertEquals(46.6753, entry["longitude"]!!.jsonPrimitive.double, 0.0)
    }

    @Test
    fun `storage ids are never exported`() {
        val stored = well.copy(id = 99L)

        val encoded = encodeLocations(listOf(stored))

        assertFalse(encoded.contains("99"))
        assertFalse(encoded.contains("id"))
    }

    @Test
    fun `empty list exports an empty locations array`() {
        val root = Json.parseToJsonElement(encodeLocations(emptyList())).jsonObject

        assertTrue((root["locations"] as JsonArray).isEmpty())
    }

    @Test
    fun `round trip through the parser returns the same set with no errors`() {
        val original = listOf(well, camp, dana)

        val parsed = (LocationJsonParser.parse(encodeLocations(original)) as LocationFileParseResult.Parsed).value

        assertEquals(original, parsed.locations)
        assertTrue(parsed.errors.isEmpty())
    }

    @Test
    fun `round trip then import treats every entry as a duplicate`() {
        val original = listOf(well, camp, dana)

        val parsed = (LocationJsonParser.parse(encodeLocations(original)) as LocationFileParseResult.Parsed).value
        val plan = planImport(candidates = parsed.locations, existing = original)

        assertTrue(plan.toInsert.isEmpty())
        assertEquals(original.size, plan.skippedCount)
    }

    @Test
    fun `round trip keeps arabic text and coordinates exactly`() {
        val original = SavedLocation("بئر أم رضم", "دهنة", -24.7136, -46.6753)

        val encoded = encodeLocations(listOf(original))
        val parsed = (LocationJsonParser.parse(encoded) as LocationFileParseResult.Parsed).value

        assertEquals(original, parsed.locations.single())
    }

    @Test
    fun `exported document is a json object holding a locations array`() {
        val root: JsonObject = Json.parseToJsonElement(encodeLocations(listOf(well, camp))).jsonObject

        assertEquals(setOf("locations"), root.keys)
        assertEquals(2, root["locations"]!!.jsonArray.size)
    }
}
