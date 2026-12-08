package dev.formcoach.domain

import dev.formcoach.domain.pose.Landmark
import dev.formcoach.domain.pose.Point
import dev.formcoach.domain.pose.PoseFrame
import dev.formcoach.domain.pose.Side

private const val LANDMARK_COUNT = 33

/** A pose where only [joints] are visible; every other landmark is hidden at the origin. */
fun pose(joints: Map<Int, Point>, timestampMs: Long = 0, hidden: Map<Int, Point> = emptyMap()): PoseFrame {
    val landmarks = List(LANDMARK_COUNT) { index ->
        joints[index]?.let { Landmark(it.x, it.y, 0f, 1f) }
            ?: hidden[index]?.let { Landmark(it.x, it.y, 0f, 0.2f) }
            ?: Landmark(0f, 0f, 0f, 0f)
    }
    return PoseFrame(timestampMs, landmarks, aspectRatio = 1f)
}

/** Body in profile: the near side is seen, the far side overlaps it but is occluded. */
fun profile(near: Side, joints: Map<Side.() -> Int, Point>, timestampMs: Long = 0): PoseFrame {
    val far = if (near == Side.LEFT) Side.RIGHT else Side.LEFT
    return pose(
        joints = joints.mapKeys { (joint, _) -> near.joint() },
        hidden = joints.mapKeys { (joint, _) -> far.joint() },
        timestampMs = timestampMs,
    )
}

/** Body seen head-on, mirrored around [centerX]: [halfWidths] says how far each joint pair sits from the center. */
fun frontal(centerX: Float, joints: Map<Side.() -> Int, Pair<Float, Float>>, timestampMs: Long = 0): PoseFrame {
    val points = buildMap {
        for ((joint, offsetAndY) in joints) {
            val (halfWidth, y) = offsetAndY
            put(Side.LEFT.joint(), Point(centerX + halfWidth, y))
            put(Side.RIGHT.joint(), Point(centerX - halfWidth, y))
        }
    }
    return pose(points, timestampMs)
}
