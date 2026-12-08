package dev.formcoach.app.ui

import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import dev.formcoach.app.R
import dev.formcoach.app.pose.PoseState
import dev.formcoach.domain.exercise.Exercise
import dev.formcoach.domain.session.SessionState

@Composable
fun TrainingLayout(
    cameraController: LifecycleCameraController,
    pose: PoseState,
    session: SessionState,
    exercise: Exercise,
    frontFacing: Boolean,
    zoomRatio: Float,
    recording: Boolean,
    onSelectExercise: (Exercise) -> Unit,
    onSwitchCamera: () -> Unit,
    onToggleRecording: () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        AndroidView(
            factory = {
                PreviewView(it).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    controller = cameraController
                }
            },
            modifier = Modifier.fillMaxSize(),
        )
        SkeletonOverlay(pose, frontFacing, warning = session.issues.isNotEmpty(), modifier = Modifier.fillMaxSize())
        Column(
            modifier = Modifier.fillMaxWidth().safeDrawingPadding().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                DebugHud(pose, zoomRatio)
                ExercisePicker(exercise, onSelectExercise)
            }
            IssueBanner(session.issues)
        }
        SessionPanel(session, modifier = Modifier.align(Alignment.BottomStart).safeDrawingPadding().padding(16.dp))
        CameraControls(
            recording,
            onSwitchCamera,
            onToggleRecording,
            modifier = Modifier.align(Alignment.BottomEnd).safeDrawingPadding().padding(16.dp),
        )
    }
}

@Composable
private fun CameraControls(
    recording: Boolean,
    onSwitchCamera: () -> Unit,
    onToggleRecording: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.End) {
        Button(
            onClick = onToggleRecording,
            colors = if (recording) ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)) else ButtonDefaults.buttonColors(),
        ) {
            Text(stringResource(if (recording) R.string.record_stop else R.string.record_start))
        }
        Button(onClick = onSwitchCamera) {
            Text(stringResource(R.string.switch_camera))
        }
    }
}
