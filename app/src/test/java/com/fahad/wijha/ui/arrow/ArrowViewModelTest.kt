package com.fahad.wijha.ui.arrow

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.fahad.wijha.core.ACCURACY_DISCARD_THRESHOLD_METERS
import com.fahad.wijha.core.geo.TurnInstruction
import com.fahad.wijha.core.model.PositionFix
import com.fahad.wijha.core.model.SavedLocation
import com.fahad.wijha.data.repository.GuidanceStopper
import com.fahad.wijha.data.repository.LocationRepository
import com.fahad.wijha.data.source.CompassSource
import com.fahad.wijha.core.settings.AppSettings
import com.fahad.wijha.core.settings.LanguageSetting
import com.fahad.wijha.core.settings.ThemeSetting
import com.fahad.wijha.data.settings.SettingsRepository
import com.fahad.wijha.data.source.LocationSource
import com.fahad.wijha.service.GuidanceServiceStarter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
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
class ArrowViewModelTest {

    private val camp = SavedLocation("خيمة", "تخييم", 24.7743, 46.7386)
    private val savedCamp = camp.copy(id = 7L)
    private val startFix = PositionFix(
        latitude = 24.7136,
        longitude = 46.6753,
        accuracyMeters = 5.0,
    )

    private val campDistanceMeters = 9_296.19
    private val campBearingDegrees = 43.43

    private lateinit var repository: FakeLocationRepository
    private lateinit var locations: FakeLocationSource
    private lateinit var compass: FakeCompassSource

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = FakeLocationRepository()
        locations = FakeLocationSource()
        compass = FakeCompassSource()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val guidanceService = FakeGuidanceServiceController()
    private val settings = FakeSettingsForArrow()

    private fun viewModel(): ArrowViewModel =
        ArrowViewModel(
            repository,
            settings,
            FakeGuidanceStopper(repository, settings),
            guidanceService,
            locations,
            compass,
        )

    @Test
    fun `without a target the state stays empty but tracks fixes`() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            assertFalse(awaitItem().hasPosition)

            locations.emit(startFix)
            compass.emitHeading(0.0)

            val state = awaitState { it.hasPosition }
            assertNull(state.target)
            assertNull(state.distanceMeters)
            assertTrue(state.hasPosition)
        }
    }

    @Test
    fun `distance, arrow and instruction follow the target`() = runTest {
        repository.selectTarget(camp)
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            locations.emit(startFix)
            compass.emitHeading(0.0)

            val state = awaitState { it.distanceMeters != null }
            assertEquals(campDistanceMeters, state.distanceMeters!!, 1.0)
            assertEquals(campBearingDegrees, state.arrowAngleDegrees.toDouble(), 0.05)
            assertEquals(TurnInstruction.TURN_RIGHT, state.instruction)
            assertFalse(state.arrived)
            assertEquals(5.0, state.accuracyMeters!!, 0.0)
            assertFalse(state.isAccuracyWeak)
        }
    }

    @Test
    fun `movement bearing replaces the compass while driving`() = runTest {
        repository.selectTarget(camp)
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            locations.emit(startFix.copy(speedMetersPerSecond = 5.0, bearingDegrees = campBearingDegrees))
            compass.emitHeading(200.0)

            val state = awaitState { it.distanceMeters != null }
            assertEquals(0f, state.arrowAngleDegrees, 0.05f)
            assertEquals(TurnInstruction.STRAIGHT_AHEAD, state.instruction)
        }
    }

    @Test
    fun `compass heading is used while walking`() = runTest {
        repository.selectTarget(camp)
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            locations.emit(startFix.copy(speedMetersPerSecond = 1.0, bearingDegrees = campBearingDegrees))
            compass.emitHeading(3.43)

            val state = awaitState { it.distanceMeters != null }
            assertEquals(40f, state.arrowAngleDegrees, 0.05f)
            assertEquals(TurnInstruction.TURN_RIGHT, state.instruction)
        }
    }

    @Test
    fun `weak accuracy keeps the last good guidance`() = runTest {
        repository.selectTarget(camp)
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            locations.emit(startFix)
            compass.emitHeading(0.0)
            awaitState { it.distanceMeters != null }

            locations.emit(
                PositionFix(
                    latitude = 0.0,
                    longitude = 0.0,
                    accuracyMeters = ACCURACY_DISCARD_THRESHOLD_METERS + 20.0,
                ),
            )

            val state = awaitState { it.isAccuracyWeak }
            assertTrue(state.isAccuracyWeak)
            assertEquals(campDistanceMeters, state.distanceMeters!!, 1.0)
            assertEquals(campBearingDegrees, state.arrowAngleDegrees.toDouble(), 0.05)
            assertEquals(ACCURACY_DISCARD_THRESHOLD_METERS + 20.0, state.accuracyMeters!!, 0.0)
        }
    }

    @Test
    fun `a target with only a weak fix shows no distance`() = runTest {
        repository.selectTarget(camp)
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            locations.emit(startFix.copy(accuracyMeters = 100.0))
            compass.emitHeading(0.0)

            val state = awaitState { it.isAccuracyWeak }
            assertEquals(camp, state.target)
            assertNull(state.distanceMeters)
            assertFalse(state.hasPosition)
        }
    }

    @Test
    fun `arrival is flagged inside the radius with a good fix`() = runTest {
        repository.selectTarget(camp)
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            locations.emit(
                PositionFix(
                    latitude = camp.latitude + 0.00003,
                    longitude = camp.longitude,
                    accuracyMeters = 5.0,
                ),
            )
            compass.emitHeading(0.0)

            val state = awaitState { it.distanceMeters != null }
            assertTrue(state.arrived)
            assertNull(state.instruction)
            assertTrue(state.distanceMeters!! < 20.0)
        }
    }

    @Test
    fun `arrival is not flagged when the fix is weak`() = runTest {
        repository.selectTarget(camp)
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            locations.emit(
                PositionFix(
                    latitude = camp.latitude + 0.00003,
                    longitude = camp.longitude,
                    accuracyMeters = ACCURACY_DISCARD_THRESHOLD_METERS + 5.0,
                ),
            )
            compass.emitHeading(0.0)

            val state = awaitState { it.isAccuracyWeak }
            assertFalse(state.arrived)
        }
    }

    @Test
    fun `consecutive headings are smoothed`() = runTest {
        repository.selectTarget(camp)
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            locations.emit(startFix)
            compass.emitHeading(0.0)
            awaitState { it.distanceMeters != null }

            compass.emitHeading(20.0)

            val state = awaitState {
                it.distanceMeters != null && it.arrowAngleDegrees < campBearingDegrees.toFloat()
            }
            assertEquals(campBearingDegrees - 10.0, state.arrowAngleDegrees.toDouble(), 0.5)
        }
    }

    @Test
    fun `stopping guidance clears the target and stops the service once`() = runTest {
        repository.stored.value = listOf(camp)
        repository.selectTarget(camp)
        val viewModel = viewModel()
        val savedBefore = repository.stored.value

        viewModel.uiState.test {
            awaitItem()
            locations.emit(startFix)
            compass.emitHeading(0.0)
            awaitState { it.target == camp }
            guidanceService.stopCount = 0

            viewModel.stopGuidance()

            val state = awaitState { it.target == null }
            assertEquals(1, guidanceService.stopCount)
            assertNull(state.distanceMeters)
            assertNull(state.instruction)
            assertEquals(savedBefore, repository.stored.value)
            assertNull(repository.selectedTarget.value)
        }
    }

    @Test
    fun `a stored target is restored on start`() = runTest {
        repository.stored.value = listOf(savedCamp)
        settings.activeTarget.value = savedCamp.id

        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            locations.emit(startFix)
            compass.emitHeading(0.0)

            val state = awaitState { it.target == savedCamp }
            assertEquals(savedCamp, state.target)
        }
    }

    @Test
    fun `a stored id whose location is gone is cleared`() = runTest {
        repository.stored.value = emptyList()
        settings.activeTarget.value = 999L

        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            locations.emit(startFix)
            compass.emitHeading(0.0)
            awaitState { it.hasPosition }

            assertNull(viewModel.uiState.value.target)
            assertNull(settings.activeTarget.value)
        }
    }

    @Test
    fun `deleting the active target clears guidance`() = runTest {
        repository.stored.value = listOf(savedCamp)
        repository.selectTarget(savedCamp)
        settings.activeTarget.value = savedCamp.id
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            locations.emit(startFix)
            compass.emitHeading(0.0)
            awaitState { it.target == savedCamp }

            repository.stored.value = emptyList()

            val state = awaitState { it.target == null }
            assertNull(state.distanceMeters)
            assertNull(settings.activeTarget.value)
        }
    }

    @Test
    fun `stopping guidance clears the stored target id`() = runTest {
        repository.stored.value = listOf(savedCamp)
        repository.selectTarget(savedCamp)
        settings.activeTarget.value = savedCamp.id
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            locations.emit(startFix)
            compass.emitHeading(0.0)
            awaitState { it.target == savedCamp }

            viewModel.stopGuidance()

            awaitState { it.target == null }
            assertNull(settings.activeTarget.value)
        }
    }

    @Test
    fun `a new target resets the smoothing window`() = runTest {
        repository.selectTarget(camp)
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            locations.emit(startFix)
            compass.emitHeading(0.0)
            awaitState { it.distanceMeters != null }

            val well = SavedLocation("بير", "بير", 24.7, 46.6)
            repository.selectTarget(well)

            val state = awaitState { it.target == well && it.distanceMeters != null }
            assertEquals(-101.23, state.arrowAngleDegrees.toDouble(), 0.05)
            assertEquals(TurnInstruction.TURN_LEFT, state.instruction)
        }
    }

    private suspend fun ReceiveTurbine<ArrowUiState>.awaitState(
        predicate: (ArrowUiState) -> Boolean,
    ): ArrowUiState {
        while (true) {
            val state = awaitItem()
            if (predicate(state)) return state
        }
    }
}

private class FakeSettingsForArrow : SettingsRepository {
    val activeTarget = MutableStateFlow<Long?>(null)
    private val stored = MutableStateFlow(AppSettings())

    override val settings: Flow<AppSettings> = stored
    override val activeTargetId: Flow<Long?> = activeTarget

    override suspend fun setActiveTargetId(id: Long?) {
        activeTarget.value = id
    }

    override suspend fun setTheme(theme: ThemeSetting) {
        stored.value = stored.value.copy(theme = theme)
    }

    override suspend fun setLanguage(language: LanguageSetting) {
        stored.value = stored.value.copy(language = language)
    }
}

private class FakeGuidanceStopper(
    private val repository: FakeLocationRepository,
    private val settings: FakeSettingsForArrow,
) : GuidanceStopper {
    var stopCount = 0

    override fun stop() {
        stopCount++
        repository.clearTarget()
        settings.activeTarget.value = null
    }
}

private class FakeGuidanceServiceController : GuidanceServiceStarter {
    var started = false
    var stopped = false
    var stopCount = 0

    override fun start() {
        started = true
    }

    override fun stop() {
        stopped = true
        stopCount++
    }
}

private class FakeLocationSource : LocationSource {
    private val fixes = MutableStateFlow<PositionFix?>(null)

    override fun positionUpdates(): Flow<PositionFix> = fixes.filterNotNull()

    fun emit(fix: PositionFix) {
        fixes.value = fix
    }
}

private class FakeCompassSource : CompassSource {
    private val headings = MutableStateFlow<Double?>(null)

    override fun headingUpdates(): Flow<Double> = headings.filterNotNull()

    fun emitHeading(degrees: Double) {
        headings.value = degrees
    }
}

private class FakeLocationRepository : LocationRepository {
    private val selected = MutableStateFlow<SavedLocation?>(null)
    val stored = MutableStateFlow<List<SavedLocation>>(emptyList())

    override val selectedTarget: StateFlow<SavedLocation?> = selected.asStateFlow()

    override fun selectTarget(location: SavedLocation) {
        selected.value = location
    }

    override fun clearTarget() {
        selected.value = null
    }

    override fun observeLocations(): Flow<List<SavedLocation>> = stored

    override suspend fun getLocation(id: Long): SavedLocation? = error("not used")

    override suspend fun addLocation(location: SavedLocation): Long = error("not used")

    override suspend fun addLocations(locations: List<SavedLocation>): List<Long> = error("not used")

    override suspend fun updateLocation(location: SavedLocation) = error("not used")

    override suspend fun deleteLocation(id: Long) = error("not used")

    override suspend fun deleteAllLocations() = error("not used")
}
