package dev.formcoach.domain.exercise

import kotlin.test.Test
import kotlin.test.assertEquals

class RepCounterTest {
    private fun results(vararg values: Float): List<RepResult> {
        val counter = RepCounter(top = 160f, bottom = 90f)
        return values.toList().mapNotNull { counter.update(it) }
    }

    @Test
    fun fullRangeIsOneFullRep() {
        assertEquals(listOf(RepResult.FULL), results(170f, 140f, 100f, 85f, 120f, 165f))
    }

    @Test
    fun shallowRepIsPartial() {
        assertEquals(listOf(RepResult.PARTIAL), results(170f, 130f, 110f, 140f, 165f))
    }

    @Test
    fun jitterAtTheTopCountsNothing() {
        assertEquals(emptyList(), results(170f, 155f, 168f, 150f, 171f))
    }

    @Test
    fun consecutiveRepsAreCountedSeparately() {
        val reps = results(170f, 85f, 165f, 80f, 170f, 120f, 166f)
        assertEquals(listOf(RepResult.FULL, RepResult.FULL, RepResult.PARTIAL), reps)
    }

    @Test
    fun repIsNotFinishedUntilBackAtTheTop() {
        assertEquals(emptyList(), results(170f, 85f, 150f))
    }
}
