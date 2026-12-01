package com.fahad.wijha.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.ui.theme.WijhaTheme

/** Instruction line under the arrow, always accent coloured and centred. */
@Composable
fun InstructionText(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMedium,
        color = WijhaTheme.colors.accent,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth(),
    )
}

/** Compass ring with the arrow rotated by the relative angle in degrees. */
@Composable
fun CompassDial(
    angleDegrees: Float,
    modifier: Modifier = Modifier,
) {
    val trackColor = WijhaTheme.colors.ringTrack
    val arrowColor = WijhaTheme.colors.accent
    val pivotColor = WijhaTheme.colors.primary
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxWidth().height(240.dp)) {
            val radius = size.minDimension / 2f - RING_STROKE
            drawCircle(
                color = trackColor,
                radius = radius,
                style = Stroke(width = RING_STROKE, cap = StrokeCap.Round),
            )

            val center = Offset(size.width / 2f, size.height / 2f)
            val arrowLength = radius * ARROW_LENGTH_RATIO
            val radians = Math.toRadians(angleDegrees.toDouble())
            val direction = Offset(
                x = Math.sin(radians).toFloat(),
                y = -Math.cos(radians).toFloat(),
            )
            val tip = Offset(
                x = center.x + direction.x * arrowLength,
                y = center.y + direction.y * arrowLength,
            )
            val perpendicular = Offset(x = -direction.y, y = direction.x)
            val baseHalf = arrowLength * ARROW_BASE_RATIO
            val path = Path().apply {
                moveTo(tip.x, tip.y)
                lineTo(
                    center.x + perpendicular.x * baseHalf - direction.x * arrowLength * ARROW_TAIL,
                    center.y + perpendicular.y * baseHalf - direction.y * arrowLength * ARROW_TAIL,
                )
                lineTo(
                    center.x - perpendicular.x * baseHalf - direction.x * arrowLength * ARROW_TAIL,
                    center.y - perpendicular.y * baseHalf - direction.y * arrowLength * ARROW_TAIL,
                )
                close()
            }
            drawPath(path = path, color = arrowColor)
            drawCircle(color = pivotColor, radius = PIVOT_RADIUS, center = center)
        }
    }
}

/** Remaining distance row: label on one side, percentage on the other. */
@Composable
fun RemainingProgress(
    label: String,
    percentageText: String,
    fraction: Float,
    modifier: Modifier = Modifier,
) {
    androidx.compose.foundation.layout.Column(
        modifier = modifier.fillMaxWidth().padding(top = WijhaSpacing.XS.dp),
        verticalArrangement = Arrangement.spacedBy(WijhaSpacing.XXS.dp),
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = WijhaTheme.colors.textSecondary,
            )
            Text(
                text = percentageText,
                style = MaterialTheme.typography.labelMedium,
                color = WijhaTheme.colors.primary,
            )
        }
        ProgressBar(fraction = fraction)
    }
}

private const val RING_STROKE = 14f
private const val ARROW_LENGTH_RATIO = 0.62f
private const val ARROW_BASE_RATIO = 0.42f
private const val ARROW_TAIL = 0.30f
private const val PIVOT_RADIUS = 12f
