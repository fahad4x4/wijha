package com.fahad.wijha.ui.arrow

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fahad.wijha.R
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.core.geo.TurnInstruction
import com.fahad.wijha.core.model.SavedLocation
import com.fahad.wijha.ui.components.CompassDial
import com.fahad.wijha.ui.components.InstructionText
import com.fahad.wijha.ui.components.PrimaryButton
import com.fahad.wijha.ui.components.RemainingProgress
import com.fahad.wijha.ui.components.SecondaryButton
import com.fahad.wijha.ui.components.WijhaCard
import com.fahad.wijha.ui.components.WijhaTextButton
import com.fahad.wijha.ui.format.leftToRight
import com.fahad.wijha.ui.theme.WijhaTheme
import kotlin.math.roundToInt

private const val METERS_PER_KILOMETER = 1000.0

@Composable
fun ArrowScreen(
    state: ArrowUiState,
    onOpenLocations: () -> Unit,
    onOpenSettings: () -> Unit,
    onQuickSave: () -> Unit,
    onToggleNightMode: () -> Unit,
    onStopGuidance: () -> Unit,
    isNightMode: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = WijhaSpacing.M.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        Spacer(modifier = Modifier.height(WijhaSpacing.M.dp))
        HeadingCard(state = state)

        Spacer(modifier = Modifier.height(WijhaSpacing.L.dp))
        CompassDial(angleDegrees = state.arrowAngleDegrees)

        if (state.arrived) {
            Spacer(modifier = Modifier.height(WijhaSpacing.M.dp))
            Text(
                text = stringResource(R.string.arrow_arrived),
                style = MaterialTheme.typography.headlineMedium,
                color = WijhaTheme.colors.accent,
                textAlign = TextAlign.Center,
            )
        } else {
            state.instruction?.let { instruction ->
                Spacer(modifier = Modifier.height(WijhaSpacing.M.dp))
                InstructionText(text = instructionText(instruction))
            }
        }

        Spacer(modifier = Modifier.height(WijhaSpacing.L.dp))
        PrimaryButton(
            text = stringResource(R.string.arrow_quick_save),
            onClick = onQuickSave,
            enabled = state.hasPosition,
        )
        if (state.target != null) {
            Spacer(modifier = Modifier.height(WijhaSpacing.XS.dp))
            SecondaryButton(
                text = stringResource(R.string.stop_guidance),
                onClick = onStopGuidance,
            )
        }
        Spacer(modifier = Modifier.height(WijhaSpacing.XS.dp))
        SecondaryButton(
            text = stringResource(if (isNightMode) R.string.day_mode else R.string.night_mode),
            onClick = onToggleNightMode,
        )
        Spacer(modifier = Modifier.height(WijhaSpacing.XS.dp))
        WijhaTextButton(
            text = stringResource(R.string.arrow_open_locations),
            onClick = onOpenLocations,
            modifier = Modifier.fillMaxWidth(),
        )
        WijhaTextButton(
            text = stringResource(R.string.settings_title),
            onClick = onOpenSettings,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(WijhaSpacing.M.dp))
    }
}

@Composable
private fun HeadingCard(state: ArrowUiState) {
    WijhaCard {
        Text(
            text = state.target?.name ?: stringResource(R.string.arrow_no_target),
            style = MaterialTheme.typography.titleMedium,
            color = WijhaTheme.colors.textSecondary,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(WijhaSpacing.XXS.dp))
        if (state.distanceMeters != null) {
            Text(
                text = distanceText(state.distanceMeters),
                style = MaterialTheme.typography.displayLarge,
                color = WijhaTheme.colors.textPrimary,
            )
        } else {
            Text(
                text = stringResource(R.string.arrow_waiting_for_fix),
                style = MaterialTheme.typography.titleMedium,
                color = WijhaTheme.colors.textPrimary,
            )
        }
        state.accuracyMeters?.let { accuracyMeters ->
            Text(
                text = if (state.isAccuracyWeak) {
                    stringResource(R.string.arrow_accuracy_weak)
                } else {
                    stringResource(R.string.arrow_accuracy, accuracyMeters.roundToInt())
                },
                style = MaterialTheme.typography.bodySmall,
                color = WijhaTheme.colors.textSecondary,
            )
        }
        if (state.target != null && !state.arrived) {
            RemainingProgress(
                label = stringResource(R.string.remaining_label),
                percentageText = stringResource(
                    R.string.remaining_percentage,
                    leftToRight(state.remainingPercent.toString()),
                ),
                fraction = state.remainingFraction,
            )
        }
    }
}

@Composable
private fun distanceText(distanceMeters: Double): String =
    if (distanceMeters < METERS_PER_KILOMETER) {
        stringResource(
            R.string.arrow_distance_meters,
            leftToRight(distanceMeters.roundToInt().toString()),
        )
    } else {
        stringResource(
            R.string.arrow_distance_kilometers,
            leftToRight(String.format("%.1f", distanceMeters / METERS_PER_KILOMETER)),
        )
    }

@Composable
private fun instructionText(instruction: TurnInstruction): String = when (instruction) {
    TurnInstruction.STRAIGHT_AHEAD -> stringResource(R.string.instruction_straight_ahead)
    TurnInstruction.TURN_LEFT -> stringResource(R.string.instruction_turn_left)
    TurnInstruction.TURN_RIGHT -> stringResource(R.string.instruction_turn_right)
    TurnInstruction.TURN_AROUND -> stringResource(R.string.instruction_turn_around)
}
