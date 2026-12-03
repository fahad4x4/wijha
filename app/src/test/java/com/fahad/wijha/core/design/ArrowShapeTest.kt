package com.fahad.wijha.core.design

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class ArrowShapeTest {

    @Test
    fun `the needle is authored in a two hundred unit space`() {
        assertEquals(200f, WijhaArrowShape.DESIGN_SIZE, 0f)
        assertEquals(ShapePoint(100f, 127f), WijhaArrowShape.pivot)
    }

    @Test
    fun `every layer keeps its authored vertices`() {
        assertEquals(
            listOf(
                ShapePoint(100f, 10f),
                ShapePoint(151f, 150f),
                ShapePoint(100f, 127f),
                ShapePoint(49f, 150f),
            ),
            WijhaArrowShape.body,
        )
        assertEquals(3, WijhaArrowShape.shadedFace.size)
        assertEquals(ShapePoint(49f, 150f), WijhaArrowShape.shadedFace.last())
        assertEquals(3, WijhaArrowShape.litFace.size)
        assertEquals(ShapePoint(151f, 150f), WijhaArrowShape.litFace[1])
    }

    @Test
    fun `the design radius reaches the tip from the pivot`() {
        assertEquals(117f, WijhaArrowShape.designRadius, 0.01f)
    }

    @Test
    fun `the tip points straight up so no rotation offset is needed`() {
        assertEquals(0f, WijhaArrowShape.tipBearingDegrees, 0f)
        listOf(0f, 90f, 180f, 270f).forEach { bearing ->
            assertEquals(bearing, WijhaArrowShape.rotationForBearing(bearing), 0f)
        }
    }

    @Test
    fun `scaling a layer keeps every vertex inside the radius`() {
        listOf(20f, 48f, 100f, 160f).forEach { radius ->
            val scale = WijhaArrowShape.scale(WijhaArrowShape.body, radius)
            val farthest = scale.maxOf { hypot(it.x, it.y) }
            assertTrue("radius $radius produced $farthest", farthest <= radius + 0.01f)
        }
    }

    @Test
    fun `scaling puts the tip on the radius`() {
        val scaled = WijhaArrowShape.scale(WijhaArrowShape.body, 100f)
        val tip = scaled.first()

        assertEquals(0f, tip.x, 0.001f)
        assertEquals(-100f, tip.y, 0.01f)
    }

    @Test
    fun `a larger radius scales every coordinate up proportionally`() {
        val small = WijhaArrowShape.scale(WijhaArrowShape.body, 50f)
        val large = WijhaArrowShape.scale(WijhaArrowShape.body, 100f)

        small.indices.forEach { index ->
            assertEquals(small[index].x * 2f, large[index].x, 0.001f)
            assertEquals(small[index].y * 2f, large[index].y, 0.001f)
        }
    }

    @Test
    fun `outline and pivot scale with the needle`() {
        assertEquals(
            2f,
            WijhaArrowShape.strokeWidthForRadius(100f) / WijhaArrowShape.strokeWidthForRadius(50f),
            0.001f,
        )
        assertEquals(2f, WijhaArrowShape.pivotRadiusForRadius(100f) / WijhaArrowShape.pivotRadiusForRadius(50f), 0.001f)
        assertEquals(
            2f,
            WijhaArrowShape.pivotStrokeWidthForRadius(100f) /
                WijhaArrowShape.pivotStrokeWidthForRadius(50f),
            0.001f,
        )
    }

    @Test
    fun `a radius of zero collapses the needle`() {
        WijhaArrowShape.scale(WijhaArrowShape.body, 0f).forEach { point ->
            assertEquals(0f, point.x, 0f)
            assertEquals(0f, point.y, 0f)
        }
    }

    @Test
    fun `the needle colours come from their own tokens`() {
        assertEquals(0xFF5C8CC6, WijhaNeedleColors.SHADED_FACE)
        assertEquals(0xFF0F1926, WijhaNeedleColors.OUTLINE)
        assertEquals(0xFFCBE0F5, WijhaNeedleColors.LIT_FACE)
        assertEquals(0xFFD9DDE2, WijhaNeedleColors.BODY)
        assertEquals(0xFF26384A, WijhaNeedleColors.PIVOT_FILL)
        assertEquals(0xFFF1EEE7, WijhaNeedleColors.PIVOT_STROKE)
    }
}
