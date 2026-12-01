package com.fahad.wijha.ui.settings

import app.cash.turbine.test
import com.fahad.wijha.data.battery.BatteryOptimizationReader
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
class BatteryViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state reports the system value on start`() = runTest {
        val viewModel = BatteryViewModel(FakeBatteryReader(exempt = true))

        assertEquals(BatteryUiState(isExempt = true, hasLoaded = true), viewModel.state.value)
    }

    @Test
    fun `optimized state is reported when the app is not excluded`() = runTest {
        val viewModel = BatteryViewModel(FakeBatteryReader(exempt = false))

        assertFalse(viewModel.state.value.isExempt)
        assertTrue(viewModel.state.value.hasLoaded)
    }

    @Test
    fun `refresh picks up a change made in system settings`() = runTest {
        val reader = FakeBatteryReader(exempt = false)
        val viewModel = BatteryViewModel(reader)

        viewModel.state.test {
            assertFalse(awaitItem().isExempt)

            reader.exempt = true
            viewModel.refresh()

            assertTrue(awaitItem().isExempt)
        }
    }
}

private class FakeBatteryReader(var exempt: Boolean) : BatteryOptimizationReader {
    override fun isExemptFromOptimization(): Boolean = exempt
}
