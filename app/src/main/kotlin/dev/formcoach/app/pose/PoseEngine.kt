package dev.formcoach.app.pose

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.SystemClock
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.MPImage
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult
import dev.formcoach.domain.perf.FpsMeter
import dev.formcoach.domain.perf.ModelTier
import dev.formcoach.domain.perf.ModelTierPolicy
import dev.formcoach.domain.pose.Landmark
import dev.formcoach.domain.pose.PoseFrame
import dev.formcoach.domain.pose.PoseSmoother
import java.util.concurrent.Executors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Runs MediaPipe pose detection on camera frames. Model creation and
 * detection happen on [executor]; results arrive on MediaPipe's thread,
 * where each unsmoothed frame is also handed to [onRawFrame].
 */
class PoseEngine(context: Context, private val onRawFrame: (PoseFrame) -> Unit) : ImageAnalysis.Analyzer {
    private val appContext = context.applicationContext
    private val tierStore = ModelTierStore(appContext)
    private val smoother = PoseSmoother()
    private val fpsMeter = FpsMeter()
    private val tierPolicy = ModelTierPolicy()
    private val _state = MutableStateFlow(PoseState(tier = tierStore.load()))
    private var landmarker: PoseLandmarker? = null
    private var lastTimestampMs = 0L

    @Volatile private var downgradeRequested = false

    /** Rotation that makes the camera frame upright on the current display. */
    @Volatile var frameRotationDegrees = 0

    val executor = Executors.newSingleThreadExecutor()
    val state: StateFlow<PoseState> = _state.asStateFlow()

    init {
        executor.execute { landmarker = createLandmarker(_state.value.tier) }
    }

    override fun analyze(image: ImageProxy) {
        image.use {
            if (downgradeRequested) switchToLite()
            val detector = landmarker ?: return
            // MediaPipe requires strictly increasing timestamps.
            lastTimestampMs = maxOf(SystemClock.uptimeMillis(), lastTimestampMs + 1)
            detector.detectAsync(BitmapImageBuilder(uprightBitmap(it)).build(), lastTimestampMs)
        }
    }

    fun close() {
        executor.execute { landmarker?.close() }
        executor.shutdown()
    }

    private fun uprightBitmap(image: ImageProxy): Bitmap {
        val bitmap = image.toBitmap()
        val degrees = frameRotationDegrees
        if (degrees == 0) return bitmap
        val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, false)
    }

    private fun switchToLite() {
        downgradeRequested = false
        landmarker?.close()
        tierStore.save(ModelTier.LITE)
        landmarker = createLandmarker(ModelTier.LITE)
    }

    private fun createLandmarker(tier: ModelTier): PoseLandmarker {
        val onGpu = runCatching { buildLandmarker(tier, Delegate.GPU) }
            .onFailure { Log.w(TAG, "GPU delegate unavailable, using CPU", it) }
            .getOrNull()
        val detector = onGpu ?: buildLandmarker(tier, Delegate.CPU)
        _state.update { it.copy(tier = tier, usingGpu = onGpu != null) }
        return detector
    }

    private fun buildLandmarker(tier: ModelTier, delegate: Delegate): PoseLandmarker {
        val baseOptions = BaseOptions.builder()
            .setModelAssetPath("pose_landmarker_${tier.name.lowercase()}.task")
            .setDelegate(delegate)
            .build()
        val options = PoseLandmarker.PoseLandmarkerOptions.builder()
            .setBaseOptions(baseOptions)
            .setRunningMode(RunningMode.LIVE_STREAM)
            .setNumPoses(1)
            .setResultListener(::onResult)
            .setErrorListener { Log.e(TAG, "Pose detection failed", it) }
            .build()
        return PoseLandmarker.createFromOptions(appContext, options)
    }

    private fun onResult(result: PoseLandmarkerResult, input: MPImage) {
        val timestampMs = result.timestampMs()
        val fps = fpsMeter.onFrame(timestampMs)
        if (_state.value.tier == ModelTier.FULL && tierPolicy.shouldDowngrade(timestampMs)) {
            downgradeRequested = true
        }
        val aspectRatio = input.width.toFloat() / input.height
        val raw = result.landmarks().firstOrNull()?.let { landmarks ->
            PoseFrame(timestampMs, landmarks.map { it.toLandmark() }, aspectRatio)
        }
        raw?.let(onRawFrame)
        val frame = raw?.let(smoother::smooth)
        if (frame == null) smoother.reset()
        _state.update {
            it.copy(frame = frame, imageWidth = input.width, imageHeight = input.height, fps = fps)
        }
    }

    private fun NormalizedLandmark.toLandmark() =
        Landmark(x(), y(), z(), visibility().orElse(0f))

    private companion object {
        const val TAG = "PoseEngine"
    }
}
