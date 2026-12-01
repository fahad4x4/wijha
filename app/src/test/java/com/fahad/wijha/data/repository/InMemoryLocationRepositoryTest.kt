package com.fahad.wijha.data.repository

import com.fahad.wijha.core.model.SavedLocation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InMemoryLocationRepositoryTest {

    private val camp = SavedLocation("خيمة", "تخييم", 24.7743, 46.7386)

    @Test
    fun `no target is selected at first`() {
        val repository = InMemoryLocationRepository()
        assertNull(repository.selectedTarget.value)
    }

    @Test
    fun `selecting a target publishes it`() = runTest {
        val repository = InMemoryLocationRepository()
        repository.selectTarget(camp)
        assertEquals(camp, repository.selectedTarget.first())
    }

    @Test
    fun `selecting another target replaces the previous one`() = runTest {
        val repository = InMemoryLocationRepository()
        val well = SavedLocation("بير", "بير", 24.7136, 46.6753)
        repository.selectTarget(camp)
        repository.selectTarget(well)
        assertEquals(well, repository.selectedTarget.first())
    }
}
