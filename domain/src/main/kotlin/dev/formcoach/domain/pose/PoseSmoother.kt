package dev.formcoach.domain.pose

import dev.formcoach.domain.filter.OneEuroFilter

/** Removes landmark jitter frame to frame. */
class PoseSmoother {
    private var filters: List<OneEuroFilter> = emptyList()

    fun smooth(frame: PoseFrame): PoseFrame {
        val needed = frame.landmarks.size * AXES
        if (filters.size != needed) filters = List(needed) { newFilter() }

        val t = frame.timestampMs
        val smoothed = frame.landmarks.mapIndexed { i, landmark ->
            landmark.copy(
                x = filters[i * AXES].filter(landmark.x, t),
                y = filters[i * AXES + 1].filter(landmark.y, t),
                z = filters[i * AXES + 2].filter(landmark.z, t),
            )
        }
        return frame.copy(landmarks = smoothed)
    }

    /** Call when the person is lost, so the next pose does not blend with a stale one. */
    fun reset() {
        filters = emptyList()
    }

    private fun newFilter() = OneEuroFilter(minCutoffHz = MIN_CUTOFF_HZ, beta = BETA)

    private companion object {
        const val AXES = 3
        // Starting points for normalized coordinates; tune with recorded sessions.
        const val MIN_CUTOFF_HZ = 1.5f
        const val BETA = 10f
    }
}
