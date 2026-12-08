package dev.formcoach.domain.exercise.pushup

import dev.formcoach.domain.exercise.FormIssue
import dev.formcoach.domain.exercise.FrameAnalysis
import dev.formcoach.domain.exercise.HandPlacement
import dev.formcoach.domain.exercise.RepCounter
import dev.formcoach.domain.pose.BodyPart
import dev.formcoach.domain.pose.PoseFrame
import dev.formcoach.domain.pose.distance
import dev.formcoach.domain.pose.isVisible
import dev.formcoach.domain.pose.midpoint
import dev.formcoach.domain.pose.point
import dev.formcoach.domain.view.CameraView
import kotlin.math.abs

// Hand spread in shoulder widths.
private const val NARROW_BELOW = 0.9f
private const val WIDE_ABOVE = 1.7f

// How far the hands' center may drift from the shoulders' center, in shoulder widths.
private const val MAX_HAND_SHIFT = 0.3f

// Elbow spread at the bottom, in shoulder widths; tucked elbows stay well under it.
private const val MAX_ELBOW_SPREAD = 2.0f

/** Push-up seen head-on: depth from shoulder height, plus hand width and elbow flare. */
internal fun analyzeHeadOn(frame: PoseFrame, counter: RepCounter): FrameAnalysis {
    val joints = intArrayOf(
        BodyPart.LEFT_SHOULDER, BodyPart.RIGHT_SHOULDER,
        BodyPart.LEFT_ELBOW, BodyPart.RIGHT_ELBOW,
        BodyPart.LEFT_WRIST, BodyPart.RIGHT_WRIST,
    )
    if (!frame.isVisible(*joints)) return FrameAnalysis(CameraView.FRONT)

    val shoulderWidth = distance(frame.point(BodyPart.LEFT_SHOULDER), frame.point(BodyPart.RIGHT_SHOULDER))
    val shoulders = frame.midpoint(BodyPart.LEFT_SHOULDER, BodyPart.RIGHT_SHOULDER)
    val wrists = frame.midpoint(BodyPart.LEFT_WRIST, BodyPart.RIGHT_WRIST)

    val rep = counter.update((wrists.y - shoulders.y) / shoulderWidth)
    val handSpread = distance(frame.point(BodyPart.LEFT_WRIST), frame.point(BodyPart.RIGHT_WRIST)) / shoulderWidth
    val elbowSpread = distance(frame.point(BodyPart.LEFT_ELBOW), frame.point(BodyPart.RIGHT_ELBOW)) / shoulderWidth
    val hands = when {
        handSpread < NARROW_BELOW -> HandPlacement.NARROW
        handSpread > WIDE_ABOVE -> HandPlacement.WIDE
        else -> HandPlacement.SHOULDER_WIDTH
    }
    val issues = buildSet {
        if (abs(wrists.x - shoulders.x) / shoulderWidth > MAX_HAND_SHIFT) add(FormIssue.HANDS_UNEVEN)
        if (counter.inRep && elbowSpread > MAX_ELBOW_SPREAD) add(FormIssue.ELBOWS_FLARED)
    }
    return FrameAnalysis(CameraView.FRONT, rep, issues, hands)
}
