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
    fun `state starts from the checker`() = runTest {
        val viewModel = PermissionsViewModel(FakePermissionReader(preciseOnly))

        assertEquals(preciseOnly, viewModel.state.value)
    }

    @Test
    fun `refresh picks up a newly granted permission`() = runTest {
        val reader = FakePermissionReader(denied)
        val viewModel = PermissionsViewModel(reader)

        viewModel.state.test {
            assertFalse(awaitItem().preciseLocationGranted)

            reader.state = preciseOnly
            viewModel.refresh()

            assertTrue(awaitItem().preciseLocationGranted)
            assertFalse(viewModel.state.value.backgroundLocationGranted)
        }
    }

    @Test
    fun `refresh picks up both grants`() = runTest {
        val reader = FakePermissionReader(denied)
        val viewModel = PermissionsViewModel(reader)

        reader.state = bothGranted
        viewModel.refresh()

        assertTrue(viewModel.state.value.preciseLocationGranted)
        assertTrue(viewModel.state.value.backgroundLocationGranted)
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
