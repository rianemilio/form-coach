package dev.formcoach.domain.pose

import kotlin.test.Test
import kotlin.test.assertEquals

class PoseSmootherTest {
    private fun frame(t: Long, x: Float) = PoseFrame(t, listOf(Landmark(x, 0.5f, 0f, 1f)), aspectRatio = 1f)

    @Test
    fun keepsVisibilityAndTimestamp() {
        val smoothed = PoseSmoother().smooth(frame(10, 0.3f))
        assertEquals(10, smoothed.timestampMs)
        assertEquals(1f, smoothed.landmarks.single().visibility)
    }

    @Test
    fun resetStartsFreshFromNextFrame() {
        val smoother = PoseSmoother()
        smoother.smooth(frame(0, 0.1f))
        smoother.reset()
        assertEquals(0.9f, smoother.smooth(frame(33, 0.9f)).landmarks.single().x)
    }
}
