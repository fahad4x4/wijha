package com.fahad.wijha.core.design

/**
 * One palette expressed as 0xAARRGGBB values, so it can be tested without Android and converted
 * to a Compose color in the theme layer.
 *
 * Roles: [primary] is the action colour (blue), [accent] is the gold container used for the one
 * main action of a screen, [onAccent] is the ink that sits on gold, and [danger] is reserved for
 * destructive actions and errors only.
 */
data class Palette(
    val background: Long,
    val surface: Long,
    val surfaceVariant: Long,
    val primary: Long,
    val onPrimary: Long,
    val accent: Long,
    val onAccent: Long,
    val danger: Long,
    val textPrimary: Long,
    val textSecondary: Long,
    val ringTrack: Long,
    val divider: Long,
    val nightSurface: Long,
)

object WijhaPalettes {

    val Light = Palette(
        background = 0xFFF1ECEA,
        surface = 0xFFFBFAF8,
        surfaceVariant = 0xFFE8E2DC,
        primary = 0xFF35659F,
        onPrimary = 0xFFFFFFFF,
        accent = 0xFFC08E52,
        onAccent = 0xFF14202B,
        danger = 0xFFA93B32,
        textPrimary = 0xFF262F39,
        textSecondary = 0xFF6F6862,
        ringTrack = 0xFFDAD2CA,
        divider = 0xFFE4DEDA,
        nightSurface = 0xFFE8E2DC,
    )

    val Dark = Palette(
        background = 0xFF0F1926,
        surface = 0xFF182436,
        surfaceVariant = 0xFF1F2E45,
        primary = 0xFF6B9ED4,
        onPrimary = 0xFF0F1926,
        accent = 0xFFD9AA63,
        onAccent = 0xFF14202B,
        danger = 0xFFE0766A,
        textPrimary = 0xFFF2EDE6,
        textSecondary = 0xFFA9B6C4,
        ringTrack = 0xFF2C3D52,
        divider = 0xFF24334A,
        nightSurface = 0xFF1F2E45,
    )

    /** Every role name, used by tests to prove both palettes define the whole set. */
    val roleNames: List<String> = listOf(
        "background",
        "surface",
        "surfaceVariant",
        "primary",
        "onPrimary",
        "accent",
        "onAccent",
        "danger",
        "textPrimary",
        "textSecondary",
        "ringTrack",
        "divider",
        "nightSurface",
    )

    fun valuesOf(palette: Palette): Map<String, Long> = mapOf(
        "background" to palette.background,
        "surface" to palette.surface,
        "surfaceVariant" to palette.surfaceVariant,
        "primary" to palette.primary,
        "onPrimary" to palette.onPrimary,
        "accent" to palette.accent,
        "onAccent" to palette.onAccent,
        "danger" to palette.danger,
        "textPrimary" to palette.textPrimary,
        "textSecondary" to palette.textSecondary,
        "ringTrack" to palette.ringTrack,
        "divider" to palette.divider,
        "nightSurface" to palette.nightSurface,
    )
}
