package dev.formcoach.domain.view

import dev.formcoach.domain.pose.BodyPart
import dev.formcoach.domain.pose.PoseFrame
import dev.formcoach.domain.pose.distance
import dev.formcoach.domain.pose.isVisible
import dev.formcoach.domain.pose.midpoint
import dev.formcoach.domain.pose.point

enum class CameraView { SIDE, FRONT, UNKNOWN }

/**
 * Tells whether the camera sees the body in profile or head-on from how
 * wide the shoulders look next to the torso: in profile they overlap,
 * head-on they span most of the torso length. Diagonal angles in between
 * keep the last answer so the view does not flicker.
 */
class ViewDetector {
    private var current = CameraView.UNKNOWN

    fun detect(frame: PoseFrame): CameraView {
        val shoulderSeen = frame.isVisible(BodyPart.LEFT_SHOULDER) || frame.isVisible(BodyPart.RIGHT_SHOULDER)
        val hipSeen = frame.isVisible(BodyPart.LEFT_HIP) || frame.isVisible(BodyPart.RIGHT_HIP)
        if (!shoulderSeen || !hipSeen) return CameraView.UNKNOWN.also { current = it }

        val shoulderWidth = distance(frame.point(BodyPart.LEFT_SHOULDER), frame.point(BodyPart.RIGHT_SHOULDER))
        val torsoLength = distance(
            frame.midpoint(BodyPart.LEFT_SHOULDER, BodyPart.RIGHT_SHOULDER),
            frame.midpoint(BodyPart.LEFT_HIP, BodyPart.RIGHT_HIP),
        )
        val ratio = shoulderWidth / torsoLength
        current = when {
            ratio < SIDE_MAX_RATIO -> CameraView.SIDE
            ratio > FRONT_MIN_RATIO -> CameraView.FRONT
            else -> current
        }
        return current
    }

    private companion object {
        const val SIDE_MAX_RATIO = 0.35f
        const val FRONT_MIN_RATIO = 0.55f
    }
}
