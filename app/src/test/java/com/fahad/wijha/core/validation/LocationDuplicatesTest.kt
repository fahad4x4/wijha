package com.fahad.wijha.core.validation

import com.fahad.wijha.core.model.Coordinates
import com.fahad.wijha.core.model.SavedLocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationDuplicatesTest {

    private val riyadh = Coordinates(24.7136, 46.6753)

    private companion object {
        const val METRES_99_9 = 0.0008984210
        const val METRES_100 = 0.0008993204
        const val METRES_150 = 0.0013489805
    }

    private val well = SavedLocation("بير الرمالية", "بير", 24.7136, 46.6753, id = 1)
    private val camp = SavedLocation("خيمة الشمال", "تخييم", 25.1000, 46.9000, id = 2)

    private val existing = listOf(well, camp)

    @Test
    fun `same name is a duplicate`() {
        val result = findNameDuplicate("بير الرمالية", existing)

        assertEquals(LocationDuplicate.SameName(well), result)
    }

    @Test
    fun `same name is a duplicate whatever the spacing and case`() {
        assertEquals(LocationDuplicate.SameName(well), findNameDuplicate("  بير   الرمالية ", existing))

        val latin = SavedLocation("Camp North", "تخييم", 25.0, 46.0, id = 9)
        assertEquals(
            LocationDuplicate.SameName(latin),
            findNameDuplicate("camp   NORTH", listOf(latin)),
        )
    }

    @Test
    fun `different name is not a duplicate`() {
        assertEquals(LocationDuplicate.None, findNameDuplicate("دهنة الشرق", existing))
    }

    @Test
    fun `the edited location is excluded from its own name check`() {
        assertEquals(LocationDuplicate.SameName(well), findNameDuplicate("بير الرمالية", existing))
        assertEquals(
            LocationDuplicate.None,
            findNameDuplicate("بير الرمالية", existing, excludedId = 1L),
        )
    }

    @Test
    fun `blank name is never a duplicate`() {
        assertEquals(LocationDuplicate.None, findNameDuplicate("   ", existing))
    }

    @Test
    fun `a position inside the radius is a duplicate`() {
        val candidate = Coordinates(24.7136 + METRES_99_9, 46.6753)

        val result = findPositionDuplicate(candidate, listOf(well))

        assertTrue(result is LocationDuplicate.Nearby)
        val nearby = result as LocationDuplicate.Nearby
        assertEquals(well, nearby.location)
        assertEquals(99.9, nearby.distanceMeters, 0.05)
    }

    @Test
    fun `a position exactly on the radius is not a duplicate`() {
        val candidate = Coordinates(24.7136 + METRES_100, 46.6753)

        assertEquals(LocationDuplicate.None, findPositionDuplicate(candidate, listOf(well)))
    }

    @Test
    fun `a position one hundred fifty meters away is not a duplicate`() {
        val candidate = Coordinates(24.7136 + METRES_150, 46.6753)

        assertEquals(LocationDuplicate.None, findPositionDuplicate(candidate, listOf(well)))
    }

    @Test
    fun `a position inside the radius with a custom radius is handled`() {
        val candidate = Coordinates(24.7150, 46.6753)
        assertEquals(
            LocationDuplicate.None,
            findPositionDuplicate(candidate, listOf(well), radiusMeters = 100.0),
        )
        assertTrue(
            findPositionDuplicate(candidate, listOf(well), radiusMeters = 200.0) is LocationDuplicate.Nearby,
        )
    }

    @Test
    fun `a position far away is not a duplicate`() {
        val candidate = Coordinates(25.1000 + METRES_150, 46.9000)

        assertEquals(LocationDuplicate.None, findPositionDuplicate(candidate, listOf(camp)))
    }

    @Test
    fun `the edited location is excluded from its own position check`() {
        assertTrue(findPositionDuplicate(riyadh, existing) is LocationDuplicate.Nearby)
        assertEquals(
            LocationDuplicate.None,
            findPositionDuplicate(riyadh, existing, excludedId = 1L),
        )
    }

    @Test
    fun `the nearest clash is the one reported`() {
        val near = SavedLocation("قريب", "دهنة", 24.7140, 46.6753, id = 5)
        val far = SavedLocation("بعيد", "دهنة", 24.7145, 46.6753, id = 6)

        val result = findPositionDuplicate(riyadh, listOf(far, near)) as LocationDuplicate.Nearby

        assertEquals(near, result.location)
    }

    @Test
    fun `name clash wins over a nearby clash`() {
        val result = findDuplicate("بير الرمالية", Coordinates(24.7136, 46.6753), existing)

        assertEquals(LocationDuplicate.SameName(well), result)
    }

    @Test
    fun `position clash is reported when the name is free`() {
        val result = findDuplicate("اسم جديد", riyadh, existing)

        assertTrue(result is LocationDuplicate.Nearby)
        assertEquals(well, (result as LocationDuplicate.Nearby).location)
    }

    @Test
    fun `a free name and a far position is not a duplicate`() {
        assertEquals(
            LocationDuplicate.None,
            findDuplicate("اسم جديد", Coordinates(26.0, 47.0), existing),
        )
    }

    @Test
    fun `empty saved list never clashes`() {
        assertEquals(LocationDuplicate.None, findDuplicate("بير", riyadh, emptyList()))
    }
}
