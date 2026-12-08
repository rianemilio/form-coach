package dev.formcoach.domain.exercise

import kotlin.math.min

enum class RepResult { FULL, PARTIAL }

/**
 * Counts reps from one "extension" value that is high at the top of the
 * movement and low at the bottom, such as a joint angle or a height
 * ratio. A rep starts once the value falls a quarter of the way to
 * [bottom], so jitter at the top never starts one, and ends when it
 * climbs back to [top]. Reps that never reach [bottom] come out PARTIAL.
 */
class RepCounter(private val top: Float, private val bottom: Float) {
    private val startBelow = top - (top - bottom) * START_FRACTION
    private var deepest = Float.MAX_VALUE

    var inRep = false
        private set

    fun update(extension: Float): RepResult? {
        if (!inRep) {
            if (extension < startBelow) {
                inRep = true
                deepest = extension
            }
            return null
        }
        deepest = min(deepest, extension)
        if (extension < top) return null
        inRep = false
        return if (deepest <= bottom) RepResult.FULL else RepResult.PARTIAL
    }

    private companion object {
        const val START_FRACTION = 0.25f
    }
}
