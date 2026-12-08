package dev.formcoach.app.camera

import android.content.Context
import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.lifecycle.LifecycleOwner
import java.util.concurrent.Executor

// The pose model downsizes to 256x256 anyway; larger frames only cost time.
private val ANALYSIS_SIZE = Size(640, 480)

fun createCameraController(
    context: Context,
    analyzerExecutor: Executor,
    analyzer: ImageAnalysis.Analyzer,
): LifecycleCameraController = LifecycleCameraController(context).apply {
    setEnabledUseCases(CameraController.IMAGE_ANALYSIS)
    cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
    isPinchToZoomEnabled = false
    imageAnalysisBackpressureStrategy = ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
    imageAnalysisOutputImageFormat = ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888
    imageAnalysisResolutionSelector = ResolutionSelector.Builder()
        .setResolutionStrategy(
            ResolutionStrategy(
                ANALYSIS_SIZE,
                ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER,
            ),
        )
        .build()
    setImageAnalysisAnalyzer(analyzerExecutor, analyzer)
}

/**
 * Keeps the camera at its widest zoom, so devices that expose an
 * ultrawide lens through zoom ratios below 1x use it, and reports the
 * current ratio.
 */
fun LifecycleCameraController.keepWidestZoom(owner: LifecycleOwner, onZoom: (Float) -> Unit) {
    zoomState.observe(owner) { state ->
        if (state.zoomRatio > state.minZoomRatio) setZoomRatio(state.minZoomRatio)
        onZoom(state.zoomRatio)
    }
}
