package com.fahad.wijha.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fahad.wijha.core.design.ShapePoint
import com.fahad.wijha.core.design.WijhaArrowShape
import com.fahad.wijha.core.design.WijhaNeedleColors
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.ui.theme.WijhaTheme
import kotlin.math.cos
import kotlin.math.sin

/** Instruction line under the arrow, bold and centred like the dial caption. */
@Composable
fun InstructionText(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMedium,
        color = WijhaTheme.colors.textPrimary,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth(),
    )
}

/**
 * Compass dial: a bezel with ticks, a fixed gold marker at the top marking "straight ahead", and
 * the needle rotated by the relative angle. Only the needle turns, so the marker keeps meaning.
 */
@Composable
fun CompassDial(
    angleDegrees: Float,
    modifier: Modifier = Modifier,
) {
    val trackColor = WijhaTheme.colors.ringTrack
    val markerColor = WijhaTheme.colors.accent

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxWidth().height(DIAL_HEIGHT)) {
            val radius = size.minDimension / 2f - RING_STROKE
            val center = Offset(size.width / 2f, size.height / 2f)

            drawCircle(
                color = trackColor,
                radius = radius,
                center = center,
                style = Stroke(width = RING_STROKE),
            )

            val tickCount = 60
            repeat(tickCount) { index ->
                val angle = Math.toRadians((index * 6 - 90).toDouble())
                val major = index % 5 == 0
                val length = if (major) MAJOR_TICK else MINOR_TICK
                val start = radius - length
                drawLine(
                    color = trackColor,
                    start = Offset(
                        x = center.x + (start * cos(angle)).toFloat(),
                        y = center.y + (start * sin(angle)).toFloat(),
                    ),
                    end = Offset(
                        x = center.x + (radius * cos(angle)).toFloat(),
                        y = center.y + (radius * sin(angle)).toFloat(),
                    ),
                    strokeWidth = if (major) MAJOR_TICK_STROKE else MINOR_TICK_STROKE,
                    cap = StrokeCap.Round,
                )
            }

            val markerWidth = radius * 0.055f
            val markerHeight = radius * 0.10f
            val markerTop = center.y - (radius - markerHeight - TICK_GAP)
            val marker = Path().apply {
                moveTo(center.x, markerTop)
                lineTo(center.x + markerWidth, markerTop + markerHeight)
                lineTo(center.x - markerWidth, markerTop + markerHeight)
                close()
            }
            drawPath(path = marker, color = markerColor)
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
            drawPath(path = pathOf(WijhaArrowShape.shadedFace), color = Color(WijhaNeedleColors.SHADED_FACE))
            drawPath(path = pathOf(WijhaArrowShape.litFace), color = Color(WijhaNeedleColors.LIT_FACE))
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

/** Progress row: label on one side, percentage on the other, gold bar underneath. */
@Composable
fun RemainingProgress(
    label: String,
    percentageText: String,
    fraction: Float,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(top = WijhaSpacing.XS.dp),
        verticalArrangement = Arrangement.spacedBy(WijhaSpacing.XXS.dp),
    ) {
        Row(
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
                color = WijhaTheme.colors.accent,
            )
        }
        ProgressBar(fraction = fraction, fill = WijhaTheme.colors.accent)
    }
}

private val DIAL_HEIGHT = 264.dp
private const val RING_STROKE = 2.5f
private const val NEEDLE_RADIUS_FRACTION = 0.62f
private const val TICK_GAP = 6f
private const val MAJOR_TICK = 22f
private const val MINOR_TICK = 11f
private const val MAJOR_TICK_STROKE = 2.6f
private const val MINOR_TICK_STROKE = 1.6f
