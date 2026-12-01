package com.fahad.wijha.data.local

import com.fahad.wijha.core.model.SavedLocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LocationMapperTest {

    private val camp = SavedLocation(name = "خيمة", type = "تخييم", latitude = 24.7743, longitude = 46.7386)

    @Test
    fun `entity maps to the core model with its id`() {
        val entity = LocationEntity(
            id = 7,
            name = "خيمة",
            type = "تخييم",
            latitude = 24.7743,
            longitude = 46.7386,
            createdAtMillis = 1_700_000_000_000,
        )

        assertEquals(camp.copy(id = 7), entity.toSavedLocation())
    }

    @Test
    fun `core model maps to an entity with the given timestamp`() {
        val entity = camp.copy(id = 7).toLocationEntity(createdAtMillis = 1_700_000_000_000)

        assertEquals(
            LocationEntity(
                id = 7,
                name = "خيمة",
                type = "تخييم",
                latitude = 24.7743,
                longitude = 46.7386,
                createdAtMillis = 1_700_000_000_000,
            ),
            entity,
        )
    }

    @Test
    fun `unsaved model maps to an entity that autogenerates its id`() {
        val entity = camp.toLocationEntity(createdAtMillis = 5_000)

        assertEquals(0L, entity.id)
        assertEquals(5_000L, entity.createdAtMillis)
    }

    @Test
    fun `round trip keeps every field`() {
        val entity = camp.toLocationEntity(createdAtMillis = 1_700_000_000_000)
        val restored = entity.copy(id = 12).toSavedLocation()

        assertEquals(camp.copy(id = 12), restored)
    }

    @Test
    fun `model without id stays without id through mapping`() {
        val entity = camp.toLocationEntity(createdAtMillis = 1)
        assertNull(entity.toSavedLocation().id)
    }
}
