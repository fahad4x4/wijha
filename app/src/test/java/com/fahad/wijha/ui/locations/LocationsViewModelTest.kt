package com.fahad.wijha.ui.locations

import android.net.Uri
import app.cash.turbine.test
import com.fahad.wijha.core.model.ImportError
import com.fahad.wijha.core.model.ImportErrorReason
import com.fahad.wijha.core.model.LocationField
import com.fahad.wijha.core.model.SavedLocation
import com.fahad.wijha.data.document.DocumentStore
import com.fahad.wijha.data.json.LocationFileParseResult
import com.fahad.wijha.data.json.LocationJsonParser
import com.fahad.wijha.data.repository.LocationRepository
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LocationsViewModelTest {

    private val sampleFile = """
        {
          "locations": [
            { "name": "بير", "type": "بير", "latitude": 24.7136, "longitude": 46.6753 },
            { "name": "خيمة", "type": "تخييم", "latitude": 24.7743, "longitude": 46.7386 },
            { "name": "دهنة", "type": "دهنة", "latitude": 25.1, "longitude": 46.9 },
            { "name": "خطأ", "type": "دهنة", "latitude": 100.0, "longitude": 46.9 }
          ]
        }
    """.trimIndent()

    private lateinit var repository: FakeLocationsRepository
    private lateinit var documentStore: FakeDocumentStore

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = FakeLocationsRepository()
        documentStore = FakeDocumentStore()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = LocationsViewModel(repository, documentStore)

    @Test
    fun `import adds the valid entries and reports the invalid one`() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            viewModel.importFromText(sampleFile)

            val state = awaitState { it.importResult != null }
            val result = state.importResult!!
            assertEquals(3, result.addedCount)
            assertEquals(0, result.skippedCount)
            assertEquals(
                listOf(ImportError(3, LocationField.LATITUDE, ImportErrorReason.OUT_OF_RANGE, "خطأ")),
                result.errors,
            )
            assertNull(state.importFileError)
            assertEquals(3, repository.stored.value.size)
        }
    }

    @Test
    fun `importing the same file twice skips every duplicate`() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            viewModel.importFromText(sampleFile)
            awaitState { it.importResult?.addedCount == 3 }

            viewModel.importFromText(sampleFile)

            val state = awaitState { it.importResult?.addedCount == 0 }
            assertEquals(3, state.importResult!!.skippedCount)
            assertEquals(1, state.importResult!!.errorCount)
            assertEquals(3, repository.stored.value.size)
        }
    }

    @Test
    fun `malformed file reports a file error and stores nothing`() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            viewModel.importFromText("""{ "locations": [ """)

            val state = awaitState { it.importFileError != null }
            assertEquals(ImportErrorReason.MALFORMED_FILE, state.importFileError)
            assertNull(state.importResult)
            assertTrue(repository.stored.value.isEmpty())
        }
    }

    @Test
    fun `unreadable file reports a file error`() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            viewModel.importFromText(null)

            val state = awaitState { it.importFileError != null }
            assertEquals(ImportErrorReason.MALFORMED_FILE, state.importFileError)
        }
    }

    @Test
    fun `stored locations are grouped by type in the state`() = runTest {
        repository.stored.value = listOf(
            SavedLocation("خيمة", "تخييم", 24.7743, 46.7386, 2),
            SavedLocation("بير", "بير", 24.7136, 46.6753, 1),
        )
        val viewModel = viewModel()

        viewModel.uiState.test {
            val state = awaitState { it.groups.size == 2 }
            assertEquals(listOf("بير", "تخييم"), state.groups.map { it.type })
        }
    }

    @Test
    fun `export writes every stored location in the import schema`() = runTest {
        repository.stored.value = listOf(
            SavedLocation("بير", "بير", 24.7136, 46.6753, 1),
            SavedLocation("خيمة", "تخييم", 24.7743, 46.7386, 2),
        )
        val viewModel = viewModel()

        val text = viewModel.exportText()
        val parsed = (LocationJsonParser.parse(text) as LocationFileParseResult.Parsed).value

        assertEquals(2, parsed.locations.size)
        assertEquals(
            repository.stored.value.map { it.name },
            parsed.locations.map { it.name },
        )
        assertTrue(parsed.errors.isEmpty())
        assertNotNull(parsed.locations.first().name)
    }

    @Test
    fun `empty repository exports an empty file`() = runTest {
        val viewModel = viewModel()

        val parsed = (LocationJsonParser.parse(viewModel.exportText()) as LocationFileParseResult.Parsed).value

        assertTrue(parsed.locations.isEmpty())
    }

    private suspend fun app.cash.turbine.ReceiveTurbine<LocationsUiState>.awaitState(
        predicate: (LocationsUiState) -> Boolean,
    ): LocationsUiState {
        while (true) {
            val state = awaitItem()
            if (predicate(state)) return state
        }
    }
}

private class FakeDocumentStore : DocumentStore {
    override suspend fun readText(uri: Uri): String? = error("not used in unit tests")

    override suspend fun writeText(uri: Uri, text: String): Boolean = error("not used in unit tests")
}

private class FakeLocationsRepository : LocationRepository {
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

    override suspend fun getLocation(id: Long): SavedLocation? = stored.value.firstOrNull { it.id == id }

    override suspend fun addLocation(location: SavedLocation): Long {
        stored.value = stored.value + location.copy(id = (stored.value.size + 1).toLong())
        return stored.value.size.toLong()
    }

    override suspend fun addLocations(locations: List<SavedLocation>): List<Long> {
        val start = stored.value.size
        stored.value = stored.value + locations.mapIndexed { index, location ->
            location.copy(id = (start + index + 1).toLong())
        }
        return locations.indices.map { (start + it + 1).toLong() }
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
