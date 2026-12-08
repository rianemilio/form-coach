package dev.formcoach.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import dev.formcoach.app.pose.PoseState
import dev.formcoach.domain.pose.Landmark
import kotlin.math.max

private const val MIN_VISIBILITY = 0.5f
private val BoneColor = Color(0xFF4DD0E1)
private val JointColor = Color.White

/**
 * Draws the detected skeleton over a camera preview that uses
 * FILL_CENTER scaling. [mirrored] matches the front camera preview.
 */
@Composable
fun SkeletonOverlay(state: PoseState, mirrored: Boolean, modifier: Modifier = Modifier) {
    val landmarks = state.frame?.landmarks ?: return
    if (state.imageWidth == 0 || state.imageHeight == 0) return

    Canvas(modifier) {
        val toScreen = { l: Landmark ->
            mapFillCenter(l, size, state.imageWidth, state.imageHeight, mirrored)
        }
        for (connection in PoseLandmarker.POSE_LANDMARKS) {
            val start = landmarks[connection.start()]
            val end = landmarks[connection.end()]
            if (start.visibility < MIN_VISIBILITY || end.visibility < MIN_VISIBILITY) continue
            drawLine(BoneColor, toScreen(start), toScreen(end), strokeWidth = 4.dp.toPx())
        }
        for (landmark in landmarks) {
            if (landmark.visibility < MIN_VISIBILITY) continue
            drawCircle(JointColor, radius = 4.dp.toPx(), center = toScreen(landmark))
        }
    }
}

private fun mapFillCenter(
    landmark: Landmark,
    canvas: Size,
    imageWidth: Int,
    imageHeight: Int,
    mirrored: Boolean,
): Offset {
    val scale = max(canvas.width / imageWidth, canvas.height / imageHeight)
    val offsetX = (canvas.width - imageWidth * scale) / 2
    val offsetY = (canvas.height - imageHeight * scale) / 2
    val x = if (mirrored) 1f - landmark.x else landmark.x
    return Offset(x * imageWidth * scale + offsetX, landmark.y * imageHeight * scale + offsetY)
}
