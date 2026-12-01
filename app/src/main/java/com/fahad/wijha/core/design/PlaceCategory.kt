package com.fahad.wijha.core.design

/** Coarse grouping of the free-form types the user types, used only to colour small tags. */
enum class PlaceCategory { WELL, CAMP, FARM, OTHER }

private val WELL_WORDS = setOf("بير", "بئر", "well", "water")
private val CAMP_WORDS = setOf("تخييم", "خيمة", "مخيم", "camp", "tent")
private val FARM_WORDS = setOf("مزرعة", "دهنة", "farm", "ranch")

/**
 * Map a saved type to a category. Anything the app does not recognise stays [PlaceCategory.OTHER],
 * so a type the user invented never gets a colour of its own.
 */
fun categoryFor(type: String): PlaceCategory {
    val normalized = type.trim().lowercase()
    if (normalized.isEmpty()) return PlaceCategory.OTHER
    return when {
        normalized in WELL_WORDS -> PlaceCategory.WELL
        normalized in CAMP_WORDS -> PlaceCategory.CAMP
        normalized in FARM_WORDS -> PlaceCategory.FARM
        else -> PlaceCategory.OTHER
    }
}

/** Colour for a category; unknown types fall back to the secondary text colour. */
fun categoryColor(category: PlaceCategory, palette: Palette): Long = when (category) {
    PlaceCategory.WELL -> 0xFF6E8B8A
    PlaceCategory.CAMP -> 0xFFA36B3E
    PlaceCategory.FARM -> 0xFF7D8F4E
    PlaceCategory.OTHER -> palette.textSecondary
}

fun categoryColorFor(type: String, palette: Palette): Long =
    categoryColor(categoryFor(type), palette)
