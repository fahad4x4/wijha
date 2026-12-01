package com.fahad.wijha.core.design

/**
 * One palette expressed as 0xAARRGGBB values, so it can be tested without Android and converted
 * to a Compose color in the theme layer.
 */
data class Palette(
    val background: Long,
    val surface: Long,
    val surfaceVariant: Long,
    val primary: Long,
    val onPrimary: Long,
    val accent: Long,
    val textPrimary: Long,
    val textSecondary: Long,
    val ringTrack: Long,
    val divider: Long,
    val nightSurface: Long,
)

object WijhaPalettes {

    val Light = Palette(
        background = 0xFFF5F0E8,
        surface = 0xFFF2E4C4,
        surfaceVariant = 0xFFEBDDBF,
        primary = 0xFF7A5628,
        onPrimary = 0xFFFFFFFF,
        accent = 0xFFA33B2F,
        textPrimary = 0xFF3B2A16,
        textSecondary = 0xFF8A7A66,
        ringTrack = 0xFFC8BBA8,
        divider = 0xFFE3D6BE,
        nightSurface = 0xFFE7DCC6,
    )

    val Dark = Palette(
        background = 0xFF1E1812,
        surface = 0xFF2C2419,
        surfaceVariant = 0xFF3A2F21,
        primary = 0xFFD9A86A,
        onPrimary = 0xFF1E1812,
        accent = 0xFFD2644F,
        textPrimary = 0xFFF3E9D8,
        textSecondary = 0xFFB9A88E,
        ringTrack = 0xFF5A4C3A,
        divider = 0xFF4A3D2C,
        nightSurface = 0xFF3A2F21,
    )

    /** Every role name, used by tests to prove both palettes define the whole set. */
    val roleNames: List<String> = listOf(
        "background",
        "surface",
        "surfaceVariant",
        "primary",
        "onPrimary",
        "accent",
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
        "textPrimary" to palette.textPrimary,
        "textSecondary" to palette.textSecondary,
        "ringTrack" to palette.ringTrack,
        "divider" to palette.divider,
        "nightSurface" to palette.nightSurface,
    )
}
