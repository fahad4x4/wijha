package com.fahad.wijha.ui.settings

import app.cash.turbine.test
import com.fahad.wijha.core.permissions.LocationPermissionState
import com.fahad.wijha.data.permissions.PermissionReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PermissionsViewModelTest {

    private val denied = LocationPermissionState(
        preciseLocationGranted = false,
        backgroundLocationGranted = false,
    )
    private val preciseOnly = LocationPermissionState(
        preciseLocationGranted = true,
        backgroundLocationGranted = false,
    )
    private val bothGranted = LocationPermissionState(
        preciseLocationGranted = true,
        backgroundLocationGranted = true,
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state starts from the reader`() = runTest {
        val viewModel = PermissionsViewModel(FakePermissionReader(preciseOnly))

        assertEquals(preciseOnly, viewModel.state.value.permissions)
        assertTrue(viewModel.state.value.hasLoaded)
    }

    @Test
    fun `nothing is shown as granted before the first read`() {
        assertEquals(false, PermissionsUiState().hasLoaded)
        assertFalse(PermissionsUiState().permissions.preciseLocationGranted)
    }

    @Test
    fun `refresh picks up a newly granted permission`() = runTest {
        val reader = FakePermissionReader(denied)
        val viewModel = PermissionsViewModel(reader)

        viewModel.state.test {
            assertFalse(awaitItem().permissions.preciseLocationGranted)

            reader.state = preciseOnly
            viewModel.refresh()

            assertTrue(awaitItem().permissions.preciseLocationGranted)
            assertFalse(viewModel.state.value.permissions.backgroundLocationGranted)
        }
    }

    @Test
    fun `refresh picks up both grants`() = runTest {
        val reader = FakePermissionReader(denied)
        val viewModel = PermissionsViewModel(reader)

        reader.state = bothGranted
        viewModel.refresh()

        assertEquals(bothGranted, viewModel.state.value.permissions)
    }

    @Test
    fun `refresh follows a revoked permission back to denied`() = runTest {
        val reader = FakePermissionReader(bothGranted)
        val viewModel = PermissionsViewModel(reader)

        reader.state = denied
        viewModel.refresh()

        assertEquals(denied, viewModel.state.value.permissions)
        assertTrue(viewModel.state.value.hasLoaded)
    }

    @Test
    fun `background cannot be requested before precise location`() {
        assertFalse(denied.canRequestBackground)
        assertTrue(preciseOnly.canRequestBackground)
        assertTrue(bothGranted.canRequestBackground)
    }
}

private class FakePermissionReader(var state: LocationPermissionState) : PermissionReader {
    override fun currentState(): LocationPermissionState = state
}
