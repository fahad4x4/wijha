package com.fahad.wijha.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fahad.wijha.core.settings.AppSettings
import com.fahad.wijha.core.settings.ThemeSetting
import com.fahad.wijha.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Supplies the app-wide theme and language choices to the root of the composition. */
@HiltViewModel
class AppSettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppSettings(),
    )

    fun toggleNightMode(currentlyDark: Boolean) {
        viewModelScope.launch {
            settingsRepository.setTheme(if (currentlyDark) ThemeSetting.LIGHT else ThemeSetting.DARK)
        }
    }
}
