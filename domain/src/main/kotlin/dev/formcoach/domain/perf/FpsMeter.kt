package dev.formcoach.domain.perf

/** Frames per second over the last second of frame timestamps. */
class FpsMeter {
    private val timestamps = ArrayDeque<Long>()

    fun onFrame(timestampMs: Long): Float {
        timestamps.addLast(timestampMs)
        while (timestampMs - timestamps.first() > WINDOW_MS) timestamps.removeFirst()
        if (timestamps.size < 2) return 0f
        val spanSeconds = (timestampMs - timestamps.first()) / 1000f
        return (timestamps.size - 1) / spanSeconds
    }

    private companion object {
        const val WINDOW_MS = 1_000L
    }
}
