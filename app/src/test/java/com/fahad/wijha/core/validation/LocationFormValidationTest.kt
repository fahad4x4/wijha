package com.fahad.wijha.core.validation

import com.fahad.wijha.core.model.SavedLocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationFormValidationTest {

    private fun errorsOf(result: LocationFormResult): List<LocationFormError> {
        assertTrue("expected invalid but was $result", result is LocationFormResult.Invalid)
        return (result as LocationFormResult.Invalid).errors
    }

    @Test
    fun `a complete form is accepted and normalized`() {
        val result = validateLocationForm(
            name = "  بير   الرمالية ",
            type = " بير ",
            latitude = "24.7136",
            longitude = "46.6753",
        )

        assertEquals(
            LocationFormResult.Valid(
                SavedLocation("بير الرمالية", "بير", 24.7136, 46.6753),
            ),
            result,
        )
    }

    @Test
    fun `arabic names and types are kept as written`() {
        val result = validateLocationForm("مزرعة الرملية", "دهنة", "25.292389", "45.873024")

        val location = (result as LocationFormResult.Valid).location
        assertEquals("مزرعة الرملية", location.name)
        assertEquals("دهنة", location.type)
    }

    @Test
    fun `an empty name is rejected`() {
        val errors = errorsOf(validateLocationForm("   ", "بير", "24.7", "46.6"))

        assertEquals(listOf(LocationFormError(LocationFormField.NAME, LocationFormProblem.MISSING)), errors)
    }

    @Test
    fun `an empty type is rejected`() {
        val errors = errorsOf(validateLocationForm("بير", "  ", "24.7", "46.6"))

        assertEquals(listOf(LocationFormError(LocationFormField.TYPE, LocationFormProblem.MISSING)), errors)
    }

    @Test
    fun `an empty coordinate is reported as missing`() {
        val errors = errorsOf(validateLocationForm("بير", "بير", "", " "))

        assertEquals(
            listOf(
                LocationFormError(LocationFormField.LATITUDE, LocationFormProblem.MISSING),
                LocationFormError(LocationFormField.LONGITUDE, LocationFormProblem.MISSING),
            ),
            errors,
        )
    }

    @Test
    fun `text that is not a decimal number is rejected`() {
        val errors = errorsOf(validateLocationForm("بير", "بير", "24.7", "abc"))

        assertEquals(
            listOf(LocationFormError(LocationFormField.LONGITUDE, LocationFormProblem.NOT_A_NUMBER)),
            errors,
        )
    }

    @Test
    fun `degree minute second text is rejected`() {
        val errors = errorsOf(validateLocationForm("بير", "بير", "24°42'49\"N", "46.6"))

        assertEquals(
            listOf(LocationFormError(LocationFormField.LATITUDE, LocationFormProblem.NOT_A_NUMBER)),
            errors,
        )
    }

    @Test
    fun `arabic indic digits are rejected`() {
        val errors = errorsOf(validateLocationForm("بير", "بير", "٢٤.٧", "46.6"))

        assertEquals(
            listOf(LocationFormError(LocationFormField.LATITUDE, LocationFormProblem.NOT_A_NUMBER)),
            errors,
        )
    }

    @Test
    fun `out of range coordinates are rejected like the importer`() {
        val errors = errorsOf(validateLocationForm("بير", "بير", "91.0", "-181.0"))

        assertEquals(
            listOf(
                LocationFormError(LocationFormField.LATITUDE, LocationFormProblem.OUT_OF_RANGE),
                LocationFormError(LocationFormField.LONGITUDE, LocationFormProblem.OUT_OF_RANGE),
            ),
            errors,
        )
    }

    @Test
    fun `boundary coordinates are accepted`() {
        listOf(
            "90.0" to "180.0",
            "-90.0" to "-180.0",
            "0.0" to "0.0",
        ).forEach { (lat, lon) ->
            val result = validateLocationForm("بير", "بير", lat, lon)
            assertTrue("rejected $lat,$lon", result is LocationFormResult.Valid)
        }
    }

    @Test
    fun `every problem is reported at once`() {
        val errors = errorsOf(validateLocationForm("", "", "", ""))

        assertEquals(4, errors.size)
        assertEquals(
            listOf(
                LocationFormField.NAME,
                LocationFormField.TYPE,
                LocationFormField.LATITUDE,
                LocationFormField.LONGITUDE,
            ),
            errors.map { it.field },
        )
    }

    @Test
    fun `numbers with surrounding spaces are accepted`() {
        val result = validateLocationForm("بير", "بير", "  24.7136 ", " 46.6753  ")

        assertEquals(24.7136, (result as LocationFormResult.Valid).location.latitude, 0.0)
        assertEquals(46.6753, result.location.longitude, 0.0)
    }
}
