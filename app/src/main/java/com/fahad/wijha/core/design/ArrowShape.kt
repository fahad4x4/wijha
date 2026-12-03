package com.fahad.wijha.core.design

import kotlin.math.hypot

/** A point in a shape's own coordinate space. */
data class ShapePoint(val x: Float, val y: Float)

/**
 * The Wijha needle, authored in a 200 x 200 space and drawn as four layers: body outline, shaded face,
 * lit face and centre pivot. The pivot is the rotation point, so the needle turns about its own
 * base exactly like a compass needle.
 */
object WijhaArrowShape {

    const val DESIGN_SIZE: Float = 200f
    const val STROKE_WIDTH: Float = 5f
    const val PIVOT_RADIUS: Float = 5f
    const val PIVOT_STROKE_WIDTH: Float = 2f

    val pivot: ShapePoint = ShapePoint(x = 100f, y = 127f)

    val body: List<ShapePoint> = listOf(
        ShapePoint(x = 100f, y = 10f),
        ShapePoint(x = 151f, y = 150f),
        ShapePoint(x = 100f, y = 127f),
        ShapePoint(x = 49f, y = 150f),
    )

    val shadedFace: List<ShapePoint> = listOf(
        ShapePoint(x = 100f, y = 10f),
        ShapePoint(x = 100f, y = 127f),
        ShapePoint(x = 49f, y = 150f),
    )

    val litFace: List<ShapePoint> = listOf(
        ShapePoint(x = 100f, y = 10f),
        ShapePoint(x = 151f, y = 150f),
        ShapePoint(x = 100f, y = 127f),
    )

    /** Largest distance from the pivot, used to fit the needle inside the ring. */
    val designRadius: Float = body.maxOf { vertex ->
        hypot(vertex.x - pivot.x, vertex.y - pivot.y)
    }

    /** The tip sits straight above the pivot, so no rotation offset is needed. */
    val tipBearingDegrees: Float = 0f

    /** Canvas rotation that puts the tip on [bearingDegrees], clockwise from north. */
    fun rotationForBearing(bearingDegrees: Float): Float = bearingDegrees - tipBearingDegrees

    /** Moves a layer so the pivot is the origin and the farthest vertex sits at [radius]. */
    fun scale(points: List<ShapePoint>, radius: Float): List<ShapePoint> {
        val factor = radius / designRadius
        return points.map { point ->
            ShapePoint(
                x = (point.x - pivot.x) * factor,
                y = (point.y - pivot.y) * factor,
            )
        }
    }

    fun strokeWidthForRadius(radius: Float): Float = STROKE_WIDTH * (radius / designRadius)

    fun pivotRadiusForRadius(radius: Float): Float = PIVOT_RADIUS * (radius / designRadius)

    fun pivotStrokeWidthForRadius(radius: Float): Float =
        PIVOT_STROKE_WIDTH * (radius / designRadius)
}
