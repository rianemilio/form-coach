package dev.formcoach.app.pose

import dev.formcoach.domain.perf.ModelTier
import dev.formcoach.domain.pose.PoseFrame

/** What the UI needs from the pose engine; image size is upright. */
data class PoseState(
    val frame: PoseFrame? = null,
    val imageWidth: Int = 0,
    val imageHeight: Int = 0,
    val fps: Float = 0f,
    val tier: ModelTier = ModelTier.FULL,
    val usingGpu: Boolean = false,
)
