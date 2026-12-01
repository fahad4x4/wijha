package com.fahad.wijha.ui.settings

import app.cash.turbine.test
import com.fahad.wijha.data.appinfo.AppInfo
import com.fahad.wijha.data.appinfo.AppInfoReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class AboutViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `version information is read on start`() = runTest {
        val info = AppInfo(versionName = "0.1.0", versionCode = 1)
        val viewModel = AboutViewModel(FakeAppInfoReader(info))

        viewModel.state.test {
            assertEquals(info, awaitItem().appInfo)
        }
    }

    @Test
    fun `state starts empty before the reader answers`() {
        assertEquals(null, AboutUiState().appInfo)
        assertNull(AboutUiState(appInfo = null).appInfo)
    }

    @Test
    fun `unknown version text is passed through untouched`() = runTest {
        val viewModel = AboutViewModel(FakeAppInfoReader(AppInfo(versionName = "?", versionCode = 0)))

        assertEquals("?", viewModel.state.value.appInfo?.versionName)
        assertEquals(0L, viewModel.state.value.appInfo?.versionCode)
    }
}

private class FakeAppInfoReader(private val info: AppInfo) : AppInfoReader {
    override fun appInfo(): AppInfo = info
}
