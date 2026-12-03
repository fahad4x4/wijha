package com.fahad.wijha.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fahad.wijha.R
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.ui.theme.WijhaTheme

/**
 * One saved place in a compact row: a drawn view of the place, its name, its type and the way in.
 * The row is dense on purpose, so a list of twenty places stays readable.
 */
@Composable
fun LocationRow(
    name: String,
    type: String,
    typeColor: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = WijhaSpacing.XS.dp, vertical = WijhaSpacing.XS.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(WijhaSpacing.S.dp),
    ) {
        TypeArtwork(
            type = type,
            isDark = isDark,
            size = 56.dp,
            modifier = Modifier.clip(RoundedCornerShape(14.dp)),
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                color = WijhaTheme.colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(WijhaSpacing.XXS.dp),
            ) {
                ColorDot(color = typeColor, size = 8)
                Text(
                    text = type,
                    style = MaterialTheme.typography.bodySmall,
                    color = WijhaTheme.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Icon(
            painter = painterResource(R.drawable.ic_chevron),
            contentDescription = null,
            tint = WijhaTheme.colors.textSecondary,
            modifier = Modifier.size(18.dp),
        )
    }
}
