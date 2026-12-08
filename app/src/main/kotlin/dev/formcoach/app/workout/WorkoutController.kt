package dev.formcoach.app.workout

import android.os.SystemClock
import dev.formcoach.app.pose.PoseState
import dev.formcoach.domain.exercise.Exercise
import dev.formcoach.domain.session.Cue
import dev.formcoach.domain.session.SessionState
import dev.formcoach.domain.session.WorkoutSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/** Feeds poses into the selected exercise; picking another exercise starts a fresh session. */
class WorkoutController(
    private val poses: StateFlow<PoseState>,
    private val onCue: (Cue) -> Unit,
    scope: CoroutineScope,
) {
    private val _exercise = MutableStateFlow(Exercise.PUSH_UP)
    private val _session = MutableStateFlow(SessionState())

    val exercise: StateFlow<Exercise> = _exercise.asStateFlow()
    val session: StateFlow<SessionState> = _session.asStateFlow()

    init {
        scope.launch(Dispatchers.Default) {
            _exercise.collectLatest { track(it) }
        }
    }

    fun select(exercise: Exercise) {
        _exercise.value = exercise
    }

    private suspend fun track(exercise: Exercise) {
        val analyzer = exercise.newAnalyzer()
        val session = WorkoutSession()
        _session.value = session.state
        poses.collect { pose ->
            val frame = pose.frame
            // Same clock as the pose timestamps, so rest time adds up across both.
            val cues = if (frame != null) {
                session.onFrame(analyzer.analyze(frame), frame.timestampMs)
            } else {
                session.onIdle(SystemClock.uptimeMillis())
            }
            cues.forEach(onCue)
            _session.value = session.state
        }
    }
}
