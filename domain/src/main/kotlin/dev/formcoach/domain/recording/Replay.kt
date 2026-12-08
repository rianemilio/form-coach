package dev.formcoach.domain.recording

import dev.formcoach.domain.exercise.Exercise
import dev.formcoach.domain.pose.PoseFrame
import dev.formcoach.domain.pose.PoseSmoother
import dev.formcoach.domain.session.Cue
import dev.formcoach.domain.session.SessionState
import dev.formcoach.domain.session.WorkoutSession

data class ReplayResult(val state: SessionState, val cues: List<Cue>)

/** Runs recorded raw frames through the live pipeline: smoothing, analysis and session. */
fun replay(frames: List<PoseFrame>, exercise: Exercise): ReplayResult {
    val smoother = PoseSmoother()
    val analyzer = exercise.newAnalyzer()
    val session = WorkoutSession()
    val cues = frames.flatMap { frame ->
        session.onFrame(analyzer.analyze(smoother.smooth(frame)), frame.timestampMs)
    }
    return ReplayResult(session.state, cues)
}
