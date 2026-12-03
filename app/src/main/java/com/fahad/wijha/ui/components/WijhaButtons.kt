package com.fahad.wijha.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.fahad.wijha.core.design.WijhaShapes
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.ui.theme.WijhaTheme

private val ActionShape = RoundedCornerShape(18.dp)
private val PillShape = RoundedCornerShape(WijhaShapes.PILL.dp)

/** The one main action of a screen: blue, full width. */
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
        shape = ActionShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = WijhaTheme.colors.primary,
            contentColor = WijhaTheme.colors.onPrimary,
            disabledContainerColor = WijhaTheme.colors.surfaceVariant,
            disabledContentColor = WijhaTheme.colors.textSecondary,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(BUTTON_HEIGHT),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

/** Gold action: the gesture the user repeats most, so it gets the warmest colour on screen. */
@Composable
fun GoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leading: Painter? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = ActionShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = WijhaTheme.colors.accent,
            contentColor = WijhaTheme.colors.onAccent,
            disabledContainerColor = WijhaTheme.colors.surfaceVariant,
            disabledContentColor = WijhaTheme.colors.textSecondary,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(BUTTON_HEIGHT),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(WijhaSpacing.XS.dp),
        ) {
            Text(text = text, style = MaterialTheme.typography.labelLarge)
            leading?.let { painter ->
                Icon(
                    painter = painter,
                    contentDescription = null,
                    tint = WijhaTheme.colors.onAccent,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/** Quieter full width action on the raised surface. */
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
        shape = ActionShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = WijhaTheme.colors.nightSurface,
            contentColor = WijhaTheme.colors.textPrimary,
            disabledContainerColor = WijhaTheme.colors.surfaceVariant,
            disabledContentColor = WijhaTheme.colors.textSecondary,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(BUTTON_HEIGHT),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

/** Outlined action, used when two choices sit side by side. */
@Composable
fun OutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leading: Painter? = null,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = ActionShape,
        border = BorderStroke(1.5.dp, WijhaTheme.colors.divider),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = WijhaTheme.colors.textPrimary,
        ),
        modifier = modifier.height(OUTLINE_HEIGHT),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(WijhaSpacing.XS.dp),
        ) {
            leading?.let { painter ->
                Icon(
                    painter = painter,
                    contentDescription = null,
                    tint = WijhaTheme.colors.textPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(text = text, style = MaterialTheme.typography.labelLarge)
        }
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

/** Compact pill action used in the top bar and list rows. */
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

/** Round icon button; [onSurface] gives it the raised background used in headers. */
@Composable
fun WijhaIconButton(
    painter: Painter,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSurface: Boolean = false,
    tint: androidx.compose.ui.graphics.Color = WijhaTheme.colors.textPrimary,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier,
    ) {
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            tint = tint,
            modifier = if (onSurface) {
                Modifier
                    .size(40.dp)
                    .padding(WijhaSpacing.XS.dp)
            } else {
                Modifier.size(24.dp)
            },
        )
    }
}

/** Inline centred icon and text, mirrored automatically in right-to-left layouts. */
@Composable
fun WijhaIconText(
    painter: Painter?,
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
        painter?.let {
            Icon(
                painter = it,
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

/** Large square action used in pairs at the bottom of a details screen. */
@Composable
fun ActionTile(
    painter: Painter,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dangerous: Boolean = false,
) {
    val color = if (dangerous) WijhaTheme.colors.danger else WijhaTheme.colors.textPrimary
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(WijhaShapes.CARD.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = WijhaTheme.colors.surface,
            contentColor = color,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        modifier = modifier.height(96.dp),
    ) {
        androidx.compose.foundation.layout.Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(WijhaSpacing.XS.dp),
        ) {
            Icon(
                painter = painter,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(26.dp),
            )
            Text(text = label, style = MaterialTheme.typography.titleSmall, color = color)
        }
    }
}

private val BUTTON_HEIGHT = 56.dp
private val OUTLINE_HEIGHT = 56.dp

/** Round gold button floating over a list. */
@Composable
fun FabButton(
    painter: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        shape = CircleShape,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = WijhaTheme.colors.accent,
            contentColor = WijhaTheme.colors.onAccent,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        modifier = modifier.size(62.dp),
    ) {
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            tint = WijhaTheme.colors.onAccent,
            modifier = Modifier.size(28.dp),
        )
    }
}
