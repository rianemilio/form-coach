package dev.formcoach.app.recording

import android.content.Context
import dev.formcoach.domain.exercise.Exercise
import dev.formcoach.domain.pose.PoseFrame
import dev.formcoach.domain.recording.PoseRecording
import java.io.BufferedWriter
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Writes raw frames to a file while recording. Frames arrive on MediaPipe's thread. */
class FrameRecorder(context: Context) {
    private val directory = File(context.filesDir, "recordings")
    private var writer: BufferedWriter? = null
    private var file: File? = null

    @Synchronized
    fun start(exercise: Exercise) {
        directory.mkdirs()
        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ROOT).format(Date())
        val target = File(directory, "${exercise.name.lowercase()}-$stamp.txt")
        writer = target.bufferedWriter().apply { appendLine(PoseRecording.header(exercise)) }
        file = target
    }

    @Synchronized
    fun record(frame: PoseFrame) {
        writer?.appendLine(PoseRecording.encode(frame))
    }

    /** Finishes the recording and returns its file, or null if none was running. */
    @Synchronized
    fun stop(): File? {
        writer?.close()
        writer = null
        return file.also { file = null }
    }
}
