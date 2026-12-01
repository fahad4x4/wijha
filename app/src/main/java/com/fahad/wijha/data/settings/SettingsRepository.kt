package com.fahad.wijha.data.settings

import com.fahad.wijha.core.settings.AppSettings
import com.fahad.wijha.core.settings.LanguageSetting
import com.fahad.wijha.core.settings.ThemeSetting
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AppSettings>

    suspend fun setTheme(theme: ThemeSetting)

    suspend fun setLanguage(language: LanguageSetting)

    /** Id of the location the arrow is following, or null when guidance is off. */
    val activeTargetId: Flow<Long?>

    suspend fun setActiveTargetId(id: Long?)
}
