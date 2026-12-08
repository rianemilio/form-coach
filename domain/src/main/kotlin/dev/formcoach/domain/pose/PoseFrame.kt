package dev.formcoach.domain.pose

/**
 * One body landmark. [x] and [y] are normalized (0..1) to the upright,
 * unmirrored camera frame; [z] is depth relative to the hips.
 */
data class Landmark(val x: Float, val y: Float, val z: Float, val visibility: Float)

/**
 * The landmarks detected in one camera frame. [aspectRatio] (width over
 * height) is needed because x and y are normalized on different scales.
 */
data class PoseFrame(val timestampMs: Long, val landmarks: List<Landmark>, val aspectRatio: Float)
