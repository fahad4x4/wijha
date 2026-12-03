package com.fahad.wijha.data.repository

import com.fahad.wijha.core.model.SavedLocation
import com.fahad.wijha.core.settings.AppSettings
import com.fahad.wijha.core.settings.LanguageSetting
import com.fahad.wijha.core.settings.ThemeSetting
import com.fahad.wijha.data.settings.SettingsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RepositoryGuidanceStopperTest {

    private val camp = SavedLocation("خيمة", "تخييم", 24.7743, 46.7386, id = 7L)
    private val selected = MutableStateFlow<SavedLocation?>(null)
    private val storedId = MutableStateFlow<Long?>(null)

    private val locations = object : LocationRepository {
        override val selectedTarget: StateFlow<SavedLocation?> = selected
        override fun selectTarget(location: SavedLocation) {
            selected.value = location
        }

        override fun clearTarget() {
            selected.value = null
        }

        override fun observeLocations(): Flow<List<SavedLocation>> = MutableStateFlow(emptyList())
        override suspend fun getLocation(id: Long): SavedLocation? = null
        override suspend fun addLocation(location: SavedLocation): Long = 0L
        override suspend fun addLocations(locations: List<SavedLocation>): List<Long> = emptyList()
        override suspend fun updateLocation(location: SavedLocation) = Unit
        override suspend fun deleteLocation(id: Long) = Unit
        override suspend fun deleteAllLocations() = Unit
    }

    private val settings = object : SettingsRepository {
        override val settings: Flow<AppSettings> = MutableStateFlow(AppSettings())
        override val activeTargetId: Flow<Long?> = storedId

        override suspend fun setActiveTargetId(id: Long?) {
            storedId.value = id
        }

        override suspend fun setTheme(theme: ThemeSetting) = Unit
        override suspend fun setLanguage(language: LanguageSetting) = Unit
    }

    @Test
    fun `stopping clears the destination and forgets the stored id`() = runTest {
        val stopper = RepositoryGuidanceStopper(locations, settings, this)

        locations.selectTarget(camp)
        storedId.value = camp.id

        stopper.stop()
        advanceUntilIdle()

        assertNull(locations.selectedTarget.value)
        assertNull(storedId.value)
    }

    @Test
    fun `the destination is cleared before the stored id is persisted`() = runTest {
        val stopper = RepositoryGuidanceStopper(locations, settings, this)

        locations.selectTarget(camp)
        storedId.value = camp.id

        stopper.stop()

        // The screen and the service read selectedTarget, so it must never lag behind.
        assertNull(locations.selectedTarget.value)
        assertEquals(camp.id, storedId.value)

        advanceUntilIdle()

        assertNull(storedId.value)
    }
}
