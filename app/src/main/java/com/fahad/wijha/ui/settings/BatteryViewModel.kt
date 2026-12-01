package com.fahad.wijha.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fahad.wijha.data.battery.BatteryOptimizationReader
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BatteryUiState(
    val isExempt: Boolean = false,
    val hasLoaded: Boolean = false,
)

@HiltViewModel
class BatteryViewModel @Inject constructor(
    private val batteryOptimizationReader: BatteryOptimizationReader,
) : ViewModel() {

    private val _state = MutableStateFlow(BatteryUiState())
    val state: StateFlow<BatteryUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = BatteryUiState(
                isExempt = batteryOptimizationReader.isExemptFromOptimization(),
                hasLoaded = true,
            )
        }
    }
}
