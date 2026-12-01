package com.fahad.wijha.ui.locations.form

import app.cash.turbine.test
import androidx.lifecycle.SavedStateHandle
import com.fahad.wijha.core.model.SavedLocation
import com.fahad.wijha.data.repository.LocationRepository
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LocationFormViewModelTest {

    private val existing = listOf(
        SavedLocation("بير الرمالية", "بير", 24.7136, 46.6753, id = 1),
        SavedLocation("خيمة الشمال", "تخييم", 25.1000, 46.9000, id = 2),
    )

    private lateinit var repository: FormFakeRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = FormFakeRepository().apply { stored.value = existing }
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun addViewModel() = ManualAddViewModel(repository)

    private fun editViewModel(locationId: Long) = EditLocationViewModel(
        locationRepository = repository,
        savedStateHandle = SavedStateHandle(mapOf(LOCATION_ID_ARGUMENT to locationId)),
    )

    @Test
    fun `type suggestions come from saved locations`() = runTest {
        val viewModel = addViewModel()

        viewModel.state.test {
            val state = awaitState { it.typeSuggestions.isNotEmpty() }
            assertEquals(listOf("بير", "تخييم"), state.typeSuggestions)
            assertTrue(state.loaded)
        }
    }

    @Test
    fun `a valid new location is saved`() = runTest {
        val viewModel = addViewModel()

        viewModel.state.test {
            awaitItem()
            viewModel.onNameChange("دهنة الشرق")
            viewModel.onTypeChange("دهنة")
            viewModel.onLatitudeChange("26.5000")
            viewModel.onLongitudeChange("47.5000")
            viewModel.save()

            val state = awaitState { it.exit != null }
            assertEquals(FormExit.SAVED, state.exit)
            assertEquals(3, repository.stored.value.size)
            val saved = repository.stored.value.last()
            assertEquals("دهنة الشرق", saved.name)
            assertEquals("دهنة", saved.type)
            assertEquals(26.5, saved.latitude, 0.0)
        }
    }

    @Test
    fun `whitespace is collapsed when saving`() = runTest {
        val viewModel = addViewModel()

        viewModel.onNameChange("  دهنة   الشرق ")
        viewModel.onTypeChange(" دهنة ")
        viewModel.onLatitudeChange("26.5")
        viewModel.onLongitudeChange("47.5")
        viewModel.save()

        assertEquals("دهنة الشرق", repository.stored.value.last().name)
        assertEquals("دهنة", repository.stored.value.last().type)
    }

    @Test
    fun `a duplicate name is refused`() = runTest {
        val viewModel = addViewModel()

        viewModel.state.test {
            awaitItem()
            viewModel.onNameChange("بير   الرمالية")
            viewModel.onTypeChange("بير")
            viewModel.onLatitudeChange("26.5")
            viewModel.onLongitudeChange("47.5")
            viewModel.save()

            val state = awaitState { it.nameDuplicate }
            assertNull(state.exit)
            assertNull(state.nearbyDuplicateName)
            assertEquals(2, repository.stored.value.size)
        }
    }

    @Test
    fun `a nearby position is refused and names the neighbour`() = runTest {
        val viewModel = addViewModel()

        viewModel.state.test {
            awaitItem()
            viewModel.onNameChange("اسم جديد")
            viewModel.onTypeChange("دهنة")
            viewModel.onLatitudeChange("24.7137")
            viewModel.onLongitudeChange("46.6754")
            viewModel.save()

            val state = awaitState { it.nearbyDuplicateName != null }
            assertEquals("بير الرمالية", state.nearbyDuplicateName)
            assertFalse(state.nameDuplicate)
            assertNull(state.exit)
            assertEquals(2, repository.stored.value.size)
        }
    }

    @Test
    fun `invalid fields are flagged and nothing is saved`() = runTest {
        val viewModel = addViewModel()

        viewModel.state.test {
            awaitItem()
            viewModel.onNameChange("")
            viewModel.onTypeChange("")
            viewModel.onLatitudeChange("abc")
            viewModel.onLongitudeChange("")
            viewModel.save()

            val state = awaitState { it.nameRequired }
            assertTrue(state.typeRequired)
            assertTrue(state.latitudeInvalid)
            assertTrue(state.longitudeRequired)
            assertNull(state.exit)
            assertEquals(2, repository.stored.value.size)
        }
    }

    @Test
    fun `out of range coordinates are flagged`() = runTest {
        val viewModel = addViewModel()

        viewModel.onNameChange("اسم")
        viewModel.onTypeChange("دهنة")
        viewModel.onLatitudeChange("91.0")
        viewModel.onLongitudeChange("46.0")
        viewModel.save()

        assertTrue(viewModel.state.value.latitudeInvalid)
        assertEquals(2, repository.stored.value.size)
    }

    @Test
    fun `editing loads the saved location`() = runTest {
        val viewModel = editViewModel(1L)

        viewModel.state.test {
            val state = awaitState { it.loaded }
            assertEquals("بير الرمالية", state.name)
            assertEquals("بير", state.type)
            assertEquals("24.7136", state.latitude)
            assertEquals("46.6753", state.longitude)
            assertTrue(state.isEditing)
            assertEquals(1L, state.locationId)
        }
    }

    @Test
    fun `editing saves the changed fields`() = runTest {
        val viewModel = editViewModel(1L)

        viewModel.state.test {
            awaitState { it.loaded }
            viewModel.onTypeChange("دهنة")
            viewModel.save()

            val state = awaitState { it.exit != null }
            assertEquals(FormExit.SAVED, state.exit)
            assertEquals("دهنة", repository.stored.value.first { location -> location.id == 1L }.type)
            assertEquals(2, repository.stored.value.size)
        }
    }

    @Test
    fun `editing does not clash with itself`() = runTest {
        val viewModel = editViewModel(1L)

        viewModel.state.test {
            awaitState { it.loaded }
            viewModel.save()

            val state = awaitState { it.exit != null }
            assertEquals(FormExit.SAVED, state.exit)
            assertFalse(state.nameDuplicate)
            assertNull(state.nearbyDuplicateName)
        }
    }

    @Test
    fun `editing to another saved name is refused`() = runTest {
        val viewModel = editViewModel(1L)

        viewModel.state.test {
            awaitState { it.loaded }
            viewModel.onNameChange("خيمة الشمال")
            viewModel.save()

            val state = awaitState { it.nameDuplicate }
            assertNull(state.exit)
        }
    }

    @Test
    fun `delete asks for confirmation and changes nothing yet`() = runTest {
        val viewModel = editViewModel(1L)

        viewModel.state.test {
            awaitState { it.loaded }
            viewModel.requestDelete()

            val state = awaitState { it.deleteCandidateName != null }
            assertEquals("بير الرمالية", state.deleteCandidateName)
            assertNull(state.exit)
            assertEquals(2, repository.stored.value.size)
        }
    }

    @Test
    fun `cancelling the confirmation keeps the location`() = runTest {
        val viewModel = editViewModel(1L)

        viewModel.requestDelete()
        viewModel.cancelDelete()

        assertNull(viewModel.state.value.deleteCandidateName)
        assertEquals(2, repository.stored.value.size)
        assertNull(viewModel.state.value.exit)
    }

    @Test
    fun `confirming the deletion removes the location`() = runTest {
        val viewModel = editViewModel(1L)

        viewModel.state.test {
            awaitState { it.loaded }
            viewModel.requestDelete()
            viewModel.confirmDelete()

            val state = awaitState { it.exit != null }
            assertEquals(FormExit.DELETED, state.exit)
            assertEquals("بير الرمالية", state.deletedName)
            assertEquals(1, repository.stored.value.size)
            assertEquals("خيمة الشمال", repository.stored.value.single().name)
        }
    }

    @Test
    fun `deleting is not offered for a new location`() = runTest {
        val viewModel = addViewModel()

        viewModel.requestDelete()

        assertNull(viewModel.state.value.deleteCandidateName)
    }

    @Test
    fun `editing a missing location leaves the form empty`() = runTest {
        val viewModel = editViewModel(99L)

        val state = viewModel.state.value
        assertTrue(state.loaded)
        assertFalse(state.isEditing)
    }

    private suspend fun app.cash.turbine.ReceiveTurbine<LocationFormUiState>.awaitState(
        predicate: (LocationFormUiState) -> Boolean,
    ): LocationFormUiState {
        while (true) {
            val state = awaitItem()
            if (predicate(state)) return state
        }
    }
}

private class FormFakeRepository : LocationRepository {
    val stored = MutableStateFlow<List<SavedLocation>>(emptyList())
    private val selected = MutableStateFlow<SavedLocation?>(null)

    override val selectedTarget: StateFlow<SavedLocation?> = selected.asStateFlow()

    override fun selectTarget(location: SavedLocation) {
        selected.value = location
    }

    override fun clearTarget() {
        selected.value = null
    }

    override fun observeLocations(): Flow<List<SavedLocation>> = stored

    override suspend fun getLocation(id: Long): SavedLocation? =
        stored.value.firstOrNull { it.id == id }

    override suspend fun addLocation(location: SavedLocation): Long {
        val id = (stored.value.maxOfOrNull { it.id ?: 0L } ?: 0L) + 1
        stored.value = stored.value + location.copy(id = id)
        return id
    }

    override suspend fun addLocations(locations: List<SavedLocation>): List<Long> {
        var next = (stored.value.maxOfOrNull { it.id ?: 0L } ?: 0L)
        val ids = locations.map { next += 1; next }
        stored.value = stored.value + locations.mapIndexed { index, location ->
            location.copy(id = ids[index])
        }
        return ids
    }

    override suspend fun updateLocation(location: SavedLocation) {
        stored.value = stored.value.map { if (it.id == location.id) location else it }
    }

    override suspend fun deleteLocation(id: Long) {
        stored.value = stored.value.filterNot { it.id == id }
    }

    override suspend fun deleteAllLocations() {
        stored.value = emptyList()
    }
}
