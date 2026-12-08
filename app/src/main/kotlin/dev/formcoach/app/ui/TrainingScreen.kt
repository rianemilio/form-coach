package dev.formcoach.app.ui

import androidx.camera.core.CameraSelector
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.formcoach.app.R
import dev.formcoach.app.camera.createCameraController
import dev.formcoach.app.camera.frameRotationDegrees
import dev.formcoach.app.camera.keepWidestZoom
import dev.formcoach.app.feedback.VoiceCoach
import dev.formcoach.app.pose.PoseEngine
import dev.formcoach.app.workout.WorkoutController

@Composable
fun TrainingScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val engine = remember { PoseEngine(context) }
    val cameraController = remember { createCameraController(context, engine.executor, engine) }
    val voice = remember { VoiceCoach(context) }
    val scope = rememberCoroutineScope()
    val workout = remember { WorkoutController(engine.state, voice::say, scope) }
    var frontFacing by remember { mutableStateOf(true) }
    var zoomRatio by remember { mutableFloatStateOf(1f) }
    val pose by engine.state.collectAsState()
    val exercise by workout.exercise.collectAsState()
    val session by workout.session.collectAsState()
    val displayRotation = rememberDisplayRotationDegrees()

    LaunchedEffect(frontFacing, displayRotation) {
        engine.frameRotationDegrees = frameRotationDegrees(context, frontFacing, displayRotation)
    }
    DisposableEffect(lifecycleOwner) {
        cameraController.bindToLifecycle(lifecycleOwner)
        cameraController.keepWidestZoom(lifecycleOwner) { zoomRatio = it }
        onDispose {
            cameraController.clearImageAnalysisAnalyzer()
            cameraController.unbind()
            engine.close()
            voice.shutdown()
        }
    }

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
        SkeletonOverlay(
            pose,
            mirrored = frontFacing,
            warning = session.issues.isNotEmpty(),
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            modifier = Modifier.fillMaxWidth().safeDrawingPadding().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                DebugHud(pose, zoomRatio)
                ExercisePicker(exercise, workout::select)
            }
            IssueBanner(session.issues)
        }
        SessionPanel(session, modifier = Modifier.align(Alignment.BottomStart).safeDrawingPadding().padding(16.dp))
        Button(
            onClick = {
                frontFacing = !frontFacing
                cameraController.cameraSelector =
                    if (frontFacing) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
            },
            modifier = Modifier.align(Alignment.BottomEnd).safeDrawingPadding().padding(16.dp),
        ) {
            Text(stringResource(R.string.switch_camera))
        }
    }
}
