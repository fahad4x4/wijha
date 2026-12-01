package com.fahad.wijha.ui.locations

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fahad.wijha.R
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.core.design.categoryColorFor
import com.fahad.wijha.core.design.WijhaPalettes
import com.fahad.wijha.ui.components.CategoryTag
import com.fahad.wijha.ui.components.PrimaryButton
import com.fahad.wijha.ui.components.SecondaryButton
import com.fahad.wijha.ui.components.WijhaCard
import com.fahad.wijha.ui.components.WijhaTextButton
import com.fahad.wijha.ui.components.WijhaTopBar
import com.fahad.wijha.ui.format.leftToRight
import com.fahad.wijha.ui.locations.form.DeleteLocationDialog
import com.fahad.wijha.ui.theme.WijhaTheme
import com.fahad.wijha.ui.theme.categoryColorForTheme

@Composable
fun LocationDetailsScreen(
    state: LocationDetailsUiState,
    onRouteHere: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    onCancelDelete: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    isNightMode: Boolean = false,
) {
    val location = state.location

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding(),
    ) {
        WijhaTopBar(
            title = stringResource(R.string.location_details_title),
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(WijhaSpacing.M.dp),
            verticalArrangement = Arrangement.spacedBy(WijhaSpacing.S.dp),
        ) {
            if (location == null) {
                if (!state.isLoading) {
                    WijhaCard {
                        Text(
                            text = stringResource(R.string.location_details_missing),
                            style = MaterialTheme.typography.bodyLarge,
                            color = WijhaTheme.colors.textSecondary,
                        )
                    }
                }
            } else {
                WijhaCard {
                    Text(
                        text = location.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = WijhaTheme.colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(WijhaSpacing.XXS.dp))
                    CategoryTag(
                        text = location.type,
                        color = categoryColorForTheme(location.type, isNightMode),
                    )
                }

                WijhaCard {
                    Text(
                        text = stringResource(R.string.location_details_coordinates),
                        style = MaterialTheme.typography.labelMedium,
                        color = WijhaTheme.colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(WijhaSpacing.XXS.dp))
                    Text(
                        text = stringResource(
                            R.string.locations_coordinates,
                            leftToRight(location.latitude.toString()),
                            leftToRight(location.longitude.toString()),
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = WijhaTheme.colors.textPrimary,
                    )
                }

                Spacer(modifier = Modifier.height(WijhaSpacing.XS.dp))
                PrimaryButton(
                    text = stringResource(R.string.location_details_route_here),
                    onClick = onRouteHere,
                )
                SecondaryButton(
                    text = stringResource(R.string.location_details_edit),
                    onClick = onEdit,
                )
                WijhaTextButton(
                    text = stringResource(R.string.location_details_delete),
                    onClick = onDelete,
                    accent = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    state.deleteCandidateName?.let { name ->
        DeleteLocationDialog(
            locationName = name,
            onConfirm = onConfirmDelete,
            onDismiss = onCancelDelete,
        )
    }
}
