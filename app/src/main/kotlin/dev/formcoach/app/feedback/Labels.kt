package dev.formcoach.app.feedback

import androidx.annotation.StringRes
import dev.formcoach.app.R
import dev.formcoach.domain.exercise.Exercise
import dev.formcoach.domain.exercise.FormIssue
import dev.formcoach.domain.exercise.HandPlacement
import dev.formcoach.domain.view.CameraView

@get:StringRes
val FormIssue.messageRes: Int
    get() = when (this) {
        FormIssue.NOT_DEEP_ENOUGH -> R.string.issue_not_deep_enough
        FormIssue.HIPS_SAGGING -> R.string.issue_hips_sagging
        FormIssue.HIPS_TOO_HIGH -> R.string.issue_hips_too_high
        FormIssue.HANDS_TOO_FORWARD -> R.string.issue_hands_too_forward
        FormIssue.HANDS_TOO_BACK -> R.string.issue_hands_too_back
        FormIssue.HANDS_UNEVEN -> R.string.issue_hands_uneven
        FormIssue.ELBOWS_FLARED -> R.string.issue_elbows_flared
        FormIssue.LEANING_FORWARD -> R.string.issue_leaning_forward
        FormIssue.HEELS_LIFTING -> R.string.issue_heels_lifting
        FormIssue.KNEES_CAVING_IN -> R.string.issue_knees_caving_in
    }

@get:StringRes
val HandPlacement.labelRes: Int
    get() = when (this) {
        HandPlacement.NARROW -> R.string.hands_narrow
        HandPlacement.SHOULDER_WIDTH -> R.string.hands_shoulder_width
        HandPlacement.WIDE -> R.string.hands_wide
        HandPlacement.UNDER_SHOULDERS -> R.string.hands_under_shoulders
        HandPlacement.FORWARD -> R.string.hands_forward
        HandPlacement.BACK -> R.string.hands_back
    }

@get:StringRes
val CameraView.labelRes: Int
    get() = when (this) {
        CameraView.SIDE -> R.string.view_side
        CameraView.FRONT -> R.string.view_front
        CameraView.UNKNOWN -> R.string.view_unknown
    }

@get:StringRes
val Exercise.labelRes: Int
    get() = when (this) {
        Exercise.PUSH_UP -> R.string.exercise_push_up
        Exercise.SQUAT -> R.string.exercise_squat
    }
