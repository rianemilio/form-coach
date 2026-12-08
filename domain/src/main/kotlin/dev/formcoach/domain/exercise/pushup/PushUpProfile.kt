package dev.formcoach.domain.exercise.pushup

import dev.formcoach.domain.exercise.FormIssue
import dev.formcoach.domain.exercise.FrameAnalysis
import dev.formcoach.domain.exercise.HandPlacement
import dev.formcoach.domain.exercise.RepCounter
import dev.formcoach.domain.pose.Point
import dev.formcoach.domain.pose.PoseFrame
import dev.formcoach.domain.pose.angleDegrees
import dev.formcoach.domain.pose.distance
import dev.formcoach.domain.pose.isVisible
import dev.formcoach.domain.pose.nearSide
import dev.formcoach.domain.pose.point
import dev.formcoach.domain.view.CameraView
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sign

// Hip distance from the shoulder-ankle line, in body lengths.
private const val MAX_HIP_SAG = 0.06f
private const val MAX_HIP_PIKE = 0.08f

// Wrist distance ahead of (or behind) the shoulder, in arm lengths.
private const val MAX_HANDS_FORWARD = 0.25f
private const val MAX_HANDS_BACK = 0.15f

// Steeper than this the person is not in a plank (standing, walking in).
private const val MAX_PLANK_TILT_DEGREES = 35f

/** Push-up seen in profile: depth from the elbow, plus body line and hand position. */
internal fun analyzeProfile(frame: PoseFrame, counter: RepCounter): FrameAnalysis {
    val side = frame.nearSide()
    if (!frame.isVisible(side.shoulder, side.elbow, side.wrist, side.hip, side.ankle)) {
        return FrameAnalysis(CameraView.SIDE)
    }
    val shoulder = frame.point(side.shoulder)
    val elbow = frame.point(side.elbow)
    val wrist = frame.point(side.wrist)
    val hip = frame.point(side.hip)
    val ankle = frame.point(side.ankle)
    if (!isPlank(shoulder, ankle)) return FrameAnalysis(CameraView.SIDE)

    val rep = counter.update(angleDegrees(shoulder, elbow, wrist))
    // Shoulders travel over the hands during a rep; judge hands at the top only.
    val hands = if (counter.inRep) null else handPlacement(shoulder, elbow, wrist, hip)
    val issues = buildSet {
        bodyLineIssue(shoulder, hip, ankle)?.let(::add)
        if (hands == HandPlacement.FORWARD) add(FormIssue.HANDS_TOO_FORWARD)
        if (hands == HandPlacement.BACK) add(FormIssue.HANDS_TOO_BACK)
    }
    return FrameAnalysis(CameraView.SIDE, rep, issues, hands)
}

private fun isPlank(shoulder: Point, ankle: Point): Boolean {
    val tilt = Math.toDegrees(atan2(abs(ankle.y - shoulder.y), abs(ankle.x - shoulder.x)).toDouble())
    return tilt < MAX_PLANK_TILT_DEGREES
}

private fun bodyLineIssue(shoulder: Point, hip: Point, ankle: Point): FormIssue? {
    // Image y grows downward, so a positive offset means the hip hangs below the line.
    val lineYAtHip = shoulder.y + (ankle.y - shoulder.y) * (hip.x - shoulder.x) / (ankle.x - shoulder.x)
    val offset = (hip.y - lineYAtHip) / distance(shoulder, ankle)
    return when {
        offset > MAX_HIP_SAG -> FormIssue.HIPS_SAGGING
        offset < -MAX_HIP_PIKE -> FormIssue.HIPS_TOO_HIGH
        else -> null
    }
}

private fun handPlacement(shoulder: Point, elbow: Point, wrist: Point, hip: Point): HandPlacement {
    val towardHead = sign(shoulder.x - hip.x)
    val armLength = distance(shoulder, elbow) + distance(elbow, wrist)
    val ahead = (wrist.x - shoulder.x) * towardHead / armLength
    return when {
        ahead > MAX_HANDS_FORWARD -> HandPlacement.FORWARD
        ahead < -MAX_HANDS_BACK -> HandPlacement.BACK
        else -> HandPlacement.UNDER_SHOULDERS
    }
}
