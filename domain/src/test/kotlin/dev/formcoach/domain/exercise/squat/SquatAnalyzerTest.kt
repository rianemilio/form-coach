package dev.formcoach.domain.exercise.squat

import dev.formcoach.domain.exercise.FormIssue
import dev.formcoach.domain.exercise.RepResult
import dev.formcoach.domain.frontal
import dev.formcoach.domain.pose.Point
import dev.formcoach.domain.pose.Side
import dev.formcoach.domain.profile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SquatAnalyzerTest {
    /** Profile with the shin fixed (knee 0.7, ankle 0.9); [hipHeight] is in shin lengths. */
    private fun profileSquat(hipHeight: Float, shoulderX: Float = 0.5f, heelY: Float = 0.92f) = profile(
        Side.LEFT,
        mapOf(
            Side::shoulder to Point(shoulderX, 0.7f - hipHeight * 0.2f - 0.3f),
            Side::hip to Point(0.45f, 0.7f - hipHeight * 0.2f),
            Side::knee to Point(0.5f, 0.7f),
            Side::ankle to Point(0.48f, 0.9f),
            Side::heel to Point(0.45f, heelY),
            Side::foot to Point(0.55f, 0.92f),
        ),
    )

    private fun frontSquat(hipHeight: Float, kneeHalfGap: Float = 0.08f) = frontal(
        0.5f,
        mapOf(
            Side::shoulder to (0.1f to 0.7f - hipHeight * 0.2f - 0.3f),
            Side::hip to (0.07f to 0.7f - hipHeight * 0.2f),
            Side::knee to (kneeHalfGap to 0.7f),
            Side::ankle to (0.08f to 0.9f),
        ),
    )

    @Test
    fun deepSquatInProfileIsAFullRep() {
        val analyzer = SquatAnalyzer()
        val reps = listOf(1f, 0.6f, 0.2f, 0.05f, 0.5f, 0.95f).mapNotNull { analyzer.analyze(profileSquat(it)).rep }
        assertEquals(listOf(RepResult.FULL), reps)
    }

    @Test
    fun halfSquatHeadOnIsPartial() {
        val analyzer = SquatAnalyzer()
        val reps = listOf(1f, 0.6f, 0.45f, 0.9f).mapNotNull { analyzer.analyze(frontSquat(it)).rep }
        assertEquals(listOf(RepResult.PARTIAL), reps)
    }

    @Test
    fun uprightSquatIsClean() {
        assertEquals(emptySet(), SquatAnalyzer().analyze(profileSquat(0.5f)).issues)
    }

    @Test
    fun chestDroppingIsFlagged() {
        val result = SquatAnalyzer().analyze(profileSquat(0.3f, shoulderX = 0.95f))
        assertTrue(FormIssue.LEANING_FORWARD in result.issues)
    }

    @Test
    fun liftedHeelIsFlagged() {
        val result = SquatAnalyzer().analyze(profileSquat(0.5f, heelY = 0.85f))
        assertTrue(FormIssue.HEELS_LIFTING in result.issues)
    }

    @Test
    fun kneesCavingInAreFlaggedDuringTheRep() {
        val analyzer = SquatAnalyzer()
        analyzer.analyze(frontSquat(1f))
        val result = analyzer.analyze(frontSquat(0.3f, kneeHalfGap = 0.04f))
        assertEquals(setOf(FormIssue.KNEES_CAVING_IN), result.issues)
    }
}
