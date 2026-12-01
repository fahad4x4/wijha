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
import com.fahad.wijha.core.settings.ThemeSetting
import com.fahad.wijha.ui.components.WijhaCard
import com.fahad.wijha.ui.components.WijhaTopBar
import com.fahad.wijha.ui.theme.WijhaTheme
import androidx.compose.ui.unit.dp

@Composable
fun ThemeScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    viewModel: ThemeViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding(),
    ) {
        WijhaTopBar(title = stringResource(R.string.theme_title), onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(WijhaSpacing.M.dp),
        ) {
            WijhaCard {
                ThemeSetting.entries.forEachIndexed { index, option ->
                    ChoiceRow(
                        label = themeLabel(option),
                        selected = settings.theme == option,
                        onSelect = { viewModel.select(option) },
                    )
                    if (index != ThemeSetting.entries.lastIndex) {
                        HorizontalDivider(color = WijhaTheme.colors.divider)
                    }
                }
            }
        }
    }
}
