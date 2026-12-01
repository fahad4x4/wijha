package com.fahad.wijha.data.import

import com.fahad.wijha.core.model.ImportError
import com.fahad.wijha.core.model.ImportErrorReason
import com.fahad.wijha.core.model.LocationField
import com.fahad.wijha.core.model.SavedLocation
import com.fahad.wijha.core.validation.CoordinateError
import com.fahad.wijha.core.validation.parseDecimalDegrees
import com.fahad.wijha.core.validation.validateCoordinates
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull

private const val LOCATIONS_KEY = "locations"

data class ParsedLocations(
    val locations: List<SavedLocation>,
    val errors: List<ImportError>,
)

sealed interface LocationFileParseResult {
    data class Parsed(val value: ParsedLocations) : LocationFileParseResult

    data class MalformedFile(val reason: ImportErrorReason) : LocationFileParseResult
}

/**
 * Reads the locations file described in Doc/03. Entries that fail validation are reported in
 * [ParsedLocations.errors] and never stop the remaining entries; a broken file is reported once.
 */
object LocationJsonParser {

    fun parse(json: String): LocationFileParseResult {
        val root = try {
            Json.parseToJsonElement(json)
        } catch (error: SerializationException) {
            return LocationFileParseResult.MalformedFile(ImportErrorReason.MALFORMED_FILE)
        } catch (error: IllegalArgumentException) {
            return LocationFileParseResult.MalformedFile(ImportErrorReason.MALFORMED_FILE)
        }

        val entries = (root as? JsonObject)?.get(LOCATIONS_KEY) as? JsonArray
            ?: return LocationFileParseResult.MalformedFile(ImportErrorReason.MALFORMED_FILE)

        val locations = mutableListOf<SavedLocation>()
        val errors = mutableListOf<ImportError>()
        entries.forEachIndexed { index, element ->
            when (val outcome = parseEntry(index, element)) {
                is EntryOutcome.Accepted -> locations += outcome.location
                is EntryOutcome.Rejected -> errors += outcome.error
            }
        }
        return LocationFileParseResult.Parsed(ParsedLocations(locations = locations, errors = errors))
    }

    private fun parseEntry(index: Int, element: JsonElement): EntryOutcome {
        val entry = element as? JsonObject
            ?: return reject(index, field = null, reason = ImportErrorReason.MISSING_FIELD)

        val name = entry.text(LOCATIONS_KEY_FIELD_NAME)
            ?: return reject(index, LocationField.NAME, ImportErrorReason.MISSING_FIELD)
        val type = entry.text(LOCATIONS_KEY_FIELD_TYPE)
            ?: return reject(index, LocationField.TYPE, ImportErrorReason.MISSING_FIELD, name)

        val latitude = when (val read = entry.coordinate(LOCATIONS_KEY_FIELD_LATITUDE)) {
            is CoordinateRead.Missing ->
                return reject(index, LocationField.LATITUDE, ImportErrorReason.MISSING_FIELD, name)
            is CoordinateRead.NotANumber ->
                return reject(index, LocationField.LATITUDE, ImportErrorReason.NOT_A_NUMBER, name)
            is CoordinateRead.NotFinite ->
                return reject(index, LocationField.LATITUDE, ImportErrorReason.NOT_FINITE, name)
            is CoordinateRead.Value -> read.degrees
        }
        val longitude = when (val read = entry.coordinate(LOCATIONS_KEY_FIELD_LONGITUDE)) {
            is CoordinateRead.Missing ->
                return reject(index, LocationField.LONGITUDE, ImportErrorReason.MISSING_FIELD, name)
            is CoordinateRead.NotANumber ->
                return reject(index, LocationField.LONGITUDE, ImportErrorReason.NOT_A_NUMBER, name)
            is CoordinateRead.NotFinite ->
                return reject(index, LocationField.LONGITUDE, ImportErrorReason.NOT_FINITE, name)
            is CoordinateRead.Value -> read.degrees
        }

        val coordinateErrors = validateCoordinates(latitude = latitude, longitude = longitude)
        when {
            CoordinateError.LatitudeNotFinite in coordinateErrors ->
                return reject(index, LocationField.LATITUDE, ImportErrorReason.NOT_FINITE, name)
            CoordinateError.LongitudeNotFinite in coordinateErrors ->
                return reject(index, LocationField.LONGITUDE, ImportErrorReason.NOT_FINITE, name)
            CoordinateError.LatitudeOutOfRange in coordinateErrors ->
                return reject(index, LocationField.LATITUDE, ImportErrorReason.OUT_OF_RANGE, name)
            CoordinateError.LongitudeOutOfRange in coordinateErrors ->
                return reject(index, LocationField.LONGITUDE, ImportErrorReason.OUT_OF_RANGE, name)
        }

        return EntryOutcome.Accepted(
            SavedLocation(name = name, type = type, latitude = latitude, longitude = longitude),
        )
    }

    private fun reject(
        index: Int,
        field: LocationField?,
        reason: ImportErrorReason,
        name: String? = null,
    ) = EntryOutcome.Rejected(ImportError(index = index, field = field, reason = reason, locationName = name))

    private sealed interface EntryOutcome {
        data class Accepted(val location: SavedLocation) : EntryOutcome

        data class Rejected(val error: ImportError) : EntryOutcome
    }

    private sealed interface CoordinateRead {
        data object Missing : CoordinateRead

        data object NotANumber : CoordinateRead

        data object NotFinite : CoordinateRead

        data class Value(val degrees: Double) : CoordinateRead
    }

    private fun JsonObject.text(key: String): String? {
        val value = (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.content
        return value?.takeIf { it.isNotBlank() }
    }

    private fun JsonObject.coordinate(key: String): CoordinateRead {
        val element = this[key] ?: return CoordinateRead.Missing
        if (element is JsonNull) return CoordinateRead.Missing
        val primitive = element as? JsonPrimitive ?: return CoordinateRead.NotANumber
        if (primitive.isString) {
            val degrees = parseDecimalDegrees(primitive.content) ?: return CoordinateRead.NotANumber
            return CoordinateRead.Value(degrees)
        }
        val degrees = primitive.doubleOrNull ?: return CoordinateRead.NotANumber
        return if (degrees.isFinite()) CoordinateRead.Value(degrees) else CoordinateRead.NotFinite
    }
}

private const val LOCATIONS_KEY_FIELD_NAME = "name"
private const val LOCATIONS_KEY_FIELD_TYPE = "type"
private const val LOCATIONS_KEY_FIELD_LATITUDE = "latitude"
private const val LOCATIONS_KEY_FIELD_LONGITUDE = "longitude"
