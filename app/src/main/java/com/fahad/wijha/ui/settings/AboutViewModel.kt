package com.fahad.wijha.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fahad.wijha.data.appinfo.AppInfo
import com.fahad.wijha.data.appinfo.AppInfoReader
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AboutUiState(
    val appInfo: AppInfo? = null,
)

@HiltViewModel
class AboutViewModel @Inject constructor(
    private val appInfoReader: AppInfoReader,
) : ViewModel() {

    private val _state = MutableStateFlow(AboutUiState())
    val state: StateFlow<AboutUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch { _state.value = AboutUiState(appInfo = appInfoReader.appInfo()) }
    }
}
