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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fahad.wijha.R
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.ui.components.WijhaCard
import com.fahad.wijha.ui.components.WijhaTopBar
import com.fahad.wijha.ui.theme.WijhaTheme

@Composable
fun AboutScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    viewModel: AboutViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    AboutContent(uiState = state, onBack = onBack, modifier = modifier)
}

@Composable
fun AboutContent(
    uiState: AboutUiState,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding(),
    ) {
        WijhaTopBar(title = stringResource(R.string.settings_about), onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(WijhaSpacing.M.dp),
        ) {
            WijhaCard {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = WijhaTheme.colors.textPrimary,
                )
                Text(
                    text = stringResource(R.string.about_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = WijhaTheme.colors.textPrimary,
                )
                uiState.appInfo?.let { info ->
                    Text(
                        text = stringResource(
                            R.string.about_version,
                            info.versionName,
                            info.versionCode.toString(),
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = WijhaTheme.colors.textSecondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(WijhaSpacing.S.dp))
            JsonFileInstructions()
            Spacer(modifier = Modifier.height(WijhaSpacing.M.dp))
        }
    }
}

@Composable
private fun JsonFileInstructions() {
    WijhaCard {
        Text(
            text = stringResource(R.string.about_json_title),
            style = MaterialTheme.typography.titleMedium,
            color = WijhaTheme.colors.textPrimary,
        )
        listOf(
            R.string.about_json_point_shape,
            R.string.about_json_point_fields,
            R.string.about_json_point_range,
            R.string.about_json_point_digits,
        ).forEach { point ->
            Text(
                text = stringResource(R.string.about_json_point, stringResource(point)),
                style = MaterialTheme.typography.bodySmall,
                color = WijhaTheme.colors.textSecondary,
            )
        }

        Spacer(modifier = Modifier.height(WijhaSpacing.XS.dp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Surface(
                color = WijhaTheme.colors.surfaceVariant,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.about_json_example),
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.Start,
                    color = WijhaTheme.colors.textPrimary,
                    modifier = Modifier.padding(WijhaSpacing.S.dp),
                )
            }
        }
    }
}
