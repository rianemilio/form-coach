package dev.formcoach.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.formcoach.app.pose.PoseState

/** Performance readout used to validate the adaptive setup on real devices. */
@Composable
fun DebugHud(state: PoseState, zoomRatio: Float, modifier: Modifier = Modifier) {
    val delegate = if (state.usingGpu) "GPU" else "CPU"
    val text = "%.0f fps · %s · %s · %.1fx".format(state.fps, state.tier, delegate, zoomRatio)
    Text(
        text = text,
        color = Color.White,
        style = MaterialTheme.typography.labelMedium,
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.5f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}
