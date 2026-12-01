package com.fahad.wijha.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.fahad.wijha.core.design.WijhaPalettes
import com.fahad.wijha.core.design.WijhaShapes

private fun wijhaShapes(): Shapes = Shapes(
    extraSmall = RoundedCornerShape(WijhaShapes.SMALL.dp),
    small = RoundedCornerShape(WijhaShapes.SMALL.dp),
    medium = RoundedCornerShape(WijhaShapes.MEDIUM.dp),
    large = RoundedCornerShape(WijhaShapes.CARD.dp),
    extraLarge = RoundedCornerShape(WijhaShapes.CARD.dp),
)

@Composable
fun WijhaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = (if (darkTheme) WijhaPalettes.Dark else WijhaPalettes.Light).toWijhaColors()

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            secondary = colors.accent,
            onSecondary = colors.onPrimary,
            background = colors.background,
            onBackground = colors.textPrimary,
            surface = colors.surface,
            onSurface = colors.textPrimary,
            surfaceVariant = colors.surfaceVariant,
            onSurfaceVariant = colors.textSecondary,
            outline = colors.divider,
            outlineVariant = colors.divider,
            error = colors.accent,
            onError = Color.White,
            surfaceContainer = colors.surface,
        )
    } else {
        lightColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            secondary = colors.accent,
            onSecondary = Color.White,
            background = colors.background,
            onBackground = colors.textPrimary,
            surface = colors.surface,
            onSurface = colors.textPrimary,
            surfaceVariant = colors.surfaceVariant,
            onSurfaceVariant = colors.textSecondary,
            outline = colors.divider,
            outlineVariant = colors.divider,
            error = colors.accent,
            onError = Color.White,
            surfaceContainer = colors.surface,
        )
    }

    CompositionLocalProvider(
        LocalWijhaColors provides colors,
        LocalWijhaDimens provides WijhaDimens(),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = wijhaTypography(),
            shapes = wijhaShapes(),
            content = content,
        )
    }
}

/** Token access from any composable: `WijhaTheme.colors.accent`. */
object WijhaTheme {
    val colors: WijhaColors
        @Composable get() = LocalWijhaColors.current

    val dimens: WijhaDimens
        @Composable get() = LocalWijhaDimens.current
}
