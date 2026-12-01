package com.fahad.wijha.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.fahad.wijha.R

/** IBM Plex Sans Arabic, SIL Open Font License 1.1, see res/raw/ibm_plex_sans_arabic_ofl.txt. */
val WijhaFontFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold),
)

private val ArabicLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private fun style(
    size: Int,
    lineHeight: Int,
    weight: FontWeight = FontWeight.Normal,
): TextStyle = TextStyle(
    fontFamily = WijhaFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    lineHeightStyle = ArabicLineHeight,
)

/**
 * Type scale. Line heights are at least 1.6x the font size so Arabic diacritics are never clipped.
 * Numbers use the bold weight so the distance does not visibly jump while it updates.
 */
fun wijhaTypography(): Typography = Typography(
    displayLarge = style(size = 48, lineHeight = 80, weight = FontWeight.Bold),
    displayMedium = style(size = 40, lineHeight = 68, weight = FontWeight.Bold),
    displaySmall = style(size = 32, lineHeight = 56, weight = FontWeight.Bold),
    headlineLarge = style(size = 28, lineHeight = 48, weight = FontWeight.Bold),
    headlineMedium = style(size = 24, lineHeight = 44, weight = FontWeight.Bold),
    headlineSmall = style(size = 20, lineHeight = 36, weight = FontWeight.Bold),
    titleLarge = style(size = 20, lineHeight = 36, weight = FontWeight.Bold),
    titleMedium = style(size = 18, lineHeight = 32, weight = FontWeight.Bold),
    titleSmall = style(size = 16, lineHeight = 28, weight = FontWeight.Bold),
    bodyLarge = style(size = 16, lineHeight = 30),
    bodyMedium = style(size = 14, lineHeight = 28),
    bodySmall = style(size = 13, lineHeight = 24),
    labelLarge = style(size = 16, lineHeight = 28, weight = FontWeight.Bold),
    labelMedium = style(size = 14, lineHeight = 24, weight = FontWeight.Bold),
    labelSmall = style(size = 12, lineHeight = 22),
)

/** Distance and percentage values, always bold and never letter spaced. */
val NumberTextStyle: TextStyle = style(
    size = 48,
    lineHeight = 80,
    weight = FontWeight.Bold,
)
