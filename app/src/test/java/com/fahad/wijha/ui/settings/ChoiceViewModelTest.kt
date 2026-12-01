package com.fahad.wijha.ui.settings

import app.cash.turbine.test
import com.fahad.wijha.core.settings.AppSettings
import com.fahad.wijha.core.settings.LanguageSetting
import com.fahad.wijha.core.settings.ThemeSetting
import com.fahad.wijha.data.settings.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChoiceViewModelTest {

    private lateinit var repository: FakeSettingsRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = FakeSettingsRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `language screen starts on the stored choice`() = runTest {
        repository.stored.value = AppSettings(language = LanguageSetting.ENGLISH)
        val viewModel = LanguageViewModel(repository)

        viewModel.settings.test {
            assertEquals(LanguageSetting.ENGLISH, awaitItem().language)
        }
    }

    @Test
    fun `selecting a language stores it and updates the state`() = runTest {
        val viewModel = LanguageViewModel(repository)

        viewModel.settings.test {
            assertEquals(LanguageSetting.SYSTEM, awaitItem().language)

            viewModel.select(LanguageSetting.ARABIC)

            assertEquals(LanguageSetting.ARABIC, awaitItem().language)
            assertEquals(LanguageSetting.ARABIC, repository.stored.value.language)
        }
    }

    @Test
    fun `selecting every language option is stored`() = runTest {
        val viewModel = LanguageViewModel(repository)

        LanguageSetting.entries.forEach { language ->
            viewModel.select(language)
            assertEquals(language, repository.stored.value.language)
        }
    }

    @Test
    fun `selecting a language keeps the theme untouched`() = runTest {
        repository.stored.value = AppSettings(theme = ThemeSetting.DARK)
        val viewModel = LanguageViewModel(repository)

        viewModel.select(LanguageSetting.ENGLISH)

        assertEquals(ThemeSetting.DARK, repository.stored.value.theme)
    }

    @Test
    fun `theme screen starts on the stored choice`() = runTest {
        repository.stored.value = AppSettings(theme = ThemeSetting.DARK)
        val viewModel = ThemeViewModel(repository)

        viewModel.settings.test {
            assertEquals(ThemeSetting.DARK, awaitItem().theme)
        }
    }

    @Test
    fun `selecting a theme stores it and updates the state`() = runTest {
        val viewModel = ThemeViewModel(repository)

        viewModel.settings.test {
            assertEquals(ThemeSetting.SYSTEM, awaitItem().theme)

            viewModel.select(ThemeSetting.LIGHT)

            assertEquals(ThemeSetting.LIGHT, awaitItem().theme)
            assertEquals(ThemeSetting.LIGHT, repository.stored.value.theme)
        }
    }

    @Test
    fun `selecting every theme option is stored`() = runTest {
        val viewModel = ThemeViewModel(repository)

        ThemeSetting.entries.forEach { theme ->
            viewModel.select(theme)
            assertEquals(theme, repository.stored.value.theme)
        }
    }

    @Test
    fun `selecting a theme keeps the language untouched`() = runTest {
        repository.stored.value = AppSettings(language = LanguageSetting.ARABIC)
        val viewModel = ThemeViewModel(repository)

        viewModel.select(ThemeSetting.LIGHT)

        assertEquals(LanguageSetting.ARABIC, repository.stored.value.language)
    }
}

internal class FakeSettingsRepository : SettingsRepository {
    val stored = MutableStateFlow(AppSettings())
    val activeTarget = MutableStateFlow<Long?>(null)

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
