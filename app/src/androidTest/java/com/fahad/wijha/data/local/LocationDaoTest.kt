package com.fahad.wijha.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocationDaoTest {

    private lateinit var database: WijhaDatabase
    private lateinit var dao: LocationDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            WijhaDatabase::class.java,
        ).allowMainThreadQueries().build()
        dao = database.locationDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun location(
        name: String,
        type: String,
        latitude: Double = 24.7136,
        longitude: Double = 46.6753,
        createdAtMillis: Long = 1_700_000_000_000,
    ) = LocationEntity(
        name = name,
        type = type,
        latitude = latitude,
        longitude = longitude,
        createdAtMillis = createdAtMillis,
    )

    @Test
    fun insertThenGetAllReturnsIt() = runTest {
        val id = dao.insert(location(name = "بير", type = "بير"))

        val stored = dao.getAll().first()
        assertEquals(1, stored.size)
        assertEquals(id, stored.single().id)
        assertEquals("بير", stored.single().name)
        assertEquals(24.7136, stored.single().latitude, 0.0)
    }

    @Test
    fun getAllIsOrderedByTypeThenName() = runTest {
        dao.insert(location(name = "ب", type = "تخييم"))
        dao.insert(location(name = "أ", type = "تخييم"))
        dao.insert(location(name = "ج", type = "بير"))

        val ordered = dao.getAll().first().map { it.name to it.type }
        assertEquals(
            listOf("ج" to "بير", "أ" to "تخييم", "ب" to "تخييم"),
            ordered,
        )
    }

    @Test
    fun insertAllStoresEveryRow() = runTest {
        val ids = dao.insertAll(
            listOf(
                location(name = "بير", type = "بير"),
                location(name = "خيمة", type = "تخييم"),
                location(name = "دهنة", type = "دهنة"),
            ),
        )

        assertEquals(3, ids.size)
        assertEquals(3, dao.getAllOnce().size)
    }

    @Test
    fun updateChangesFields() = runTest {
        val id = dao.insert(location(name = "بير", type = "بير"))

        dao.update(
            location(name = "بير الشمالي", type = "دهنة", latitude = 25.0, longitude = 47.0)
                .copy(id = id),
        )

        val updated = dao.getById(id)
        assertNotNull(updated)
        assertEquals("بير الشمالي", updated!!.name)
        assertEquals("دهنة", updated.type)
        assertEquals(25.0, updated.latitude, 0.0)
        assertEquals(47.0, updated.longitude, 0.0)
    }

    @Test
    fun deleteByIdRemovesOnlyTheTarget() = runTest {
        val keptId = dao.insert(location(name = "بير", type = "بير"))
        val removedId = dao.insert(location(name = "خيمة", type = "تخييم"))

        dao.deleteById(removedId)

        assertNull(dao.getById(removedId))
        assertNotNull(dao.getById(keptId))
        assertEquals(1, dao.getAllOnce().size)
    }

    @Test
    fun createdAtIsStoredOnInsert() = runTest {
        val id = dao.insert(location(name = "بير", type = "بير", createdAtMillis = 1_234_567L))

        assertEquals(1_234_567L, dao.getById(id)!!.createdAtMillis)
    }

    @Test
    fun deleteAllRemovesEverything() = runTest {
        dao.insertAll(listOf(location(name = "أ", type = "بير"), location(name = "ب", type = "دهنة")))

        dao.deleteAll()

        assertEquals(emptyList<LocationEntity>(), dao.getAllOnce())
    }
}
