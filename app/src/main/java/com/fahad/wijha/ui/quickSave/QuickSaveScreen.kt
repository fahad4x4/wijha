package com.fahad.wijha.ui.quickSave

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fahad.wijha.R
import com.fahad.wijha.ui.format.leftToRight
import kotlin.math.roundToInt

@Composable
fun QuickSaveScreen(
    state: QuickSaveUiState,
    onOpenEdit: (Long) -> Unit,
    onOpenExisting: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        when (val status = state.status) {
            QuickSaveStatus.WaitingForFix, QuickSaveStatus.Saving -> {
                Text(
                    text = stringResource(R.string.quick_save_saving),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }

            is QuickSaveStatus.Saved -> {
                Text(
                    text = stringResource(R.string.quick_save_saved, status.location.name),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = status.location.type + " • " + stringResource(
                        R.string.locations_coordinates,
                        leftToRight(status.location.latitude.toString()),
                        leftToRight(status.location.longitude.toString()),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(
                        R.string.arrow_accuracy,
                        status.accuracyMeters.roundToInt(),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { status.location.id?.let(onOpenEdit) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.quick_save_open_edit))
                }
            }

            QuickSaveStatus.WeakAccuracy -> {
                Text(
                    text = stringResource(R.string.quick_save_weak_accuracy),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
            }

            is QuickSaveStatus.NearbyExists -> {
                Text(
                    text = stringResource(R.string.quick_save_nearby, status.location.name),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { status.location.id?.let(onOpenExisting) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.quick_save_open_existing))
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.back))
        }
    }
}
