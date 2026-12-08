package dev.formcoach.domain.filter

import kotlin.math.PI
import kotlin.math.abs

/**
 * Speed-adaptive low-pass filter: smooths jitter when a value is still
 * and follows it closely when it moves fast. Driven by timestamps, so it
 * behaves the same at any frame rate.
 * See https://gery.casiez.net/1euro/
 */
class OneEuroFilter(
    private val minCutoffHz: Float,
    private val beta: Float,
    private val derivativeCutoffHz: Float = 1f,
) {
    private var lastTimeMs: Long? = null
    private var lastValue = 0f
    private var lastDerivative = 0f

    fun filter(value: Float, timestampMs: Long): Float {
        val previousTimeMs = lastTimeMs
        if (previousTimeMs == null) {
            lastTimeMs = timestampMs
            lastValue = value
            return value
        }
        if (timestampMs <= previousTimeMs) return lastValue

        val dtSeconds = (timestampMs - previousTimeMs) / 1000f
        val derivative = (value - lastValue) / dtSeconds
        lastDerivative = lerp(lastDerivative, derivative, alpha(derivativeCutoffHz, dtSeconds))
        val cutoffHz = minCutoffHz + beta * abs(lastDerivative)
        lastValue = lerp(lastValue, value, alpha(cutoffHz, dtSeconds))
        lastTimeMs = timestampMs
        return lastValue
    }

    private fun alpha(cutoffHz: Float, dtSeconds: Float): Float {
        val tau = 1f / (2f * PI.toFloat() * cutoffHz)
        return 1f / (1f + tau / dtSeconds)
    }

    private fun lerp(from: Float, to: Float, t: Float) = from + (to - from) * t
}
