package com.fahad.wijha.ui.quickSave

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fahad.wijha.R
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.ui.components.CategoryTag
import com.fahad.wijha.ui.components.PrimaryButton
import com.fahad.wijha.ui.components.SecondaryButton
import com.fahad.wijha.ui.components.WijhaCard
import com.fahad.wijha.ui.components.WijhaTextButton
import com.fahad.wijha.ui.components.WijhaTopBar
import com.fahad.wijha.ui.format.leftToRight
import com.fahad.wijha.ui.theme.WijhaTheme
import com.fahad.wijha.ui.theme.categoryColorForTheme
import kotlin.math.roundToInt

@Composable
fun QuickSaveScreen(
    state: QuickSaveUiState,
    onOpenEdit: (Long) -> Unit,
    onOpenExisting: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    isNightMode: Boolean = false,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding(),
    ) {
        WijhaTopBar(
            title = stringResource(R.string.arrow_quick_save),
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(WijhaSpacing.M.dp),
        ) {
            when (val status = state.status) {
                QuickSaveStatus.WaitingForFix, QuickSaveStatus.Saving -> WijhaCard {
                    Text(
                        text = stringResource(R.string.quick_save_saving),
                        style = MaterialTheme.typography.bodyLarge,
                        color = WijhaTheme.colors.textPrimary,
                    )
                }

                is QuickSaveStatus.Saved -> {
                    WijhaCard {
                        Text(
                            text = stringResource(R.string.quick_save_saved, status.location.name),
                            style = MaterialTheme.typography.titleMedium,
                            color = WijhaTheme.colors.textPrimary,
                        )
                        Spacer(modifier = Modifier.height(WijhaSpacing.XXS.dp))
                        CategoryTag(
                            text = status.location.type,
                            color = categoryColorForTheme(status.location.type, isNightMode),
                        )
                        Spacer(modifier = Modifier.height(WijhaSpacing.XXS.dp))
                        Text(
                            text = stringResource(
                                R.string.locations_coordinates,
                                leftToRight(status.location.latitude.toString()),
                                leftToRight(status.location.longitude.toString()),
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = WijhaTheme.colors.textSecondary,
                        )
                        Text(
                            text = stringResource(
                                R.string.arrow_accuracy,
                                status.accuracyMeters.roundToInt(),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = WijhaTheme.colors.textSecondary,
                        )
                    }
                    Spacer(modifier = Modifier.height(WijhaSpacing.S.dp))
                    PrimaryButton(
                        text = stringResource(R.string.quick_save_open_edit),
                        onClick = { status.location.id?.let(onOpenEdit) },
                    )
                }

                QuickSaveStatus.WeakAccuracy -> WijhaCard {
                    Text(
                        text = stringResource(R.string.quick_save_weak_accuracy),
                        style = MaterialTheme.typography.titleMedium,
                        color = WijhaTheme.colors.accent,
                    )
                }

                is QuickSaveStatus.NearbyExists -> {
                    WijhaCard {
                        Text(
                            text = stringResource(R.string.quick_save_nearby, status.location.name),
                            style = MaterialTheme.typography.titleMedium,
                            color = WijhaTheme.colors.accent,
                        )
                    }
                    Spacer(modifier = Modifier.height(WijhaSpacing.S.dp))
                    PrimaryButton(
                        text = stringResource(R.string.quick_save_open_existing),
                        onClick = { status.location.id?.let(onOpenExisting) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(WijhaSpacing.XS.dp))
            SecondaryButton(
                text = stringResource(R.string.back),
                onClick = onBack,
            )
        }
    }
}
