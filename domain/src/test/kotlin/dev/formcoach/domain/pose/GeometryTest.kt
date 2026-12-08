package dev.formcoach.domain.pose

import kotlin.test.Test
import kotlin.test.assertEquals

class GeometryTest {
    @Test
    fun straightLimbIs180Degrees() {
        val angle = angleDegrees(Point(0f, 0f), Point(0.5f, 0f), Point(1f, 0f))
        assertEquals(180f, angle, 0.01f)
    }

    @Test
    fun rightAngleIs90Degrees() {
        val angle = angleDegrees(Point(0f, 0f), Point(0f, 1f), Point(1f, 1f))
        assertEquals(90f, angle, 0.01f)
    }

    @Test
    fun angleIsIndependentOfWinding() {
        val clockwise = angleDegrees(Point(1f, 0f), Point(0f, 0f), Point(-1f, -0.1f))
        val counter = angleDegrees(Point(-1f, -0.1f), Point(0f, 0f), Point(1f, 0f))
        assertEquals(clockwise, counter, 0.01f)
    }
}
