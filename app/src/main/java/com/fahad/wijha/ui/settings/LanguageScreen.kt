package com.fahad.wijha.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fahad.wijha.R
import com.fahad.wijha.core.settings.LanguageSetting

@Composable
fun LanguageScreen(
    modifier: Modifier = Modifier,
    viewModel: LanguageViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    SettingsScreenFrame(title = stringResource(R.string.language_title), modifier = modifier) {
        LanguageSetting.entries.forEach { option ->
            ChoiceRow(
                label = languageLabel(option),
                selected = settings.language == option,
                onSelect = { viewModel.select(option) },
            )
        }
    }
}
