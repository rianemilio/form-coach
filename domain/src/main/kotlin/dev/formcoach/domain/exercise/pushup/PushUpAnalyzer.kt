package dev.formcoach.domain.exercise.pushup

import dev.formcoach.domain.exercise.ExerciseAnalyzer
import dev.formcoach.domain.exercise.FrameAnalysis
import dev.formcoach.domain.exercise.RepCounter
import dev.formcoach.domain.pose.PoseFrame
import dev.formcoach.domain.view.CameraView
import dev.formcoach.domain.view.ViewDetector

class PushUpAnalyzer : ExerciseAnalyzer {
    private val viewDetector = ViewDetector()
    private val sideCounter = RepCounter(top = SIDE_TOP_ELBOW_ANGLE, bottom = SIDE_BOTTOM_ELBOW_ANGLE)
    private val frontCounter = RepCounter(top = FRONT_TOP_ARM_HEIGHT, bottom = FRONT_BOTTOM_ARM_HEIGHT)

    override fun analyze(frame: PoseFrame): FrameAnalysis =
        when (val view = viewDetector.detect(frame)) {
            CameraView.SIDE -> analyzeProfile(frame, sideCounter)
            CameraView.FRONT -> analyzeHeadOn(frame, frontCounter)
            CameraView.UNKNOWN -> FrameAnalysis(view)
        }

    private companion object {
        // Elbow angle in profile.
        const val SIDE_TOP_ELBOW_ANGLE = 155f
        const val SIDE_BOTTOM_ELBOW_ANGLE = 95f

        // Head-on, shoulder height above the hands in shoulder widths.
        const val FRONT_TOP_ARM_HEIGHT = 1.3f
        const val FRONT_BOTTOM_ARM_HEIGHT = 0.8f
    }
}
