package com.fahad.wijha.ui.locations

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.fahad.wijha.R
import com.fahad.wijha.core.design.WijhaSpacing
import com.fahad.wijha.ui.components.ActionTile
import com.fahad.wijha.ui.components.CategoryTag
import com.fahad.wijha.ui.components.PrimaryButton
import com.fahad.wijha.ui.components.TypeArtwork
import com.fahad.wijha.ui.components.WijhaCard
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
                .padding(horizontal = WijhaSpacing.M.dp),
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
                TypeArtwork(
                    type = location.type,
                    isDark = isNightMode,
                    size = 196.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                        .clip(RoundedCornerShape(22.dp)),
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(WijhaSpacing.XS.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_flag),
                        contentDescription = null,
                        tint = WijhaTheme.colors.accent,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = location.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = WijhaTheme.colors.textPrimary,
                    )
                }

                CategoryTag(
                    text = location.type,
                    color = categoryColorForTheme(location.type, isNightMode),
                )

                CoordinatesCard(
                    latitude = location.latitude,
                    longitude = location.longitude,
                )

                Spacer(modifier = Modifier.height(WijhaSpacing.XXS.dp))

                PrimaryButton(
                    text = stringResource(R.string.location_details_route_here),
                    onClick = onRouteHere,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(WijhaSpacing.S.dp)) {
                    ActionTile(
                        painter = painterResource(R.drawable.ic_trash),
                        label = stringResource(R.string.action_delete),
                        onClick = onDelete,
                        dangerous = true,
                        modifier = Modifier.weight(1f),
                    )
                    ActionTile(
                        painter = painterResource(R.drawable.ic_edit),
                        label = stringResource(R.string.action_edit),
                        onClick = onEdit,
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(WijhaSpacing.S.dp))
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

@Composable
private fun CoordinatesCard(latitude: Double, longitude: Double) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    val coordinates = stringResource(
        R.string.locations_coordinates,
        leftToRight(latitude.toString()),
        leftToRight(longitude.toString()),
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(WijhaSpacing.S.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(WijhaTheme.colors.surface)
            .padding(start = WijhaSpacing.M.dp, end = WijhaSpacing.XS.dp, top = WijhaSpacing.XS.dp, bottom = WijhaSpacing.XS.dp),
    ) {
        IconButton(
            onClick = {
                clipboard.setText(AnnotatedString(coordinates))
                copied = true
            },
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_copy),
                contentDescription = stringResource(R.string.location_details_copy_hint),
                tint = WijhaTheme.colors.textSecondary,
                modifier = Modifier.size(20.dp),
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = coordinates,
                style = MaterialTheme.typography.titleMedium,
                color = WijhaTheme.colors.textPrimary,
            )
            Text(
                text = if (copied) {
                    stringResource(R.string.location_details_copied)
                } else {
                    stringResource(R.string.location_coordinates_label)
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (copied) WijhaTheme.colors.primary else WijhaTheme.colors.textSecondary,
            )
        }
    }
}
