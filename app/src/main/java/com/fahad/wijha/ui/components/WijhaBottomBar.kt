package com.fahad.wijha.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.fahad.wijha.R
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.ui.theme.WijhaTheme

/** The three places the app can be: where you are going, what you saved, and how it behaves. */
enum class WijhaTab {
    NAVIGATION,
    LOCATIONS,
    SETTINGS,
}

@Composable
fun WijhaBottomBar(
    selected: WijhaTab,
    onSelect: (WijhaTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(color = WijhaTheme.colors.divider)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(WijhaTheme.colors.surface)
                .navigationBarsPadding()
                .height(BAR_HEIGHT),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomBarItem(
                tab = WijhaTab.NAVIGATION,
                label = stringResource(R.string.tab_navigation),
                icon = painterResource(R.drawable.ic_nav_needle),
                selected = selected,
                onSelect = onSelect,
                modifier = Modifier.weight(1f),
            )
            BottomBarItem(
                tab = WijhaTab.LOCATIONS,
                label = stringResource(R.string.tab_locations),
                icon = painterResource(R.drawable.ic_bookmark),
                selected = selected,
                onSelect = onSelect,
                modifier = Modifier.weight(1f),
            )
            BottomBarItem(
                tab = WijhaTab.SETTINGS,
                label = stringResource(R.string.tab_settings),
                icon = painterResource(R.drawable.ic_gear),
                selected = selected,
                onSelect = onSelect,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BottomBarItem(
    tab: WijhaTab,
    label: String,
    icon: Painter,
    selected: WijhaTab,
    onSelect: (WijhaTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSelected = tab == selected
    val color = if (isSelected) WijhaTheme.colors.primary else WijhaTheme.colors.textSecondary
    Column(
        modifier = modifier
            .clickable(role = Role.Tab) { onSelect(tab) }
            .padding(vertical = WijhaSpacing.XS.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(WijhaSpacing.XXS.dp),
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
        )
    }
}

private val BAR_HEIGHT = 68.dp
