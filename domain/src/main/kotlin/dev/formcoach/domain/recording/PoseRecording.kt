package dev.formcoach.domain.recording

import dev.formcoach.domain.exercise.Exercise
import dev.formcoach.domain.pose.Landmark
import dev.formcoach.domain.pose.PoseFrame
import java.util.Locale

/**
 * Plain-text pose recordings. Lines starting with '#' are comments; every
 * other line is one frame: `timestampMs,aspectRatio` followed by
 * `x,y,z,visibility` for each landmark. Frames are stored before
 * smoothing, so a replay goes through the same filter as the live app.
 */
object PoseRecording {
    private const val FIELDS_PER_LANDMARK = 4

    fun header(exercise: Exercise): String = "# form-coach recording v1 exercise=${exercise.name}"

    fun encode(frame: PoseFrame): String = buildString {
        append(frame.timestampMs).append(',').append(format(frame.aspectRatio))
        for (landmark in frame.landmarks) {
            append(',').append(format(landmark.x))
            append(',').append(format(landmark.y))
            append(',').append(format(landmark.z))
            append(',').append(format(landmark.visibility))
        }
    }

    fun decode(text: String): List<PoseFrame> =
        text.lineSequence()
            .filter { it.isNotBlank() && !it.startsWith("#") }
            .map(::decodeLine)
            .toList()

    private fun decodeLine(line: String): PoseFrame {
        val values = line.split(',')
        val landmarks = (2 until values.size step FIELDS_PER_LANDMARK).map { i ->
            Landmark(values[i].toFloat(), values[i + 1].toFloat(), values[i + 2].toFloat(), values[i + 3].toFloat())
        }
        return PoseFrame(values[0].toLong(), landmarks, values[1].toFloat())
    }

    // Four decimals is well under a pixel and keeps a minute of recording around 2 MB.
    private fun format(value: Float) = String.format(Locale.ROOT, "%.4f", value)
}
