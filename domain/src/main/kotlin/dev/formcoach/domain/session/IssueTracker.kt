package dev.formcoach.domain.session

import dev.formcoach.domain.exercise.FormIssue

/**
 * Turns raw per-frame issues into ones worth reporting: an issue has to
 * hold for a moment before it counts, and spoken corrections are spaced
 * out so the coach does not nag.
 */
class IssueTracker {
    private val firstSeenMs = mutableMapOf<FormIssue, Long>()
    private val lastSpokenMs = mutableMapOf<FormIssue, Long>()
    private var lastAnySpokenMs: Long? = null

    /** Issues seen continuously for at least [PERSIST_MS]. */
    fun update(raw: Set<FormIssue>, timestampMs: Long): Set<FormIssue> {
        firstSeenMs.keys.retainAll(raw)
        raw.forEach { firstSeenMs.putIfAbsent(it, timestampMs) }
        return firstSeenMs.filterValues { timestampMs - it >= PERSIST_MS }.keys
    }

    /** Whether [issue] may be spoken now; if so, it is recorded as spoken. */
    fun shouldSpeak(issue: FormIssue, timestampMs: Long): Boolean {
        if (tooSoon(lastAnySpokenMs, timestampMs, MIN_GAP_MS)) return false
        if (tooSoon(lastSpokenMs[issue], timestampMs, REPEAT_MS)) return false
        lastSpokenMs[issue] = timestampMs
        lastAnySpokenMs = timestampMs
        return true
    }

    private fun tooSoon(lastMs: Long?, nowMs: Long, gapMs: Long) = lastMs != null && nowMs - lastMs < gapMs

    private companion object {
        const val PERSIST_MS = 300L
        const val MIN_GAP_MS = 1_500L
        const val REPEAT_MS = 5_000L
    }
}
