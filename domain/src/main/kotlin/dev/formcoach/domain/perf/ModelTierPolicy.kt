package dev.formcoach.domain.perf

enum class ModelTier { LITE, FULL }

/**
 * Watches the processed frame rate of the FULL model and reports, once,
 * whether this device is too slow for it. The first frames are ignored
 * because model warm-up makes them slower than steady state.
 */
class ModelTierPolicy {
    private var startMs: Long? = null
    private var framesInWindow = 0
    private var decided = false

    /** Returns true exactly once, when the device should switch to [ModelTier.LITE]. */
    fun shouldDowngrade(timestampMs: Long): Boolean {
        if (decided) return false
        val start = startMs ?: timestampMs.also { startMs = it }
        val elapsed = timestampMs - start
        if (elapsed < WARMUP_MS) return false

        framesInWindow++
        if (elapsed < WARMUP_MS + WINDOW_MS) return false

        decided = true
        val fps = framesInWindow / (WINDOW_MS / 1000f)
        return fps < MIN_FPS
    }

    private companion object {
        const val WARMUP_MS = 1_000L
        const val WINDOW_MS = 3_000L
        const val MIN_FPS = 15f
    }
}
