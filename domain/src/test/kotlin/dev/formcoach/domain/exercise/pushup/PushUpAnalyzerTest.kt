package dev.formcoach.domain.exercise.pushup

import dev.formcoach.domain.exercise.FormIssue
import dev.formcoach.domain.exercise.HandPlacement
import dev.formcoach.domain.exercise.RepResult
import dev.formcoach.domain.frontal
import dev.formcoach.domain.pose.Point
import dev.formcoach.domain.pose.Side
import dev.formcoach.domain.profile
import dev.formcoach.domain.view.CameraView
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PushUpAnalyzerTest {
    /** Plank in profile, head to the left; the forearm swings around the elbow. */
    private fun plank(elbowAngle: Float = 180f, hipY: Float = 0.5f, wristShiftX: Float = 0f) = profile(
        Side.LEFT,
        mapOf(
            Side::shoulder to Point(0.3f, 0.5f),
            Side::elbow to Point(0.3f, 0.6f),
            Side::wrist to forearmEnd(elbowAngle, wristShiftX),
            Side::hip to Point(0.55f, hipY),
            Side::ankle to Point(0.8f, 0.5f),
        ),
    )

    private fun forearmEnd(elbowAngle: Float, shiftX: Float): Point {
        val radians = Math.toRadians(elbowAngle.toDouble())
        return Point(0.3f + 0.1f * sin(radians).toFloat() + shiftX, 0.6f - 0.1f * cos(radians).toFloat())
    }

    @Test
    fun straightPlankWithHandsUnderShouldersIsClean() {
        val result = PushUpAnalyzer().analyze(plank())
        assertEquals(CameraView.SIDE, result.view)
        assertEquals(emptySet(), result.issues)
        assertEquals(HandPlacement.UNDER_SHOULDERS, result.hands)
    }

    @Test
    fun saggingAndPikedHipsAreFlagged() {
        assertEquals(setOf(FormIssue.HIPS_SAGGING), PushUpAnalyzer().analyze(plank(hipY = 0.56f)).issues)
        assertEquals(setOf(FormIssue.HIPS_TOO_HIGH), PushUpAnalyzer().analyze(plank(hipY = 0.42f)).issues)
    }

    @Test
    fun handsAheadOfShouldersAreFlagged() {
        val result = PushUpAnalyzer().analyze(plank(wristShiftX = -0.06f))
        assertEquals(HandPlacement.FORWARD, result.hands)
        assertTrue(FormIssue.HANDS_TOO_FORWARD in result.issues)
    }

    @Test
    fun fullRepInProfileIsCounted() {
        val analyzer = PushUpAnalyzer()
        val reps = listOf(180f, 140f, 100f, 90f, 130f, 170f).mapNotNull { analyzer.analyze(plank(it)).rep }
        assertEquals(listOf(RepResult.FULL), reps)
    }

    @Test
    fun handsAreNotJudgedMidRep() {
        val analyzer = PushUpAnalyzer()
        analyzer.analyze(plank(180f))
        assertNull(analyzer.analyze(plank(120f)).hands)
    }

    @Test
    fun standingPersonIsNotCountedAsPushUp() {
        val standing = profile(
            Side.LEFT,
            mapOf(
                Side::shoulder to Point(0.5f, 0.3f),
                Side::elbow to Point(0.5f, 0.4f),
                Side::wrist to Point(0.5f, 0.5f),
                Side::hip to Point(0.5f, 0.55f),
                Side::ankle to Point(0.5f, 0.9f),
            ),
        )
        val result = PushUpAnalyzer().analyze(standing)
        assertNull(result.hands)
        assertEquals(emptySet(), result.issues)
    }

    /** Head-on, camera on the floor in front of the head. */
    private fun headOn(handHalfWidth: Float, armHeight: Float = 0.3f, elbowHalfWidth: Float = 0.13f) = frontal(
        0.5f,
        mapOf(
            Side::shoulder to (0.1f to 0.4f),
            Side::elbow to (elbowHalfWidth to 0.4f + armHeight / 2),
            Side::wrist to (handHalfWidth to 0.4f + armHeight),
            Side::hip to (0.08f to 0.45f),
        ),
    )

    @Test
    fun handWidthIsClassifiedHeadOn() {
        assertEquals(HandPlacement.NARROW, PushUpAnalyzer().analyze(headOn(handHalfWidth = 0.07f)).hands)
        assertEquals(HandPlacement.SHOULDER_WIDTH, PushUpAnalyzer().analyze(headOn(handHalfWidth = 0.12f)).hands)
        assertEquals(HandPlacement.WIDE, PushUpAnalyzer().analyze(headOn(handHalfWidth = 0.2f)).hands)
    }

    @Test
    fun flaredElbowsAreFlaggedAtTheBottom() {
        val analyzer = PushUpAnalyzer()
        analyzer.analyze(headOn(0.12f, armHeight = 0.3f))
        val bottom = analyzer.analyze(headOn(0.12f, armHeight = 0.12f, elbowHalfWidth = 0.25f))
        assertTrue(FormIssue.ELBOWS_FLARED in bottom.issues)
    }
}
