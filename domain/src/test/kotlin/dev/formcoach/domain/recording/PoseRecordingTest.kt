package dev.formcoach.domain.recording

import dev.formcoach.domain.exercise.Exercise
import dev.formcoach.domain.pushUpProfile
import dev.formcoach.domain.session.Cue
import kotlin.test.Test
import kotlin.test.assertEquals

class PoseRecordingTest {
    @Test
    fun framesSurviveEncodingWithinRounding() {
        val frame = pushUpProfile(elbowAngle = 123f, timestampMs = 4_567)
        val decoded = PoseRecording.decode(PoseRecording.encode(frame)).single()
        assertEquals(frame.timestampMs, decoded.timestampMs)
        assertEquals(frame.landmarks.size, decoded.landmarks.size)
        frame.landmarks.zip(decoded.landmarks).forEach { (original, restored) ->
            assertEquals(original.x, restored.x, 0.0001f)
            assertEquals(original.y, restored.y, 0.0001f)
            assertEquals(original.visibility, restored.visibility, 0.0001f)
        }
    }

    @Test
    fun headerAndBlankLinesAreSkipped() {
        val text = PoseRecording.header(Exercise.PUSH_UP) + "\n\n" + PoseRecording.encode(pushUpProfile()) + "\n"
        assertEquals(1, PoseRecording.decode(text).size)
    }

    @Test
    fun replayedRecordingCountsTheRep() {
        // One push-up at 30 fps: hold the top, go down to 85°, hold, come back up.
        val angles = List(10) { 180f } + (0..20).map { 180f - it * 4.75f } + List(10) { 85f } +
            (0..20).map { 85f + it * 4.75f } + List(10) { 180f }
        val text = buildString {
            appendLine(PoseRecording.header(Exercise.PUSH_UP))
            angles.forEachIndexed { i, angle ->
                appendLine(PoseRecording.encode(pushUpProfile(elbowAngle = angle, timestampMs = i * 33L)))
            }
        }
        val result = replay(PoseRecording.decode(text), Exercise.PUSH_UP)
        assertEquals(1, result.state.reps)
        assertEquals(listOf<Cue>(Cue.Rep(1)), result.cues)
    }
}
