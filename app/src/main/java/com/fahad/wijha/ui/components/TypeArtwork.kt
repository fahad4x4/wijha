package com.fahad.wijha.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fahad.wijha.core.design.WijhaArtColors
import com.fahad.wijha.core.design.categoryColor

/**
 * A small desert scene used in place of a photo for a saved place. It is drawn, not stored, so a
 * location needs no image field: the tint comes from its type, and the drawing is the same in both
 * palettes.
 */
@Composable
fun TypeArtwork(
    type: String,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 58.dp,
) {
    val tint = Color(
        categoryColor(
            category = com.fahad.wijha.core.design.categoryFor(type),
            palette = if (isDark) com.fahad.wijha.core.design.WijhaPalettes.Dark
            else com.fahad.wijha.core.design.WijhaPalettes.Light,
        ),
    )
    Canvas(modifier = modifier.size(size)) {
        drawDesert(tint = tint)
    }
}

private fun DrawScope.drawDesert(tint: Color) {
    val width = size.width
    val height = size.height

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(WijhaArtColors.SKY_TOP), Color(WijhaArtColors.SKY_BOTTOM)),
        ),
    )

    drawCircle(
        color = Color(WijhaArtColors.SUN),
        radius = width * 0.11f,
        center = Offset(x = width * 0.76f, y = height * 0.26f),
    )

    val mesa = Path().apply {
        moveTo(width * 0.10f, height * 0.66f)
        quadraticTo(width * 0.20f, height * 0.34f, width * 0.34f, height * 0.66f)
        close()
    }
    drawPath(path = mesa, color = Color(WijhaArtColors.MESA))

    val farDune = Path().apply {
        moveTo(-width * 0.05f, height * 0.70f)
        quadraticTo(width * 0.26f, height * 0.52f, width * 0.45f, height * 0.68f)
        quadraticTo(width * 0.66f, height * 0.82f, width * 0.84f, height * 0.62f)
        lineTo(width * 1.08f, height * 0.62f)
        lineTo(width * 1.08f, height * 1.08f)
        lineTo(-width * 0.05f, height * 1.08f)
        close()
    }
    drawPath(path = farDune, color = Color(WijhaArtColors.FAR_DUNE))

    val nearDune = Path().apply {
        moveTo(-width * 0.05f, height * 0.80f)
        quadraticTo(width * 0.26f, height * 0.66f, width * 0.54f, height * 0.80f)
        quadraticTo(width * 0.80f, height * 0.94f, width * 1.08f, height * 0.76f)
        lineTo(width * 1.08f, height * 1.08f)
        lineTo(-width * 0.05f, height * 1.08f)
        close()
    }
    drawPath(path = nearDune, color = Color(WijhaArtColors.NEAR_DUNE))

    // A quiet mark of the place type: a tinted ridge on the nearest dune.
    drawOval(
        color = tint.copy(alpha = 0.55f),
        topLeft = Offset(width * 0.12f, height * 0.88f),
        size = Size(width * 0.26f, height * 0.10f),
    )
}
