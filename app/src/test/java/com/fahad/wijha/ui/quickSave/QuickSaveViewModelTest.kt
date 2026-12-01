package com.fahad.wijha.ui.quickSave

import app.cash.turbine.test
import com.fahad.wijha.core.model.PositionFix
import com.fahad.wijha.core.model.SavedLocation
import com.fahad.wijha.data.repository.LocationRepository
import com.fahad.wijha.data.source.LocationSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QuickSaveViewModelTest {

    private val pattern = "موقع بدون اسم %1\$d"
    private val defaultType = "غير مصنّف"

    private val existing = listOf(
        SavedLocation("بير الرمالية", "بير", 24.7136, 46.6753, id = 1),
        SavedLocation("موقع بدون اسم 1", "غير مصنّف", 30.0, 40.0, id = 2),
        SavedLocation("موقع بدون اسم 3", "غير مصنّف", 31.0, 41.0, id = 3),
    )

    private lateinit var repository: QuickSaveFakeRepository
    private lateinit var locations: QuickSaveFakeLocationSource

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = QuickSaveFakeRepository().apply { stored.value = existing }
        locations = QuickSaveFakeLocationSource()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = QuickSaveViewModel(repository, locations)

    private fun fix(latitude: Double = 26.0, longitude: Double = 47.0, accuracy: Double = 4.0) =
        PositionFix(latitude = latitude, longitude = longitude, accuracyMeters = accuracy)

    @Test
    fun `a good fix saves a new place with the next temporary name`() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            viewModel.start(pattern, defaultType)
            locations.emit(fix())

            val status = awaitState { it.status is QuickSaveStatus.Saved }.status as QuickSaveStatus.Saved
            assertEquals("موقع بدون اسم 4", status.location.name)
            assertEquals("غير مصنّف", status.location.type)
            assertEquals(26.0, status.location.latitude, 0.0)
            assertEquals(4.0, status.accuracyMeters, 0.0)
            assertEquals(4, repository.stored.value.size)
        }
    }

    @Test
    fun `the saved place is stored with the fix coordinates`() = runTest {
        val viewModel = viewModel()

        viewModel.start(pattern, defaultType)
        locations.emit(fix(latitude = 12.5, longitude = 34.5, accuracy = 7.0))

        val saved = repository.stored.value.last()
        assertEquals(12.5, saved.latitude, 0.0)
        assertEquals(34.5, saved.longitude, 0.0)
        assertEquals("موقع بدون اسم 4", saved.name)
    }

    @Test
    fun `a weak fix refuses to save`() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            viewModel.start(pattern, defaultType)
            locations.emit(fix(accuracy = 30.1))

            assertEquals(QuickSaveStatus.WeakAccuracy, awaitState { it.status == QuickSaveStatus.WeakAccuracy }.status)
            assertEquals(3, repository.stored.value.size)
        }
    }

    @Test
    fun `a fix exactly at the threshold is saved`() = runTest {
        val viewModel = viewModel()

        viewModel.start(pattern, defaultType)
        locations.emit(fix(accuracy = 30.0))

        assertTrue(viewModel.uiState.value.status is QuickSaveStatus.Saved)
    }

    @Test
    fun `standing next to a saved place refuses and names it`() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            viewModel.start(pattern, defaultType)
            locations.emit(fix(latitude = 24.7137, longitude = 46.6754))

            val status = awaitState { it.status is QuickSaveStatus.NearbyExists }.status
            assertEquals(
                QuickSaveStatus.NearbyExists(existing.first()),
                status,
            )
            assertEquals(3, repository.stored.value.size)
        }
    }

    @Test
    fun `start runs only once`() = runTest {
        val viewModel = viewModel()

        viewModel.start(pattern, defaultType)
        locations.emit(fix())
        viewModel.start(pattern, defaultType)

        assertEquals(4, repository.stored.value.size)
    }

    @Test
    fun `the state is saving while waiting for the fix`() = runTest {
        val viewModel = viewModel()

        viewModel.start(pattern, defaultType)

        assertEquals(QuickSaveStatus.Saving, viewModel.uiState.value.status)
        assertEquals(3, repository.stored.value.size)
    }

    private suspend fun app.cash.turbine.ReceiveTurbine<QuickSaveUiState>.awaitState(
        predicate: (QuickSaveUiState) -> Boolean,
    ): QuickSaveUiState {
        while (true) {
            val state = awaitItem()
            if (predicate(state)) return state
        }
    }
}

private class QuickSaveFakeLocationSource : LocationSource {
    private val fixes = MutableStateFlow<PositionFix?>(null)

    override fun positionUpdates(): Flow<PositionFix> = fixes.filterNotNull()

    fun emit(fix: PositionFix) {
        fixes.value = fix
    }
}

private class QuickSaveFakeRepository : LocationRepository {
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
        var next = stored.value.maxOfOrNull { it.id ?: 0L } ?: 0L
        val ids = locations.map { next += 1; next }
        stored.value = stored.value + locations.mapIndexed { index, location -> location.copy(id = ids[index]) }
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
