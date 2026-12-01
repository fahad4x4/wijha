package com.fahad.wijha.ui.settings

import androidx.compose.foundation.clickable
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

@Composable
fun SettingsScreen(
    onOpenLanguage: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenImport: () -> Unit,
    onOpenExport: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenBattery: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(16.dp),
        )
        HorizontalDivider()

        SettingsEntry(stringResource(R.string.settings_language), onOpenLanguage)
        SettingsEntry(stringResource(R.string.settings_theme), onOpenTheme)
        SettingsEntry(stringResource(R.string.settings_import), onOpenImport)
        SettingsEntry(stringResource(R.string.settings_export), onOpenExport)
        SettingsEntry(stringResource(R.string.settings_permissions), onOpenPermissions)
        SettingsEntry(stringResource(R.string.settings_battery), onOpenBattery)
        SettingsEntry(stringResource(R.string.settings_about), onOpenAbout)
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SettingsEntry(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 18.dp),
    )
    HorizontalDivider()
}
