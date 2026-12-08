package dev.formcoach.domain.pose

/** BlazePose landmark indices used by the exercise rules. */
object BodyPart {
    const val LEFT_SHOULDER = 11
    const val RIGHT_SHOULDER = 12
    const val LEFT_ELBOW = 13
    const val RIGHT_ELBOW = 14
    const val LEFT_WRIST = 15
    const val RIGHT_WRIST = 16
    const val LEFT_HIP = 23
    const val RIGHT_HIP = 24
    const val LEFT_KNEE = 25
    const val RIGHT_KNEE = 26
    const val LEFT_ANKLE = 27
    const val RIGHT_ANKLE = 28
    const val LEFT_HEEL = 29
    const val RIGHT_HEEL = 30
    const val LEFT_FOOT = 31
    const val RIGHT_FOOT = 32
}

/** The joints of one body side, for rules that read the body in profile. */
enum class Side(
    val shoulder: Int,
    val elbow: Int,
    val wrist: Int,
    val hip: Int,
    val knee: Int,
    val ankle: Int,
    val heel: Int,
    val foot: Int,
) {
    LEFT(
        BodyPart.LEFT_SHOULDER, BodyPart.LEFT_ELBOW, BodyPart.LEFT_WRIST, BodyPart.LEFT_HIP,
        BodyPart.LEFT_KNEE, BodyPart.LEFT_ANKLE, BodyPart.LEFT_HEEL, BodyPart.LEFT_FOOT,
    ),
    RIGHT(
        BodyPart.RIGHT_SHOULDER, BodyPart.RIGHT_ELBOW, BodyPart.RIGHT_WRIST, BodyPart.RIGHT_HIP,
        BodyPart.RIGHT_KNEE, BodyPart.RIGHT_ANKLE, BodyPart.RIGHT_HEEL, BodyPart.RIGHT_FOOT,
    ),
}

/** Below this, MediaPipe is guessing where the joint is. */
const val MIN_VISIBILITY = 0.5f

/** Landmark position with x rescaled so distances and angles match the picture. */
fun PoseFrame.point(index: Int): Point = landmarks[index].let { Point(it.x * aspectRatio, it.y) }

fun PoseFrame.midpoint(a: Int, b: Int): Point = midpoint(point(a), point(b))

fun PoseFrame.isVisible(vararg indices: Int): Boolean =
    indices.all { landmarks[it].visibility >= MIN_VISIBILITY }

/** The side turned toward the camera: the one whose joints are seen more confidently. */
fun PoseFrame.nearSide(): Side =
    if (sideVisibility(Side.LEFT) >= sideVisibility(Side.RIGHT)) Side.LEFT else Side.RIGHT

private fun PoseFrame.sideVisibility(side: Side): Float =
    listOf(side.shoulder, side.elbow, side.wrist, side.hip, side.knee, side.ankle)
        .sumOf { landmarks[it].visibility.toDouble() }
        .toFloat()
