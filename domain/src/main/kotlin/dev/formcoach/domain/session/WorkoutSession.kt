package dev.formcoach.domain.session

import dev.formcoach.domain.exercise.FormIssue
import dev.formcoach.domain.exercise.FrameAnalysis
import dev.formcoach.domain.exercise.HandPlacement
import dev.formcoach.domain.exercise.RepResult
import dev.formcoach.domain.view.CameraView

data class SessionState(
    val view: CameraView = CameraView.UNKNOWN,
    val reps: Int = 0,
    val completedSets: List<Int> = emptyList(),
    val issues: Set<FormIssue> = emptySet(),
    val hands: HandPlacement? = null,
)

/** Something the coach should say out loud. */
sealed interface Cue {
    data class Rep(val count: Int) : Cue
    data class Correction(val issue: FormIssue) : Cue
    data class SetDone(val reps: Int) : Cue
}

/** Keeps reps and sets for one exercise; a set closes after a rest with no reps. */
class WorkoutSession {
    private val tracker = IssueTracker()
    private var lastRepMs: Long? = null
    private var shallowShownUntilMs = 0L

    var state = SessionState()
        private set

    fun onFrame(analysis: FrameAnalysis, timestampMs: Long): List<Cue> {
        val cues = closeSetIfRested(timestampMs).toMutableList()
        when (analysis.rep) {
            RepResult.FULL -> {
                state = state.copy(reps = state.reps + 1)
                lastRepMs = timestampMs
                cues += Cue.Rep(state.reps)
            }
            RepResult.PARTIAL -> {
                lastRepMs = timestampMs
                shallowShownUntilMs = timestampMs + SHALLOW_SHOWN_MS
                if (tracker.shouldSpeak(FormIssue.NOT_DEEP_ENOUGH, timestampMs)) {
                    cues += Cue.Correction(FormIssue.NOT_DEEP_ENOUGH)
                }
            }
            null -> Unit
        }
        val persistent = tracker.update(analysis.issues, timestampMs)
        persistent.filter { tracker.shouldSpeak(it, timestampMs) }.mapTo(cues) { Cue.Correction(it) }

        val shown = if (timestampMs < shallowShownUntilMs) persistent + FormIssue.NOT_DEEP_ENOUGH else persistent
        state = state.copy(view = analysis.view, issues = shown, hands = analysis.hands ?: state.hands)
        return cues
    }

    /** Called when nobody is in frame, so a set still closes during the rest. */
    fun onIdle(timestampMs: Long): List<Cue> {
        val cues = closeSetIfRested(timestampMs)
        tracker.update(emptySet(), timestampMs)
        state = state.copy(view = CameraView.UNKNOWN, issues = emptySet())
        return cues
    }

    private fun closeSetIfRested(timestampMs: Long): List<Cue> {
        val last = lastRepMs ?: return emptyList()
        if (timestampMs - last < REST_MS) return emptyList()
        lastRepMs = null
        val reps = state.reps
        if (reps == 0) return emptyList()
        state = state.copy(reps = 0, completedSets = state.completedSets + reps)
        return listOf(Cue.SetDone(reps))
    }

    private companion object {
        const val REST_MS = 15_000L
        const val SHALLOW_SHOWN_MS = 2_000L
    }
}
