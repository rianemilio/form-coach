package dev.formcoach.domain.perf

import kotlin.test.Test
import kotlin.test.assertEquals

class FpsMeterTest {
    @Test
    fun steadyThirtyFps() {
        val meter = FpsMeter()
        var fps = 0f
        for (i in 0..60) fps = meter.onFrame(i * 1000L / 30)
        assertEquals(30f, fps, 1f)
    }

    @Test
    fun onlyTheLastSecondCounts() {
        val meter = FpsMeter()
        for (i in 0..30) meter.onFrame(i * 1000L / 30)
        var fps = 0f
        for (i in 1..20) fps = meter.onFrame(1000L + i * 100L)
        assertEquals(10f, fps, 0.5f)
    }
}
