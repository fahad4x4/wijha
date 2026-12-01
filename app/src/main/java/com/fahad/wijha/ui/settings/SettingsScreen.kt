package com.fahad.wijha.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fahad.wijha.R
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.ui.components.ActionRow
import com.fahad.wijha.ui.components.Chevron
import com.fahad.wijha.ui.components.ListRow
import com.fahad.wijha.ui.components.WijhaCard
import com.fahad.wijha.ui.components.WijhaTopBar
import com.fahad.wijha.ui.theme.WijhaTheme

@Composable
fun SettingsScreen(
    onOpenLanguage: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenImport: () -> Unit,
    onOpenExport: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenBattery: () -> Unit,
    onOpenAbout: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                .padding(WijhaSpacing.M.dp),
        ) {
            WijhaCard {
                SettingsRow(stringResource(R.string.settings_language), onOpenLanguage)
                RowDivider()
                SettingsRow(stringResource(R.string.settings_theme), onOpenTheme)
                RowDivider()
                SettingsRow(stringResource(R.string.settings_import), onOpenImport)
                RowDivider()
                SettingsRow(stringResource(R.string.settings_export), onOpenExport)
                RowDivider()
                SettingsRow(stringResource(R.string.settings_permissions), onOpenPermissions)
                RowDivider()
                SettingsRow(stringResource(R.string.settings_about), onOpenAbout)
            }

            Spacer(modifier = Modifier.height(WijhaSpacing.S.dp))
            WijhaCard(onClick = onOpenBattery) {
                ListRow(
                    title = stringResource(R.string.settings_battery),
                    subtitle = stringResource(R.string.settings_battery_subtitle),
                    onClick = onOpenBattery,
                )
            }
            Spacer(modifier = Modifier.height(WijhaSpacing.M.dp))
        }
    }
}

@Composable
private fun SettingsRow(label: String, onClick: () -> Unit) {
    ActionRow(title = label, onClick = onClick, trailing = { Chevron() })
}

@Composable
private fun RowDivider() {
    HorizontalDivider(color = WijhaTheme.colors.divider)
}
