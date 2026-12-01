package com.fahad.wijha.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import com.fahad.wijha.core.settings.LanguageSetting
import com.fahad.wijha.core.settings.ThemeSetting
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DataStoreSettingsRepositoryTest {

    private val themeKey = stringPreferencesKey("theme")
    private val languageKey = stringPreferencesKey("language")

    private fun repository(store: InMemoryPreferencesDataStore) = DataStoreSettingsRepository(store)

    @Test
    fun `missing values read as system defaults`() = runTest {
        val repository = repository(InMemoryPreferencesDataStore())

        val settings = repository.settings.first()

        assertEquals(ThemeSetting.SYSTEM, settings.theme)
        assertEquals(LanguageSetting.SYSTEM, settings.language)
    }

    @Test
    fun `stored names are read back`() = runTest {
        val store = InMemoryPreferencesDataStore(
            mutablePreferencesOf(themeKey to "DARK", languageKey to "ARABIC"),
        )

        val settings = repository(store).settings.first()

        assertEquals(ThemeSetting.DARK, settings.theme)
        assertEquals(LanguageSetting.ARABIC, settings.language)
    }

    @Test
    fun `unknown stored values fall back without crashing`() = runTest {
        val store = InMemoryPreferencesDataStore(
            mutablePreferencesOf(themeKey to "PURPLE", languageKey to "KLINGON"),
        )

        val settings = repository(store).settings.first()

        assertEquals(ThemeSetting.SYSTEM, settings.theme)
        assertEquals(LanguageSetting.SYSTEM, settings.language)
    }

    @Test
    fun `empty stored values fall back without crashing`() = runTest {
        val store = InMemoryPreferencesDataStore(
            mutablePreferencesOf(themeKey to "", languageKey to ""),
        )

        val settings = repository(store).settings.first()

        assertEquals(ThemeSetting.SYSTEM, settings.theme)
        assertEquals(LanguageSetting.SYSTEM, settings.language)
    }

    @Test
    fun `setting the theme stores its name and keeps the language`() = runTest {
        val store = InMemoryPreferencesDataStore()
        val repository = repository(store)

        repository.setLanguage(LanguageSetting.ENGLISH)
        repository.setTheme(ThemeSetting.LIGHT)

        val settings = repository.settings.first()
        assertEquals(ThemeSetting.LIGHT, settings.theme)
        assertEquals(LanguageSetting.ENGLISH, settings.language)
        assertEquals("LIGHT", store.current()[themeKey])
        assertEquals("ENGLISH", store.current()[languageKey])
    }

    @Test
    fun `setting the language updates the published flow`() = runTest {
        val repository = repository(InMemoryPreferencesDataStore())

        repository.setLanguage(LanguageSetting.ARABIC)
        assertEquals(LanguageSetting.ARABIC, repository.settings.first().language)

        repository.setLanguage(LanguageSetting.SYSTEM)
        assertEquals(LanguageSetting.SYSTEM, repository.settings.first().language)
    }
}

private class InMemoryPreferencesDataStore(
    initial: Preferences = mutablePreferencesOf(),
) : DataStore<Preferences> {

    private val state = MutableStateFlow(initial)

    override val data: Flow<Preferences> = state

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        val updated = transform(state.value)
        state.value = updated
        return updated
    }

    fun current(): Preferences = state.value
}
