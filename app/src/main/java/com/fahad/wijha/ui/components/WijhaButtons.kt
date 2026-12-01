package com.fahad.wijha.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.fahad.wijha.core.design.WijhaShapes
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.ui.theme.WijhaTheme

private val PillShape = RoundedCornerShape(WijhaShapes.PILL.dp)

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = PillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = WijhaTheme.colors.primary,
            contentColor = WijhaTheme.colors.onPrimary,
            disabledContainerColor = WijhaTheme.colors.surfaceVariant,
            disabledContentColor = WijhaTheme.colors.textSecondary,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = PillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = WijhaTheme.colors.nightSurface,
            contentColor = WijhaTheme.colors.textPrimary,
            disabledContainerColor = WijhaTheme.colors.surfaceVariant,
            disabledContentColor = WijhaTheme.colors.textSecondary,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun WijhaTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accent: Boolean = false,
) {
    TextButton(onClick = onClick, enabled = enabled, modifier = modifier) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (accent) WijhaTheme.colors.accent else WijhaTheme.colors.primary,
        )
    }
}

/** Compact outlined action used in the top bar and list rows. */
@Composable
fun WijhaActionChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextButton(onClick = onClick, shape = PillShape, modifier = modifier) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = WijhaTheme.colors.primary,
        )
    }
}

/** Inline centred icon and text, mirrored automatically in right-to-left layouts. */
@Composable
fun WijhaIconText(
    icon: ImageVector?,
    text: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start,
) {
    val direction = LocalLayoutDirection.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            WijhaSpacing.XS.dp,
            alignment = if (direction == LayoutDirection.Rtl) Alignment.End else Alignment.Start,
        ),
        modifier = modifier.padding(vertical = WijhaSpacing.XXS.dp),
    ) {
        icon?.let {
            Icon(
                imageVector = it,
                contentDescription = null,
                tint = WijhaTheme.colors.textSecondary,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = WijhaTheme.colors.textSecondary,
            textAlign = textAlign,
        )
    }
}
