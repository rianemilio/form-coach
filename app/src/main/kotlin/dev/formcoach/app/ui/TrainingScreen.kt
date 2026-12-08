package dev.formcoach.app.ui

import androidx.camera.core.CameraSelector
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
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.formcoach.app.camera.createCameraController
import dev.formcoach.app.camera.frameRotationDegrees
import dev.formcoach.app.camera.keepWidestZoom
import dev.formcoach.app.feedback.VoiceCoach
import dev.formcoach.app.pose.PoseEngine
import dev.formcoach.app.recording.FrameRecorder
import dev.formcoach.app.recording.shareRecording
import dev.formcoach.app.workout.WorkoutController

/** Wires camera, pose engine, coach and recorder together; [TrainingLayout] draws them. */
@Composable
fun TrainingScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val recorder = remember { FrameRecorder(context) }
    val engine = remember { PoseEngine(context, recorder::record) }
    val cameraController = remember { createCameraController(context, engine.executor, engine) }
    val voice = remember { VoiceCoach(context) }
    val scope = rememberCoroutineScope()
    val workout = remember { WorkoutController(engine.state, voice::say, scope) }
    var frontFacing by remember { mutableStateOf(true) }
    var zoomRatio by remember { mutableFloatStateOf(1f) }
    var recording by remember { mutableStateOf(false) }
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
            recorder.stop()
        }
    }

    TrainingLayout(
        cameraController = cameraController,
        pose = engine.state.collectAsState().value,
        session = workout.session.collectAsState().value,
        exercise = workout.exercise.collectAsState().value,
        frontFacing = frontFacing,
        zoomRatio = zoomRatio,
        recording = recording,
        onSelectExercise = workout::select,
        onSwitchCamera = {
            frontFacing = !frontFacing
            cameraController.cameraSelector =
                if (frontFacing) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
        },
        onToggleRecording = {
            if (recording) recorder.stop()?.let { shareRecording(context, it) } else recorder.start(workout.exercise.value)
            recording = !recording
        },
    )
}
