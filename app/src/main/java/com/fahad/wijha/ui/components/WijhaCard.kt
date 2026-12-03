package com.fahad.wijha.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fahad.wijha.core.design.WijhaShapes
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.ui.theme.WijhaTheme

/** Surface coloured block with the card radius. Contrast replaces shadow, so elevation is zero. */
@Composable
fun WijhaCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    color: Color = WijhaTheme.colors.surface,
    contentPadding: PaddingValues = PaddingValues(WijhaSpacing.M.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(WijhaShapes.CARD.dp)
    val base = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(color, shape)

    Column(
        modifier = if (onClick == null) base.padding(contentPadding) else base,
        verticalArrangement = Arrangement.spacedBy(WijhaSpacing.XXS.dp),
    ) {
        if (onClick == null) {
            content()
        } else {
            Column(modifier = Modifier.clickable(onClick = onClick).padding(WijhaSpacing.M.dp)) {
                content()
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    tagColor: Color = WijhaTheme.colors.primary,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(
                top = WijhaSpacing.M.dp,
                bottom = WijhaSpacing.XS.dp,
                start = WijhaSpacing.XXS.dp,
                end = WijhaSpacing.XXS.dp,
            ),
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(tagColor),
        )
        Spacer(modifier = Modifier.width(WijhaSpacing.XS.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = WijhaTheme.colors.textSecondary,
        )
    }
}

/** Small coloured tag naming the category of a place. Never a large fill. */
@Composable
fun CategoryTag(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(WijhaShapes.PILL.dp)
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .clip(shape)
            .background(color.copy(alpha = TAG_ALPHA), shape)
            .padding(horizontal = WijhaSpacing.XS.dp, vertical = WijhaSpacing.XXS.dp),
    )
}

private const val TAG_ALPHA = 0.18f
