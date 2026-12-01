package com.fahad.wijha.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.fahad.wijha.R
import com.fahad.wijha.core.design.WijhaShapes
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.ui.theme.WijhaTheme

/**
 * Screen header: back arrow drawn with glyphs so it mirrors with the layout direction, a centred
 * title and an optional trailing action.
 */
@Composable
fun WijhaTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    androidx.compose.foundation.layout.Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = WijhaSpacing.M.dp),
        ) {
            Box(modifier = Modifier.width(56.dp), contentAlignment = Alignment.CenterStart) {
                if (onBack != null) {
                    BackButton(onClick = onBack)
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = WijhaTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            Box(contentAlignment = Alignment.CenterEnd) {
                trailing?.invoke()
            }
        }
        HorizontalDivider(color = WijhaTheme.colors.divider)
    }
}

@Composable
fun BackButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Chevron(color = WijhaTheme.colors.primary, pointsOutwards = false)
    }
}

/** Pill shaped filter chip; selected chips use the primary colour. */
@Composable
fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(WijhaShapes.PILL.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                if (selected) WijhaTheme.colors.primary else WijhaTheme.colors.surfaceVariant,
                shape,
            )
            .padding(horizontal = WijhaSpacing.M.dp, vertical = WijhaSpacing.XS.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) WijhaTheme.colors.onPrimary else WijhaTheme.colors.textPrimary,
        )
    }
}

@Composable
fun FilterChipRow(
    allLabel: String,
    types: List<String>,
    selectedType: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(WijhaSpacing.XS.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = WijhaSpacing.XS.dp),
    ) {
        FilterChip(
            label = allLabel,
            selected = selectedType == null,
            onClick = { onSelect(null) },
        )
        types.forEach { type ->
            FilterChip(
                label = type,
                selected = selectedType == type,
                onClick = { onSelect(type) },
            )
        }
    }
}
