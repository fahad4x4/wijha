package com.fahad.wijha.ui.locations

import androidx.lifecycle.SavedStateHandle
import com.fahad.wijha.core.model.SavedLocation
import com.fahad.wijha.core.settings.AppSettings
import com.fahad.wijha.core.settings.LanguageSetting
import com.fahad.wijha.core.settings.ThemeSetting
import com.fahad.wijha.data.repository.LocationRepository
import com.fahad.wijha.data.settings.SettingsRepository
import com.fahad.wijha.ui.navigation.LOCATION_ID_ARGUMENT
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LocationDetailsViewModelTest {

    private val camp = SavedLocation("خيمة", "تخييم", 24.7743, 46.7386, id = 7)

    private lateinit var repository: FakeDetailsRepository
    private val settings = FakeSettingsForDetails()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = FakeDetailsRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(locationId: Long = 7L) = LocationDetailsViewModel(
        locationRepository = repository,
        settingsRepository = settings,
        savedStateHandle = SavedStateHandle(mapOf(LOCATION_ID_ARGUMENT to locationId)),
    )

    @Test
    fun `location is loaded from the repository`() = runTest {
        repository.locations.value = listOf(camp)

        val viewModel = viewModel()

        assertEquals(camp, viewModel.uiState.value.location)
        assertEquals(false, viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.exit)
    }

    @Test
    fun `unknown id leaves the screen without a location`() = runTest {
        repository.locations.value = listOf(camp)

        val viewModel = viewModel(locationId = 99L)

        assertNull(viewModel.uiState.value.location)
        assertEquals(false, viewModel.uiState.value.isLoading)
    }

    @Test
    fun `routing here selects the target and asks to open the arrow`() = runTest {
        repository.locations.value = listOf(camp)
        val viewModel = viewModel()

        viewModel.routeToLocation()

        assertEquals(camp, repository.selectedTarget.value)
        assertEquals(DetailsExit.TO_ARROW, viewModel.uiState.value.exit)
    }

    @Test
    fun `routing here without a location does nothing`() = runTest {
        repository.locations.value = emptyList()
        val viewModel = viewModel()

        viewModel.routeToLocation()

        assertNull(repository.selectedTarget.value)
        assertNull(viewModel.uiState.value.exit)
    }

    @Test
    fun `delete asks for confirmation before removing anything`() = runTest {
        repository.locations.value = listOf(camp)
        val viewModel = viewModel()

        viewModel.requestDelete()

        assertEquals("خيمة", viewModel.uiState.value.deleteCandidateName)
        assertEquals(listOf(camp), repository.locations.value)
        assertNull(viewModel.uiState.value.exit)
    }

    @Test
    fun `cancelling the confirmation keeps the location`() = runTest {
        repository.locations.value = listOf(camp)
        val viewModel = viewModel()
        viewModel.requestDelete()

        viewModel.cancelDelete()

        assertNull(viewModel.uiState.value.deleteCandidateName)
        assertEquals(listOf(camp), repository.locations.value)
        assertNull(viewModel.uiState.value.exit)
    }

    @Test
    fun `confirming the deletion removes the location and asks to go back`() = runTest {
        repository.locations.value = listOf(camp)
        val viewModel = viewModel()
        viewModel.requestDelete()

        viewModel.confirmDelete()

        assertEquals(emptyList<SavedLocation>(), repository.locations.value)
        assertEquals(DetailsExit.BACK, viewModel.uiState.value.exit)
        assertNull(viewModel.uiState.value.deleteCandidateName)
    }

    @Test
    fun `exit can be consumed so navigation runs once`() = runTest {
        repository.locations.value = listOf(camp)
        val viewModel = viewModel()
        viewModel.routeToLocation()

        viewModel.exitHandled()

        assertNull(viewModel.uiState.value.exit)
    }
}

private class FakeSettingsForDetails : SettingsRepository {
    val activeTarget = MutableStateFlow<Long?>(null)
    private val stored = MutableStateFlow(AppSettings())

    override val settings: Flow<AppSettings> = stored
    override val activeTargetId: Flow<Long?> = activeTarget

    override suspend fun setActiveTargetId(id: Long?) {
        activeTarget.value = id
    }

    override suspend fun setTheme(theme: ThemeSetting) = Unit

    override suspend fun setLanguage(language: LanguageSetting) = Unit
}

private class FakeDetailsRepository : LocationRepository {
    val locations = MutableStateFlow<List<SavedLocation>>(emptyList())
    val selectedTargetFlow = MutableStateFlow<SavedLocation?>(null)

    override val selectedTarget: StateFlow<SavedLocation?> = selectedTargetFlow.asStateFlow()

    override fun selectTarget(location: SavedLocation) {
        selectedTargetFlow.value = location
    }

    override fun clearTarget() {
        selectedTargetFlow.value = null
    }

    override fun observeLocations(): Flow<List<SavedLocation>> = locations

    override suspend fun getLocation(id: Long): SavedLocation? = locations.value.firstOrNull { it.id == id }

    override suspend fun addLocation(location: SavedLocation): Long = error("not used")

    override suspend fun addLocations(locations: List<SavedLocation>): List<Long> = error("not used")

    override suspend fun updateLocation(location: SavedLocation) = error("not used")

    override suspend fun deleteLocation(id: Long) {
        locations.value = locations.value.filterNot { it.id == id }
    }

    override suspend fun deleteAllLocations() {
        locations.value = emptyList()
    }
}
