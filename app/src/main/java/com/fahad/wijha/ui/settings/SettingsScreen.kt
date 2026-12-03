package com.fahad.wijha.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fahad.wijha.R
import com.fahad.wijha.core.design.WijhaShapes
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.ui.components.WijhaTopBar
import com.fahad.wijha.ui.theme.WijhaTheme

@Composable
fun SettingsScreen(
    onOpenLanguage: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenLocations: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenBattery: () -> Unit,
    onOpenAbout: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AppSettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding(),
    ) {
        WijhaTopBar(
            title = stringResource(R.string.settings_title),
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = WijhaSpacing.M.dp),
            verticalArrangement = Arrangement.spacedBy(WijhaSpacing.XS.dp),
        ) {
            SectionLabel(text = stringResource(R.string.settings_section_display))
            SettingsCard {
                SettingRow(
                    painter = painterResource(R.drawable.ic_moon),
                    label = stringResource(R.string.settings_theme),
                    value = themeLabel(settings.theme),
                    onClick = onOpenTheme,
                )
                RowDivider()
                SettingRow(
                    painter = painterResource(R.drawable.ic_globe),
                    label = stringResource(R.string.settings_language),
                    value = languageLabel(settings.language),
                    onClick = onOpenLanguage,
                )
            }

            SectionLabel(text = stringResource(R.string.settings_section_app))
            SettingsCard {
                SettingRow(
                    painter = painterResource(R.drawable.ic_bookmark),
                    label = stringResource(R.string.settings_manage_locations),
                    value = null,
                    onClick = onOpenLocations,
                )
                RowDivider()
                SettingRow(
                    painter = painterResource(R.drawable.ic_shield),
                    label = stringResource(R.string.settings_permissions),
                    value = null,
                    onClick = onOpenPermissions,
                )
                RowDivider()
                SettingRow(
                    painter = painterResource(R.drawable.ic_play),
                    label = stringResource(R.string.settings_battery),
                    value = stringResource(R.string.settings_battery_subtitle),
                    onClick = onOpenBattery,
                )
            }

            SectionLabel(text = stringResource(R.string.settings_section_about))
            SettingsCard {
                SettingRow(
                    painter = painterResource(R.drawable.ic_info),
                    label = stringResource(R.string.settings_about),
                    value = null,
                    onClick = onOpenAbout,
                )
            }

            Spacer(modifier = Modifier.height(WijhaSpacing.L.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = WijhaTheme.colors.textSecondary,
        modifier = Modifier.padding(start = WijhaSpacing.XS.dp, top = WijhaSpacing.S.dp),
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(WijhaShapes.CARD.dp))
            .background(WijhaTheme.colors.surface),
    ) {
        content()
    }
}

@Composable
private fun SettingRow(
    painter: Painter,
    label: String,
    value: String?,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(WijhaSpacing.S.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = WijhaSpacing.M.dp, vertical = WijhaSpacing.S.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(WijhaTheme.colors.surfaceVariant),
        ) {
            Icon(
                painter = painter,
                contentDescription = null,
                tint = WijhaTheme.colors.textSecondary,
                modifier = Modifier.size(20.dp),
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = WijhaTheme.colors.textPrimary,
            )
            value?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = WijhaTheme.colors.textSecondary,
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

@Composable
private fun RowDivider() {
    HorizontalDivider(
        color = WijhaTheme.colors.divider,
        modifier = Modifier.padding(start = 68.dp),
    )
}
