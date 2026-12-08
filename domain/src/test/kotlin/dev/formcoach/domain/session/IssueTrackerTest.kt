package dev.formcoach.domain.session

import dev.formcoach.domain.exercise.FormIssue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IssueTrackerTest {
    private val sag = setOf(FormIssue.HIPS_SAGGING)

    @Test
    fun briefGlitchIsIgnored() {
        val tracker = IssueTracker()
        tracker.update(sag, 0)
        assertEquals(emptySet(), tracker.update(sag, 200))
        assertEquals(emptySet(), tracker.update(emptySet(), 250))
        assertEquals(emptySet(), tracker.update(sag, 400))
    }

    @Test
    fun sustainedIssueIsReported() {
        val tracker = IssueTracker()
        tracker.update(sag, 0)
        assertEquals(sag, tracker.update(sag, 300))
    }

    @Test
    fun sameIssueIsNotRepeatedTooSoon() {
        val tracker = IssueTracker()
        assertTrue(tracker.shouldSpeak(FormIssue.HIPS_SAGGING, 0))
        assertFalse(tracker.shouldSpeak(FormIssue.HIPS_SAGGING, 4_000))
        assertTrue(tracker.shouldSpeak(FormIssue.HIPS_SAGGING, 5_000))
    }

    @Test
    fun differentIssuesStillWaitForEachOther() {
        val tracker = IssueTracker()
        assertTrue(tracker.shouldSpeak(FormIssue.HIPS_SAGGING, 0))
        assertFalse(tracker.shouldSpeak(FormIssue.HANDS_UNEVEN, 1_000))
        assertTrue(tracker.shouldSpeak(FormIssue.HANDS_UNEVEN, 1_500))
    }
}
