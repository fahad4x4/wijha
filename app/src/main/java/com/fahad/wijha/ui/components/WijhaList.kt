package com.fahad.wijha.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.fahad.wijha.core.design.WijhaShapes
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.ui.theme.WijhaTheme

/**
 * A row in any list: optional coloured tag, title, subtitle and a chevron that points the way the
 * language reads. Everything is mirrored through LocalLayoutDirection, so no manual flipping.
 */
@Composable
fun ListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    tag: String? = null,
    tagColor: Color = WijhaTheme.colors.primary,
    onClick: (() -> Unit)? = null,
    trailingChevron: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(WijhaShapes.MEDIUM.dp))
            .let { if (onClick != null) it.clickable(role = Role.Button, onClick = onClick) else it }
            .padding(horizontal = WijhaSpacing.M.dp, vertical = WijhaSpacing.S.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(WijhaSpacing.XS.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = WijhaTheme.colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                tag?.let { text -> CategoryTag(text = text, color = tagColor) }
            }
            subtitle?.let { text ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    color = WijhaTheme.colors.textSecondary,
                )
            }
        }

        trailing?.invoke()

        if (trailingChevron) {
            Spacer(modifier = Modifier.width(WijhaSpacing.XS.dp))
            Chevron()
        }
    }
}

/** Chevron pointing outwards; the path flips with the layout direction. */
@Composable
fun Chevron(
    color: Color = WijhaTheme.colors.textSecondary,
    pointsOutwards: Boolean = true,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val flip = if (pointsOutwards) isRtl else !isRtl
    Canvas(
        modifier = Modifier
            .size(width = 10.dp, height = 18.dp)
            .scale(scaleX = if (flip) -1f else 1f, scaleY = 1f),
    ) {
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, size.height / 2f)
            lineTo(0f, size.height)
        }
        drawPath(path = path, color = color, style = Stroke(width = 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** Single row inside a settings card, without a chevron. */
@Composable
fun ActionRow(
    title: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .let { if (onClick != null) it.clickable(role = Role.Button, onClick = onClick) else it }
            .padding(horizontal = WijhaSpacing.M.dp, vertical = WijhaSpacing.S.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = WijhaTheme.colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        trailing?.invoke()
    }
}

/** Reads a percentage as a progress bar row: track ringTrack, fill primary. */
@Composable
fun ProgressBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    height: Int = 8,
    fill: Color = WijhaTheme.colors.primary,
) {
    val shape = RoundedCornerShape(WijhaShapes.PILL.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .size(width = 0.dp, height = height.dp)
            .clip(shape)
            .background(WijhaTheme.colors.ringTrack, shape),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .size(width = 0.dp, height = height.dp)
                .clip(shape)
                .background(fill, shape),
        )
    }
}

/** Coloured dot used for categories in headers. */
@Composable
fun ColorDot(color: Color, size: Int = 10) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(color),
    )
}
