package com.fahad.wijha.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fahad.wijha.core.model.SavedLocation
import com.fahad.wijha.data.local.WijhaDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomLocationRepositoryTest {

    private lateinit var database: WijhaDatabase
    private lateinit var repository: RoomLocationRepository

    private val well = SavedLocation(name = "بير", type = "بير", latitude = 24.7136, longitude = 46.6753)
    private val camp = SavedLocation(name = "خيمة", type = "تخييم", latitude = 24.7743, longitude = 46.7386)

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            WijhaDatabase::class.java,
        ).allowMainThreadQueries().build()
        repository = RoomLocationRepository(database.locationDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun addedLocationIsReadableWithIdAndTimestamp() = runTest {
        val before = System.currentTimeMillis()

        val id = repository.addLocation(well)

        val stored = database.locationDao().getById(id)
        assertNotNull(stored)
        assertTrue(stored!!.createdAtMillis >= before)
        assertEquals(id, repository.getLocation(id)!!.id)
        assertEquals("بير", repository.getLocation(id)!!.name)
    }

    @Test
    fun observedListIsMappedInTypeThenNameOrder() = runTest {
        repository.addLocations(listOf(camp, well))

        val observed = repository.observeLocations().first()
        assertEquals(listOf("بير", "خيمة"), observed.map { it.name })
        assertTrue(observed.all { it.id != null })
    }

    @Test
    fun updateKeepsTheOriginalTimestamp() = runTest {
        val id = repository.addLocation(well)
        val createdAt = database.locationDao().getById(id)!!.createdAtMillis

        repository.updateLocation(
            well.copy(id = id, name = "بير الشمالي", latitude = 25.0),
        )

        val updated = database.locationDao().getById(id)!!
        assertEquals(createdAt, updated.createdAtMillis)
        assertEquals("بير الشمالي", updated.name)
        assertEquals(25.0, updated.latitude, 0.0)
    }

    @Test
    fun deletingRemovesOnlyTheRequestedLocation() = runTest {
        val keptId = repository.addLocation(well)
        val removedId = repository.addLocation(camp)

        repository.deleteLocation(removedId)

        assertNull(repository.getLocation(removedId))
        assertNotNull(repository.getLocation(keptId))
    }

    @Test
    fun selectedTargetIsPublishedAndReplaced() = runTest {
        assertNull(repository.selectedTarget.value)

        repository.selectTarget(well)
        assertEquals(well, repository.selectedTarget.first())

        repository.selectTarget(camp)
        assertEquals(camp, repository.selectedTarget.first())
    }
}
