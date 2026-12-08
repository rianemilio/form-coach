package dev.formcoach.domain.exercise.squat

import dev.formcoach.domain.exercise.ExerciseAnalyzer
import dev.formcoach.domain.exercise.FormIssue
import dev.formcoach.domain.exercise.FrameAnalysis
import dev.formcoach.domain.exercise.RepCounter
import dev.formcoach.domain.pose.BodyPart
import dev.formcoach.domain.pose.Point
import dev.formcoach.domain.pose.PoseFrame
import dev.formcoach.domain.pose.Side
import dev.formcoach.domain.pose.distance
import dev.formcoach.domain.pose.isVisible
import dev.formcoach.domain.pose.midpoint
import dev.formcoach.domain.pose.nearSide
import dev.formcoach.domain.pose.point
import dev.formcoach.domain.view.CameraView
import dev.formcoach.domain.view.ViewDetector
import kotlin.math.abs
import kotlin.math.atan2

/**
 * Depth is how high the hip sits above the knee, in shin lengths: about
 * 1 standing and 0 with the thighs parallel. Vertical distances barely
 * change with the camera angle, so the same measure works from the side
 * and from the front.
 */
class SquatAnalyzer : ExerciseAnalyzer {
    private val viewDetector = ViewDetector()
    private val counter = RepCounter(top = TOP_HIP_HEIGHT, bottom = BOTTOM_HIP_HEIGHT)

    override fun analyze(frame: PoseFrame): FrameAnalysis =
        when (val view = viewDetector.detect(frame)) {
            CameraView.SIDE -> analyzeProfile(frame)
            CameraView.FRONT -> analyzeHeadOn(frame)
            CameraView.UNKNOWN -> FrameAnalysis(view)
        }

    private fun analyzeProfile(frame: PoseFrame): FrameAnalysis {
        val side = frame.nearSide()
        if (!frame.isVisible(side.shoulder, side.hip, side.knee, side.ankle)) return FrameAnalysis(CameraView.SIDE)
        val hip = frame.point(side.hip)
        val knee = frame.point(side.knee)
        val ankle = frame.point(side.ankle)
        val rep = counter.update(hipHeight(hip, knee, ankle))
        val issues = buildSet {
            if (torsoLean(frame.point(side.shoulder), hip) > MAX_TORSO_LEAN_DEGREES) add(FormIssue.LEANING_FORWARD)
            if (heelLifted(frame, side, distance(knee, ankle))) add(FormIssue.HEELS_LIFTING)
        }
        return FrameAnalysis(CameraView.SIDE, rep, issues)
    }

    private fun analyzeHeadOn(frame: PoseFrame): FrameAnalysis {
        val joints = intArrayOf(
            BodyPart.LEFT_HIP, BodyPart.RIGHT_HIP,
            BodyPart.LEFT_KNEE, BodyPart.RIGHT_KNEE,
            BodyPart.LEFT_ANKLE, BodyPart.RIGHT_ANKLE,
        )
        if (!frame.isVisible(*joints)) return FrameAnalysis(CameraView.FRONT)
        val rep = counter.update(
            hipHeight(
                frame.midpoint(BodyPart.LEFT_HIP, BodyPart.RIGHT_HIP),
                frame.midpoint(BodyPart.LEFT_KNEE, BodyPart.RIGHT_KNEE),
                frame.midpoint(BodyPart.LEFT_ANKLE, BodyPart.RIGHT_ANKLE),
            ),
        )
        val kneeGap = distance(frame.point(BodyPart.LEFT_KNEE), frame.point(BodyPart.RIGHT_KNEE))
        val ankleGap = distance(frame.point(BodyPart.LEFT_ANKLE), frame.point(BodyPart.RIGHT_ANKLE))
        val caving = counter.inRep && kneeGap / ankleGap < MIN_KNEE_TO_ANKLE_GAP
        return FrameAnalysis(CameraView.FRONT, rep, if (caving) setOf(FormIssue.KNEES_CAVING_IN) else emptySet())
    }

    private fun hipHeight(hip: Point, knee: Point, ankle: Point): Float =
        (knee.y - hip.y) / distance(knee, ankle)

    private fun torsoLean(shoulder: Point, hip: Point): Double =
        Math.toDegrees(atan2(abs(shoulder.x - hip.x), abs(shoulder.y - hip.y)).toDouble())

    private fun heelLifted(frame: PoseFrame, side: Side, shinLength: Float): Boolean {
        if (!frame.isVisible(side.heel, side.foot)) return false
        return frame.point(side.foot).y - frame.point(side.heel).y > MAX_HEEL_RISE * shinLength
    }

    private companion object {
        const val TOP_HIP_HEIGHT = 0.8f
        const val BOTTOM_HIP_HEIGHT = 0.15f

        // Some forward lean is normal in a squat; past this the chest is dropping.
        const val MAX_TORSO_LEAN_DEGREES = 55.0

        // Heel above the toes, in shin lengths.
        const val MAX_HEEL_RISE = 0.1f

        // Knees closer together than this fraction of the ankle gap are caving in.
        const val MIN_KNEE_TO_ANKLE_GAP = 0.8f
    }
}
