package com.fahad.wijha.ui.arrow

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fahad.wijha.R
import com.fahad.wijha.core.geo.TurnInstruction
import com.fahad.wijha.core.model.SavedLocation
import com.fahad.wijha.ui.theme.WijhaTheme
import kotlin.math.roundToInt

private const val METERS_PER_KILOMETER = 1000.0

@Composable
fun ArrowScreen(
    state: ArrowUiState,
    onOpenLocations: () -> Unit,
    onOpenSettings: () -> Unit,
    onQuickSave: () -> Unit,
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
        val target = state.target
        if (target == null) {
            Text(
                text = stringResource(R.string.arrow_no_target),
                style = MaterialTheme.typography.headlineSmall,
            )
        } else {
            TargetGuidance(state = state, target = target)
        }

        state.accuracyMeters?.let { accuracyMeters ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (state.isAccuracyWeak) {
                    stringResource(R.string.arrow_accuracy_weak)
                } else {
                    stringResource(R.string.arrow_accuracy, accuracyMeters.roundToInt())
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
        TextButton(onClick = onQuickSave) {
            Text(text = stringResource(R.string.arrow_quick_save))
        }
        TextButton(onClick = onOpenLocations) {
            Text(text = stringResource(R.string.arrow_open_locations))
        }
        TextButton(onClick = onOpenSettings) {
            Text(text = stringResource(R.string.settings_title))
        }
    }
}

@Composable
private fun TargetGuidance(state: ArrowUiState, target: SavedLocation) {
    Text(text = target.name, style = MaterialTheme.typography.titleLarge)

    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = state.distanceMeters?.let { distanceMeters -> distanceText(distanceMeters) }
            ?: stringResource(R.string.arrow_waiting_for_fix),
        style = MaterialTheme.typography.displaySmall,
    )

    Spacer(modifier = Modifier.height(24.dp))
    DirectionArrow(
        angleDegrees = state.arrowAngleDegrees,
        modifier = Modifier.size(160.dp),
    )

    if (state.arrived) {
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.arrow_arrived),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    } else {
        state.instruction?.let { instruction ->
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = instructionText(instruction),
                style = MaterialTheme.typography.headlineSmall,
            )
        }
    }
}

@Composable
private fun DirectionArrow(angleDegrees: Float, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    Canvas(modifier = modifier.rotate(angleDegrees)) {
        val arrow = Path().apply {
            moveTo(size.width / 2f, 0f)
            lineTo(size.width, size.height)
            lineTo(size.width / 2f, size.height * 0.75f)
            lineTo(0f, size.height)
            close()
        }
        drawPath(path = arrow, color = color)
    }
}

@Composable
private fun distanceText(distanceMeters: Double): String =
    if (distanceMeters < METERS_PER_KILOMETER) {
        stringResource(R.string.arrow_distance_meters, distanceMeters.roundToInt())
    } else {
        stringResource(
            R.string.arrow_distance_kilometers,
            (distanceMeters / METERS_PER_KILOMETER).toFloat(),
        )
    }

@Composable
private fun instructionText(instruction: TurnInstruction): String = when (instruction) {
    TurnInstruction.STRAIGHT_AHEAD -> stringResource(R.string.instruction_straight_ahead)
    TurnInstruction.TURN_LEFT -> stringResource(R.string.instruction_turn_left)
    TurnInstruction.TURN_RIGHT -> stringResource(R.string.instruction_turn_right)
    TurnInstruction.TURN_AROUND -> stringResource(R.string.instruction_turn_around)
}

@Preview(showBackground = true)
@Composable
private fun ArrowScreenPreview() {
    WijhaTheme {
        ArrowScreen(
            state = ArrowUiState(
                target = SavedLocation("خيمة", "تخييم", 24.7743, 46.7386),
                hasPosition = true,
                distanceMeters = 450.0,
                arrowAngleDegrees = 35f,
                instruction = TurnInstruction.TURN_RIGHT,
                accuracyMeters = 8.0,
            ),
            onOpenLocations = {},
            onOpenSettings = {},
            onQuickSave = {},
        )
    }
}
