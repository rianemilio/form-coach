package dev.formcoach.domain.view

import dev.formcoach.domain.frontal
import dev.formcoach.domain.pose.Point
import dev.formcoach.domain.pose.Side
import dev.formcoach.domain.profile
import kotlin.test.Test
import kotlin.test.assertEquals

class ViewDetectorTest {
    private val standingProfile = profile(
        Side.LEFT,
        mapOf(Side::shoulder to Point(0.5f, 0.3f), Side::hip to Point(0.5f, 0.6f)),
    )

    private fun standingFront(halfShoulder: Float) = frontal(
        0.5f,
        mapOf(Side::shoulder to (halfShoulder to 0.3f), Side::hip to (0.08f to 0.6f)),
    )

    @Test
    fun overlappingShouldersMeanSideView() {
        assertEquals(CameraView.SIDE, ViewDetector().detect(standingProfile))
    }

    @Test
    fun wideShouldersMeanFrontView() {
        assertEquals(CameraView.FRONT, ViewDetector().detect(standingFront(halfShoulder = 0.12f)))
    }

    @Test
    fun diagonalKeepsPreviousView() {
        val detector = ViewDetector()
        detector.detect(standingProfile)
        // 0.14 / 0.3 = 0.47, between the side and front thresholds.
        assertEquals(CameraView.SIDE, detector.detect(standingFront(halfShoulder = 0.07f)))
    }

    @Test
    fun missingTorsoIsUnknown() {
        val legsOnly = profile(Side.LEFT, mapOf(Side::knee to Point(0.5f, 0.7f)))
        assertEquals(CameraView.UNKNOWN, ViewDetector().detect(legsOnly))
    }
}
