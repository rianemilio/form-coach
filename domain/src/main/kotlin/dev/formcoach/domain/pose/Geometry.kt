package dev.formcoach.domain.pose

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot

/** A body landmark in normalized image coordinates (0..1). */
data class Point(val x: Float, val y: Float)

/** Interior angle at [vertex] formed by [a]-[vertex]-[b], in degrees (0..180). */
fun angleDegrees(a: Point, vertex: Point, b: Point): Float {
    val first = atan2(a.y - vertex.y, a.x - vertex.x)
    val second = atan2(b.y - vertex.y, b.x - vertex.x)
    val degrees = abs(Math.toDegrees((first - second).toDouble())).toFloat()
    return if (degrees > 180f) 360f - degrees else degrees
}

fun distance(a: Point, b: Point): Float = hypot(a.x - b.x, a.y - b.y)

fun midpoint(a: Point, b: Point): Point = Point((a.x + b.x) / 2, (a.y + b.y) / 2)
