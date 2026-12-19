package dev.formcoach.domain.recording

import dev.formcoach.domain.exercise.Exercise
import java.io.File
import kotlin.test.Test

/**
 * Replays the .txt recordings in the repo's `recordings` folder and prints what the
 * app would have done. The folder is git-ignored; without it this test does nothing.
 * Run with `./gradlew :domain:test --tests LocalRecordingsReportTest --info`.
 */
class LocalRecordingsReportTest {
    private val folder = File("../recordings")

    @Test
    fun printsReplayReportForEachLocalRecording() {
        val files = folder.listFiles { f -> f.extension == "txt" }?.sortedBy { it.name }.orEmpty()
        files.forEach { println(report(it)) }
    }

    private fun report(file: File): String {
        val text = file.readText()
        val exercise = exerciseOf(text) ?: return "${file.name}: no exercise in header, skipped"
        val frames = PoseRecording.decode(text)
        if (frames.isEmpty()) return "${file.name}: no frames, skipped"
        val result = replay(frames, exercise)
        val seconds = (frames.last().timestampMs - frames.first().timestampMs) / 1000
        val openSet = listOfNotNull(result.state.reps.takeIf { it > 0 })
        val sets = result.state.completedSets + openSet
        return buildString {
            appendLine("== ${file.name} ($exercise, ${frames.size} frames, ${seconds}s)")
            appendLine("   reps per set: $sets")
            appendLine("   cues: ${result.cues.joinToString()}")
        }
    }

    private fun exerciseOf(text: String): Exercise? {
        val name = Regex("exercise=(\\w+)").find(text)?.groupValues?.get(1) ?: return null
        return Exercise.entries.firstOrNull { it.name == name }
    }
}
