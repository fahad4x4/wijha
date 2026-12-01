package com.fahad.wijha.core.design

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

private const val CHANNEL_MAX = 255.0
private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8
private const val LOW_BYTE_MASK = 0xFF
private const val LINEAR_THRESHOLD = 0.03928
private const val LINEAR_DIVISOR = 12.92
private const val GAMMA_OFFSET = 0.055
private const val GAMMA_SCALE = 1.055
private const val GAMMA = 2.4
private const val RED_WEIGHT = 0.2126
private const val GREEN_WEIGHT = 0.7152
private const val BLUE_WEIGHT = 0.0722
private const val LUMINANCE_OFFSET = 0.05

/** WCAG relative luminance of an 0xAARRGGBB colour, alpha ignored. */
fun relativeLuminance(color: Long): Double {
    val red = channel(color, RED_SHIFT)
    val green = channel(color, GREEN_SHIFT)
    val blue = channel(color, 0)
    return RED_WEIGHT * red + GREEN_WEIGHT * green + BLUE_WEIGHT * blue
}

/** WCAG contrast ratio between two colours, always 1.0 or greater. */
fun contrastRatio(first: Long, second: Long): Double {
    val firstLuminance = relativeLuminance(first)
    val secondLuminance = relativeLuminance(second)
    val lighter = max(firstLuminance, secondLuminance)
    val darker = min(firstLuminance, secondLuminance)
    return (lighter + LUMINANCE_OFFSET) / (darker + LUMINANCE_OFFSET)
}

/** Minimum ratio WCAG AA asks for normal text. */
const val MIN_TEXT_CONTRAST_RATIO: Double = 4.5

fun meetsTextContrast(first: Long, second: Long): Boolean =
    contrastRatio(first, second) >= MIN_TEXT_CONTRAST_RATIO

private fun channel(color: Long, shift: Int): Double {
    val value = ((color shr shift) and LOW_BYTE_MASK.toLong()).toDouble() / CHANNEL_MAX
    return if (value <= LINEAR_THRESHOLD) {
        value / LINEAR_DIVISOR
    } else {
        ((value + GAMMA_OFFSET) / GAMMA_SCALE).pow(GAMMA)
    }
}
