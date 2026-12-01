package com.fahad.wijha.ui.arrow

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.fahad.wijha.core.ACCURACY_DISCARD_THRESHOLD_METERS
import com.fahad.wijha.core.geo.TurnInstruction
import com.fahad.wijha.core.model.PositionFix
import com.fahad.wijha.core.model.SavedLocation
import com.fahad.wijha.data.repository.LocationRepository
import com.fahad.wijha.data.source.CompassSource
import com.fahad.wijha.data.source.LocationSource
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

    private fun viewModel(): ArrowViewModel = ArrowViewModel(repository, locations, compass)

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
    fun `setting the target uses the last trusted fix`() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            locations.emit(startFix)
            compass.emitHeading(0.0)
            awaitState { it.hasPosition }

            viewModel.setTargetAtCurrentPosition(name = "وجهة", type = "نوع")

            val state = awaitState { it.target != null }
            assertEquals("وجهة", state.target!!.name)
            assertEquals(startFix.latitude, repository.selectedTarget.value!!.latitude, 0.0)
            assertEquals(startFix.longitude, repository.selectedTarget.value!!.longitude, 0.0)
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

    override val selectedTarget: StateFlow<SavedLocation?> = selected.asStateFlow()

    override fun selectTarget(location: SavedLocation) {
        selected.value = location
    }

    override fun observeLocations(): Flow<List<SavedLocation>> = selected.map { emptyList() }

    override suspend fun getLocation(id: Long): SavedLocation? = error("not used")

    override suspend fun addLocation(location: SavedLocation): Long = error("not used")

    override suspend fun addLocations(locations: List<SavedLocation>): List<Long> = error("not used")

    override suspend fun updateLocation(location: SavedLocation) = error("not used")

    override suspend fun deleteLocation(id: Long) = error("not used")

    override suspend fun deleteAllLocations() = error("not used")
}
