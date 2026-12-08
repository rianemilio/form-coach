package dev.formcoach.domain.perf

import kotlin.test.Test
import kotlin.test.assertEquals

class ModelTierPolicyTest {
    private fun downgradesAt(fps: Int, durationMs: Long = 6_000): Int {
        val policy = ModelTierPolicy()
        val intervalMs = 1000L / fps
        return (0..durationMs / intervalMs).count { policy.shouldDowngrade(it * intervalMs) }
    }

    @Test
    fun slowDeviceIsDowngradedOnce() {
        assertEquals(1, downgradesAt(fps = 8))
    }

    @Test
    fun fastDeviceKeepsFullModel() {
        assertEquals(0, downgradesAt(fps = 30))
    }

    @Test
    fun slowWarmupAloneDoesNotDowngrade() {
        val policy = ModelTierPolicy()
        // Two slow warm-up frames, then a steady 30 fps.
        val timestamps = listOf(0L, 600L) + (1000L..5000L step 33L)
        assertEquals(0, timestamps.count { policy.shouldDowngrade(it) })
    }
}
