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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fahad.wijha.R
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.ui.components.PrimaryButton
import com.fahad.wijha.ui.components.WijhaCard
import com.fahad.wijha.ui.components.WijhaTopBar
import com.fahad.wijha.ui.theme.WijhaTheme

@Composable
fun BatteryScreen(
    onOpenBatterySettings: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    viewModel: BatteryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

    BatteryContent(
        state = state,
        onOpenBatterySettings = onOpenBatterySettings,
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun BatteryContent(
    state: BatteryUiState,
    onOpenBatterySettings: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding(),
    ) {
        WijhaTopBar(title = stringResource(R.string.settings_battery), onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(WijhaSpacing.M.dp),
        ) {
            WijhaCard {
                Text(
                    text = stringResource(R.string.battery_explanation),
                    style = MaterialTheme.typography.bodyMedium,
                    color = WijhaTheme.colors.textPrimary,
                )
                if (state.hasLoaded) {
                    Text(
                        text = stringResource(
                            if (state.isExempt) R.string.battery_status_exempt
                            else R.string.battery_status_optimized,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (state.isExempt) WijhaTheme.colors.primary else WijhaTheme.colors.accent,
                    )
                }
            }
            Spacer(modifier = Modifier.height(WijhaSpacing.S.dp))
            PrimaryButton(
                text = stringResource(R.string.battery_open_settings),
                onClick = onOpenBatterySettings,
            )
            Spacer(modifier = Modifier.height(WijhaSpacing.M.dp))
        }
    }
}
