package dev.formcoach.domain.exercise

import dev.formcoach.domain.pose.PoseFrame
import dev.formcoach.domain.view.CameraView

enum class FormIssue {
    NOT_DEEP_ENOUGH,
    HIPS_SAGGING,
    HIPS_TOO_HIGH,
    HANDS_TOO_FORWARD,
    HANDS_TOO_BACK,
    HANDS_UNEVEN,
    ELBOWS_FLARED,
    LEANING_FORWARD,
    HEELS_LIFTING,
    KNEES_CAVING_IN,
}

enum class HandPlacement {
    // Seen head-on: how far apart the hands are.
    NARROW,
    SHOULDER_WIDTH,
    WIDE,

    // Seen in profile: where the hands sit along the body.
    UNDER_SHOULDERS,
    FORWARD,
    BACK,
}

/** What one frame says about the exercise. Issues are raw, not yet debounced. */
data class FrameAnalysis(
    val view: CameraView,
    val rep: RepResult? = null,
    val issues: Set<FormIssue> = emptySet(),
    val hands: HandPlacement? = null,
)

interface ExerciseAnalyzer {
    fun analyze(frame: PoseFrame): FrameAnalysis
}
