package dev.formcoach.domain.session

import dev.formcoach.domain.exercise.FormIssue
import dev.formcoach.domain.exercise.FrameAnalysis
import dev.formcoach.domain.exercise.HandPlacement
import dev.formcoach.domain.exercise.RepResult
import dev.formcoach.domain.view.CameraView
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WorkoutSessionTest {
    private fun frame(rep: RepResult? = null, issues: Set<FormIssue> = emptySet(), hands: HandPlacement? = null) =
        FrameAnalysis(CameraView.SIDE, rep, issues, hands)

    @Test
    fun fullRepsAreCountedAndAnnounced() {
        val session = WorkoutSession()
        assertEquals(listOf<Cue>(Cue.Rep(1)), session.onFrame(frame(RepResult.FULL), 0))
        assertEquals(listOf<Cue>(Cue.Rep(2)), session.onFrame(frame(RepResult.FULL), 2_000))
        assertEquals(2, session.state.reps)
    }

    @Test
    fun partialRepAsksForDepthWithoutCounting() {
        val session = WorkoutSession()
        val cues = session.onFrame(frame(RepResult.PARTIAL), 0)
        assertEquals(listOf<Cue>(Cue.Correction(FormIssue.NOT_DEEP_ENOUGH)), cues)
        assertEquals(0, session.state.reps)
        assertTrue(FormIssue.NOT_DEEP_ENOUGH in session.state.issues)
    }

    @Test
    fun restClosesTheSet() {
        val session = WorkoutSession()
        session.onFrame(frame(RepResult.FULL), 0)
        session.onFrame(frame(RepResult.FULL), 2_000)
        assertEquals(listOf<Cue>(Cue.SetDone(2)), session.onIdle(17_000))
        assertEquals(listOf(2), session.state.completedSets)
        assertEquals(0, session.state.reps)
    }

    @Test
    fun sustainedIssueIsShownAndSpokenOnce() {
        val session = WorkoutSession()
        val sag = setOf(FormIssue.HIPS_SAGGING)
        session.onFrame(frame(issues = sag), 0)
        val cues = session.onFrame(frame(issues = sag), 400)
        assertEquals(listOf<Cue>(Cue.Correction(FormIssue.HIPS_SAGGING)), cues)
        assertEquals(emptyList(), session.onFrame(frame(issues = sag), 800))
        assertEquals(sag, session.state.issues)
    }

    @Test
    fun handPlacementSticksBetweenReadings() {
        val session = WorkoutSession()
        session.onFrame(frame(hands = HandPlacement.WIDE), 0)
        session.onFrame(frame(), 100)
        assertEquals(HandPlacement.WIDE, session.state.hands)
    }
}
