package com.fahad.wijha.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fahad.wijha.core.settings.AppSettings
import com.fahad.wijha.core.settings.LanguageSetting
import com.fahad.wijha.core.settings.ThemeSetting
import com.fahad.wijha.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Shared by the language and theme screens: shows the current choices. */
abstract class ChoiceViewModel(settingsRepository: SettingsRepository) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppSettings(),
    )
}

@HiltViewModel
class LanguageViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ChoiceViewModel(settingsRepository) {

    fun select(language: LanguageSetting) {
        viewModelScope.launch { settingsRepository.setLanguage(language) }
    }
}

@HiltViewModel
class ThemeViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ChoiceViewModel(settingsRepository) {

    fun select(theme: ThemeSetting) {
        viewModelScope.launch { settingsRepository.setTheme(theme) }
    }
}
