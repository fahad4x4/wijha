package com.fahad.wijha.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fahad.wijha.core.design.Palette
import com.fahad.wijha.core.design.WijhaPalettes
import com.fahad.wijha.core.design.categoryColorFor
import com.fahad.wijha.core.design.WijhaSpacing

/** Compose colours for one palette. This is the only place raw palette values become colours. */
@Immutable
data class WijhaColors(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val primary: Color,
    val onPrimary: Color,
    val accent: Color,
    val onAccent: Color,
    val danger: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val ringTrack: Color,
    val divider: Color,
    val nightSurface: Color,
)

fun Palette.toWijhaColors(): WijhaColors = WijhaColors(
    background = Color(background),
    surface = Color(surface),
    surfaceVariant = Color(surfaceVariant),
    primary = Color(primary),
    onPrimary = Color(onPrimary),
    accent = Color(accent),
    onAccent = Color(onAccent),
    danger = Color(danger),
    textPrimary = Color(textPrimary),
    textSecondary = Color(textSecondary),
    ringTrack = Color(ringTrack),
    divider = Color(divider),
    nightSurface = Color(nightSurface),
)

/** Spacing tokens in dp, the only spacing values used by the UI. */
@Immutable
data class WijhaDimens(
    val xxs: Dp = WijhaSpacing.XXS.dp,
    val xs: Dp = WijhaSpacing.XS.dp,
    val s: Dp = WijhaSpacing.S.dp,
    val m: Dp = WijhaSpacing.M.dp,
    val l: Dp = WijhaSpacing.L.dp,
    val xl: Dp = WijhaSpacing.XL.dp,
)

/** Category tag colour for a saved type, resolved against the active palette. */
fun categoryColorForTheme(type: String, isDark: Boolean): Color {
    val palette = if (isDark) WijhaPalettes.Dark else WijhaPalettes.Light
    return Color(categoryColorFor(type, palette))
}

val LocalWijhaColors = staticCompositionLocalOf { com.fahad.wijha.core.design.WijhaPalettes.Light.toWijhaColors() }

val LocalWijhaDimens = staticCompositionLocalOf { WijhaDimens() }
