package com.fahad.wijha.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fahad.wijha.R
import com.fahad.wijha.core.settings.ThemeSetting

@Composable
fun ThemeScreen(
    modifier: Modifier = Modifier,
    viewModel: ThemeViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    SettingsScreenFrame(title = stringResource(R.string.theme_title), modifier = modifier) {
        ThemeSetting.entries.forEach { option ->
            ChoiceRow(
                label = themeLabel(option),
                selected = settings.theme == option,
                onSelect = { viewModel.select(option) },
            )
        }
    }
}
