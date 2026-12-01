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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fahad.wijha.core.design.ShapePoint
import com.fahad.wijha.core.design.WijhaArrowShape
import com.fahad.wijha.core.design.WijhaNeedleColors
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

/** Compass ring with the Wijha needle rotated by the relative angle in degrees. */
@Composable
fun CompassDial(
    angleDegrees: Float,
    modifier: Modifier = Modifier,
) {
    val trackColor = WijhaTheme.colors.ringTrack

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxWidth().height(DIAL_HEIGHT)) {
            val radius = size.minDimension / 2f - RING_STROKE
            drawCircle(
                color = trackColor,
                radius = radius,
                style = Stroke(width = RING_STROKE, cap = StrokeCap.Round),
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(DIAL_HEIGHT)
                .graphicsLayer { rotationZ = WijhaArrowShape.rotationForBearing(angleDegrees) },
        ) {
            val innerRadius = size.minDimension / 2f - RING_STROKE * 1.5f
            val needleRadius = innerRadius * NEEDLE_RADIUS_FRACTION
            val center = Offset(size.width / 2f, size.height / 2f)
            val strokeWidth = WijhaArrowShape.strokeWidthForRadius(needleRadius)

            fun pathOf(layer: List<ShapePoint>): Path {
                val points = WijhaArrowShape.scale(layer, needleRadius)
                return Path().apply {
                    moveTo(center.x + points[0].x, center.y + points[0].y)
                    points.drop(1).forEach { point -> lineTo(center.x + point.x, center.y + point.y) }
                    close()
                }
            }

            val bodyPath = pathOf(WijhaArrowShape.body)
            drawPath(path = bodyPath, color = Color(WijhaNeedleColors.BODY))
            drawPath(path = pathOf(WijhaArrowShape.redFace), color = Color(WijhaNeedleColors.RED_FACE))
            drawPath(path = pathOf(WijhaArrowShape.lightFace), color = Color(WijhaNeedleColors.LIGHT_FACE))
            drawPath(
                path = bodyPath,
                color = Color(WijhaNeedleColors.OUTLINE),
                style = Stroke(width = strokeWidth, join = StrokeJoin.Round),
            )

            drawCircle(
                color = Color(WijhaNeedleColors.PIVOT_FILL),
                radius = WijhaArrowShape.pivotRadiusForRadius(needleRadius),
                center = center,
            )
            drawCircle(
                color = Color(WijhaNeedleColors.PIVOT_STROKE),
                radius = WijhaArrowShape.pivotRadiusForRadius(needleRadius),
                center = center,
                style = Stroke(
                    width = WijhaArrowShape.pivotStrokeWidthForRadius(needleRadius),
                ),
            )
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

private val DIAL_HEIGHT = 240.dp
private const val RING_STROKE = 14f
private const val NEEDLE_RADIUS_FRACTION = 0.90f
