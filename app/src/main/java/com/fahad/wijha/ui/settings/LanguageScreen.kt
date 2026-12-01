package com.fahad.wijha.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fahad.wijha.R
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.core.settings.LanguageSetting
import com.fahad.wijha.ui.components.WijhaCard
import com.fahad.wijha.ui.components.WijhaTopBar
import com.fahad.wijha.ui.theme.WijhaTheme
import androidx.compose.ui.unit.dp

@Composable
fun LanguageScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    viewModel: LanguageViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding(),
    ) {
        WijhaTopBar(title = stringResource(R.string.language_title), onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(WijhaSpacing.M.dp),
        ) {
            WijhaCard {
                LanguageSetting.entries.forEachIndexed { index, option ->
                    ChoiceRow(
                        label = languageLabel(option),
                        selected = settings.language == option,
                        onSelect = { viewModel.select(option) },
                    )
                    if (index != LanguageSetting.entries.lastIndex) {
                        HorizontalDivider(color = WijhaTheme.colors.divider)
                    }
                }
            }
        }
    }
}
