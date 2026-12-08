package dev.formcoach.domain.exercise

import dev.formcoach.domain.exercise.pushup.PushUpAnalyzer
import dev.formcoach.domain.exercise.squat.SquatAnalyzer

enum class Exercise {
    PUSH_UP,
    SQUAT,
    ;

    fun newAnalyzer(): ExerciseAnalyzer = when (this) {
        PUSH_UP -> PushUpAnalyzer()
        SQUAT -> SquatAnalyzer()
    }
}
