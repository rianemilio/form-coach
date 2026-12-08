package dev.formcoach.domain.filter

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OneEuroFilterTest {
    @Test
    fun firstValuePassesThrough() {
        val filter = OneEuroFilter(minCutoffHz = 1f, beta = 0f)
        assertEquals(0.4f, filter.filter(0.4f, 0))
    }

    @Test
    fun jitterAroundStillValueIsDamped() {
        val filter = OneEuroFilter(minCutoffHz = 1f, beta = 0f)
        filter.filter(0.5f, 0)
        val outputs = (1..30).map { i ->
            val noisy = if (i % 2 == 0) 0.52f else 0.48f
            filter.filter(noisy, i * 33L)
        }
        assertTrue(outputs.all { abs(it - 0.5f) < 0.01f })
    }

    @Test
    fun fastMovementIsFollowedMoreCloselyWithBeta() {
        val still = OneEuroFilter(minCutoffHz = 1f, beta = 0f)
        val adaptive = OneEuroFilter(minCutoffHz = 1f, beta = 10f)
        still.filter(0f, 0)
        adaptive.filter(0f, 0)
        var lagStill = 0f
        var lagAdaptive = 0f
        for (i in 1..10) {
            val target = i * 0.05f
            lagStill = target - still.filter(target, i * 33L)
            lagAdaptive = target - adaptive.filter(target, i * 33L)
        }
        assertTrue(lagAdaptive < lagStill)
    }

    @Test
    fun outOfOrderTimestampKeepsLastValue() {
        val filter = OneEuroFilter(minCutoffHz = 1f, beta = 0f)
        filter.filter(0.2f, 100)
        assertEquals(0.2f, filter.filter(0.9f, 100))
    }
}
