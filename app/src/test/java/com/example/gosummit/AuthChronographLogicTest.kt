package com.example.gosummit

import com.example.gosummit.feature.auth.ui.AUTH_COMPASS_ARC_PERIOD_SEC
import com.example.gosummit.feature.auth.ui.AUTH_COMPASS_BEZEL_PERIOD_SEC
import com.example.gosummit.feature.auth.ui.AUTH_COMPASS_IMPULSE_DEGREES
import com.example.gosummit.feature.auth.ui.AUTH_COMPASS_INNER_PERIOD_SEC
import com.example.gosummit.feature.auth.ui.AUTH_RIDGE_DYNAMIC_TEMPO
import com.example.gosummit.feature.auth.ui.AUTH_RIDGE_REGISTER_DIM_FACTOR
import com.example.gosummit.feature.auth.ui.AUTH_RIDGE_SUBTLE_INTENSITY
import com.example.gosummit.feature.auth.ui.AuthCompassAngles
import com.example.gosummit.feature.auth.ui.advanceAuthCompassAngles
import com.example.gosummit.feature.auth.ui.advanceAuthRidgeClock
import com.example.gosummit.feature.auth.ui.computeTopCrownCenter
import com.example.gosummit.feature.auth.ui.effectiveAuthRidgeIntensity
import com.example.gosummit.feature.auth.ui.normalizeDegrees
import com.example.gosummit.feature.auth.ui.sampleRidgePolyline
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthChronographLogicTest {

    @Test
    fun luxuryTempoPreset_usesSlowHorologicalPeriodsAndFortyFiveDegreeImpulse() {
        assertEquals(48f, AUTH_COMPASS_BEZEL_PERIOD_SEC, 0.001f)
        assertEquals(32f, AUTH_COMPASS_INNER_PERIOD_SEC, 0.001f)
        assertEquals(16f, AUTH_COMPASS_ARC_PERIOD_SEC, 0.001f)
        assertEquals(45f, AUTH_COMPASS_IMPULSE_DEGREES, 0.001f)
    }

    @Test
    fun topCrownCenter_isHorizontallyCenteredSymmetrically() {
        val center = computeTopCrownCenter(width = 400f, topOffsetPx = -36f)
        assertEquals(200f, center.x, 0.001f)
        assertEquals(-36f, center.y, 0.001f)
    }

    @Test
    fun advanceAuthCompassAngles_rotatesBezelAndArcClockwiseAndInnerCounterClockwise() {
        val start = AuthCompassAngles(bezelDeg = 10f, innerDeg = 20f, arcDeg = 30f)
        val next = advanceAuthCompassAngles(start, dtSeconds = 0.04f)

        assertTrue(next.bezelDeg > start.bezelDeg)
        assertTrue(next.innerDeg < start.innerDeg)
        assertTrue(next.arcDeg > start.arcDeg)

        // Clamps oversized frame spikes to 50ms max
        val spike = advanceAuthCompassAngles(start, dtSeconds = 2.0f)
        val clamped = advanceAuthCompassAngles(start, dtSeconds = 0.05f)
        assertEquals(clamped.bezelDeg, spike.bezelDeg, 0.0001f)
        assertEquals(clamped.innerDeg, spike.innerDeg, 0.0001f)
        assertEquals(clamped.arcDeg, spike.arcDeg, 0.0001f)
    }

    @Test
    fun normalizeDegrees_wrapsNegativeAndOverflowAnglesCleanly() {
        assertEquals(0f, normalizeDegrees(360f), 0.0001f)
        assertEquals(350f, normalizeDegrees(-10f), 0.0001f)
        assertEquals(25f, normalizeDegrees(385f), 0.0001f)
    }

    @Test
    fun lowerRidgePreset_usesSubtleIntensityAndDynamicTempo() {
        assertEquals(0.68f, AUTH_RIDGE_SUBTLE_INTENSITY, 0.001f)
        assertEquals(1.65f, AUTH_RIDGE_DYNAMIC_TEMPO, 0.001f)
        assertEquals(0.68f, effectiveAuthRidgeIntensity(isRegisterMode = false), 0.001f)
        assertEquals(
            0.68f * AUTH_RIDGE_REGISTER_DIM_FACTOR,
            effectiveAuthRidgeIntensity(isRegisterMode = true),
            0.001f
        )
    }

    @Test
    fun advanceAuthRidgeClock_appliesDynamicTempoAndClampsFrameSpikes() {
        val step = advanceAuthRidgeClock(currentSec = 1.0f, dtSeconds = 0.02f)
        assertEquals(1.0f + 0.02f * AUTH_RIDGE_DYNAMIC_TEMPO, step, 0.0001f)

        val spike = advanceAuthRidgeClock(currentSec = 2.0f, dtSeconds = 3.0f)
        val clamped = advanceAuthRidgeClock(currentSec = 2.0f, dtSeconds = 0.05f)
        assertEquals(clamped, spike, 0.0001f)
    }

    @Test
    fun sampleRidgePolyline_interpolatesStartMidpointAndEndAccurately() {
        val xs = floatArrayOf(0f, 100f, 200f)
        val ys = floatArrayOf(100f, 0f, 100f)
        val seg = kotlin.math.hypot(100f, 100f)
        val cumLens = floatArrayOf(0f, seg, seg * 2f)

        val start = sampleRidgePolyline(xs, ys, cumLens, seg * 2f, 0f)
        val peak = sampleRidgePolyline(xs, ys, cumLens, seg * 2f, 0.5f)
        val end = sampleRidgePolyline(xs, ys, cumLens, seg * 2f, 1f)

        assertEquals(0f, start.x, 0.01f)
        assertEquals(100f, start.y, 0.01f)
        assertEquals(100f, peak.x, 0.01f)
        assertEquals(0f, peak.y, 0.01f)
        assertEquals(200f, end.x, 0.01f)
        assertEquals(100f, end.y, 0.01f)
    }
}
