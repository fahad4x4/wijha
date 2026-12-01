package com.fahad.wijha.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.fahad.wijha.core.guidance.parseActiveTargetId
import com.fahad.wijha.core.settings.AppSettings
import com.fahad.wijha.core.settings.LanguageSetting
import com.fahad.wijha.core.settings.ThemeSetting
import com.fahad.wijha.core.settings.parseLanguageSetting
import com.fahad.wijha.core.settings.parseThemeSetting
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val THEME_KEY = stringPreferencesKey("theme")
private val LANGUAGE_KEY = stringPreferencesKey("language")
private val ACTIVE_TARGET_KEY = stringPreferencesKey("active_target_id")

@Singleton
class DataStoreSettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val settings: Flow<AppSettings> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences -> preferences.toAppSettings() }

    override val activeTargetId: Flow<Long?> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences -> parseActiveTargetId(preferences[ACTIVE_TARGET_KEY]) }

    override suspend fun setActiveTargetId(id: Long?) {
        dataStore.edit { preferences ->
            if (id == null) {
                preferences.remove(ACTIVE_TARGET_KEY)
            } else {
                preferences[ACTIVE_TARGET_KEY] = id.toString()
            }
        }
    }

    override suspend fun setTheme(theme: ThemeSetting) {
        dataStore.edit { preferences -> preferences[THEME_KEY] = theme.name }
    }

    override suspend fun setLanguage(language: LanguageSetting) {
        dataStore.edit { preferences -> preferences[LANGUAGE_KEY] = language.name }
    }
}

private fun Preferences.toAppSettings(): AppSettings = AppSettings(
    theme = parseThemeSetting(this[THEME_KEY]),
    language = parseLanguageSetting(this[LANGUAGE_KEY]),
)
