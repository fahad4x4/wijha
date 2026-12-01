package com.fahad.wijha.ui.locations

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fahad.wijha.core.model.ImportErrorReason
import com.fahad.wijha.core.model.ImportResult
import com.fahad.wijha.data.document.DocumentStore
import com.fahad.wijha.data.json.LocationFileParseResult
import com.fahad.wijha.data.json.LocationJsonParser
import com.fahad.wijha.data.json.encodeLocations
import com.fahad.wijha.data.json.planImport
import com.fahad.wijha.data.repository.LocationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class LocationsViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    private val documentStore: DocumentStore,
) : ViewModel() {

    private val importResult = MutableStateFlow<ImportResult?>(null)
    private val importFileError = MutableStateFlow<ImportErrorReason?>(null)
    private val exportOutcome = MutableStateFlow<ExportOutcome?>(null)

    val uiState: StateFlow<LocationsUiState> = combine(
        locationRepository.observeLocations(),
        importResult,
        importFileError,
        exportOutcome,
    ) { locations, result, fileError, outcome ->
        LocationsUiState(
            groups = groupByType(locations),
            importResult = result,
            importFileError = fileError,
            exportOutcome = outcome,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LocationsUiState(),
    )

    fun importFrom(uri: Uri) {
        viewModelScope.launch { importFromText(documentStore.readText(uri)) }
    }

    fun exportTo(uri: Uri) {
        viewModelScope.launch {
            val saved = documentStore.writeText(uri, exportText())
            exportOutcome.value = if (saved) ExportOutcome.SAVED else ExportOutcome.FAILED
        }
    }

    suspend fun importFromText(text: String?) {
        importFileError.value = null
        importResult.value = null
        if (text == null) {
            importFileError.value = ImportErrorReason.MALFORMED_FILE
            return
        }

        when (val parsed = LocationJsonParser.parse(text)) {
            is LocationFileParseResult.MalformedFile -> {
                importFileError.value = parsed.reason
            }

            is LocationFileParseResult.Parsed -> {
                val existing = locationRepository.observeLocations().first()
                val plan = planImport(candidates = parsed.value.locations, existing = existing)
                if (plan.toInsert.isNotEmpty()) {
                    locationRepository.addLocations(plan.toInsert)
                }
                importResult.value = ImportResult(
                    addedCount = plan.toInsert.size,
                    errors = parsed.value.errors,
                    skippedCount = plan.skippedCount,
                )
            }
        }
    }

    suspend fun exportText(): String = encodeLocations(locationRepository.observeLocations().first())
}
