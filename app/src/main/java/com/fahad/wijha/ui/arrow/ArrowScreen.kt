package com.fahad.wijha.ui.arrow

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fahad.wijha.R
import com.fahad.wijha.core.design.WijhaShapes
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.core.geo.TurnInstruction
import com.fahad.wijha.core.model.SavedLocation
import com.fahad.wijha.ui.components.CompassDial
import com.fahad.wijha.ui.components.GoldButton
import com.fahad.wijha.ui.components.OutlinedButton
import com.fahad.wijha.ui.components.PrimaryButton
import com.fahad.wijha.ui.components.WijhaIconButton
import com.fahad.wijha.ui.format.leftToRight
import com.fahad.wijha.ui.theme.WijhaTheme
import kotlin.math.roundToInt

private const val METERS_PER_KILOMETER = 1000.0

@Composable
fun ArrowScreen(
    state: ArrowUiState,
    onOpenSettings: () -> Unit,
    onOpenLocations: () -> Unit,
    onQuickSave: () -> Unit,
    onToggleNightMode: () -> Unit,
    onStopGuidance: () -> Unit,
    isNightMode: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding(),
    ) {
        ArrowTopBar(
            onOpenSettings = onOpenSettings,
            onToggleNightMode = onToggleNightMode,
            isNightMode = isNightMode,
        )

        if (state.target == null) {
            EmptyGuidance(
                hasPosition = state.hasPosition,
                onChooseTarget = onOpenLocations,
                onSaveCurrent = onQuickSave,
                modifier = Modifier.weight(1f),
            )
            return@Column
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = WijhaSpacing.M.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DestinationPill(
                target = state.target,
                onStopGuidance = onStopGuidance,
            )

            Spacer(modifier = Modifier.height(WijhaSpacing.S.dp))

            if (state.distanceMeters != null) {
                Text(
                    text = distanceText(state.distanceMeters),
                    style = MaterialTheme.typography.displayLarge,
                    color = WijhaTheme.colors.textPrimary,
                    textAlign = TextAlign.Center,
                )
            } else {
                Text(
                    text = stringResource(R.string.arrow_waiting_for_fix),
                    style = MaterialTheme.typography.headlineSmall,
                    color = WijhaTheme.colors.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = WijhaSpacing.S.dp),
                )
            }

            AccuracyLine(state = state)

            Spacer(modifier = Modifier.height(WijhaSpacing.XS.dp))

            CompassDial(angleDegrees = state.arrowAngleDegrees)

            if (state.arrived) {
                Text(
                    text = stringResource(R.string.arrow_arrived),
                    style = MaterialTheme.typography.headlineMedium,
                    color = WijhaTheme.colors.accent,
                    textAlign = TextAlign.Center,
                )
            } else {
                state.instruction?.let { instruction ->
                    InstructionCard(text = instructionText(instruction))
                }
            }

        }

        GoldButton(
            text = stringResource(R.string.arrow_quick_save),
            onClick = onQuickSave,
            enabled = state.hasPosition,
            leading = painterResource(R.drawable.ic_bookmark),
            modifier = Modifier.padding(
                start = WijhaSpacing.M.dp,
                end = WijhaSpacing.M.dp,
                bottom = WijhaSpacing.M.dp,
            ),
        )
    }
}

@Composable
private fun EmptyGuidance(
    hasPosition: Boolean,
    onChooseTarget: () -> Unit,
    onSaveCurrent: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = WijhaSpacing.M.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(WijhaSpacing.S.dp))
        CompassDial(angleDegrees = 0f)
        Spacer(modifier = Modifier.height(WijhaSpacing.M.dp))
        Text(
            text = stringResource(R.string.arrow_empty_title),
            style = MaterialTheme.typography.headlineLarge,
            color = WijhaTheme.colors.textPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(WijhaSpacing.XXS.dp))
        Text(
            text = stringResource(R.string.arrow_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = WijhaTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(WijhaSpacing.L.dp))
        PrimaryButton(
            text = stringResource(R.string.arrow_choose_target),
            onClick = onChooseTarget,
        )
        Text(
            text = stringResource(R.string.or_separator),
            style = MaterialTheme.typography.bodySmall,
            color = WijhaTheme.colors.textSecondary,
            modifier = Modifier.padding(vertical = WijhaSpacing.XS.dp),
        )
        OutlinedButton(
            text = stringResource(R.string.arrow_save_current),
            onClick = onSaveCurrent,
            enabled = hasPosition,
            leading = painterResource(R.drawable.ic_pin),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(WijhaSpacing.M.dp))
    }
}

@Composable
private fun ArrowTopBar(
    onOpenSettings: () -> Unit,
    onToggleNightMode: () -> Unit,
    isNightMode: Boolean,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = WijhaSpacing.S.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_brand),
            contentDescription = null,
            modifier = Modifier.size(34.dp),
        )
        Spacer(modifier = Modifier.size(WijhaSpacing.XS.dp))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            color = WijhaTheme.colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        WijhaIconButton(
            painter = painterResource(R.drawable.ic_moon),
            contentDescription = stringResource(
                if (isNightMode) R.string.day_mode else R.string.night_mode,
            ),
            onClick = onToggleNightMode,
            tint = WijhaTheme.colors.textSecondary,
        )
        WijhaIconButton(
            painter = painterResource(R.drawable.ic_gear),
            contentDescription = stringResource(R.string.settings_title),
            onClick = onOpenSettings,
            tint = WijhaTheme.colors.textSecondary,
        )
    }
}

@Composable
private fun DestinationPill(
    target: SavedLocation?,
    onStopGuidance: () -> Unit,
) {
    val shape = RoundedCornerShape(WijhaShapes.PILL.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(WijhaSpacing.XS.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(WijhaTheme.colors.surface, shape)
            .padding(horizontal = WijhaSpacing.M.dp, vertical = WijhaSpacing.S.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_pin),
            contentDescription = null,
            tint = WijhaTheme.colors.primary,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = target?.name ?: stringResource(R.string.arrow_no_target),
            style = MaterialTheme.typography.titleMedium,
            color = if (target == null) {
                WijhaTheme.colors.textSecondary
            } else {
                WijhaTheme.colors.textPrimary
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (target != null) {
            Text(
                text = stringResource(R.string.stop_guidance_short),
                style = MaterialTheme.typography.labelMedium,
                color = WijhaTheme.colors.primary,
                modifier = Modifier
                    .background(WijhaTheme.colors.surfaceVariant, shape)
                    .padding(horizontal = WijhaSpacing.S.dp, vertical = WijhaSpacing.XXS.dp)
                    .clickablePill(onStopGuidance),
            )
        }
    }
}

@Composable
private fun AccuracyLine(state: ArrowUiState) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(WijhaSpacing.XS.dp),
        modifier = Modifier.padding(top = WijhaSpacing.XXS.dp),
    ) {
        state.accuracyMeters?.let { accuracyMeters ->
            Icon(
                painter = painterResource(R.drawable.ic_target),
                contentDescription = null,
                tint = WijhaTheme.colors.textSecondary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = if (state.isAccuracyWeak) {
                    stringResource(R.string.arrow_accuracy_weak)
                } else {
                    stringResource(R.string.arrow_accuracy, accuracyMeters.roundToInt())
                },
                style = MaterialTheme.typography.bodySmall,
                color = WijhaTheme.colors.textSecondary,
            )
            if (state.target != null && !state.arrived) {
                Box(
                    modifier = Modifier
                        .size(width = 3.dp, height = 3.dp)
                        .background(WijhaTheme.colors.ringTrack, RoundedCornerShape(999.dp)),
                )
                Text(
                    text = stringResource(
                        R.string.remaining_percentage,
                        leftToRight(state.remainingPercent.toString()),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = WijhaTheme.colors.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun InstructionCard(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .background(WijhaTheme.colors.surface, RoundedCornerShape(20.dp))
            .padding(vertical = WijhaSpacing.M.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.headlineMedium,
            color = WijhaTheme.colors.textPrimary,
        )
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

/** Keeps the clickable area on the small stop pill without a ripple that would look like a button. */
private fun Modifier.clickablePill(onClick: () -> Unit): Modifier =
    this.clickable(onClick = onClick)
