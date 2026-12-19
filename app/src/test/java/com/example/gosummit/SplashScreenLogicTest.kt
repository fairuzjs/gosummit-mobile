package com.example.gosummit

import androidx.compose.ui.geometry.Rect
import com.example.gosummit.core.navigation.HeroTransitionCoordinator
import com.example.gosummit.core.navigation.SplashPhase
import com.example.gosummit.core.navigation.interpolateHeroRect
import com.example.gosummit.feature.splash.ui.SPLASH_COORDINATES_LABEL
import com.example.gosummit.feature.splash.ui.SPLASH_HERO_FLIGHT_DURATION_MS
import com.example.gosummit.feature.splash.ui.SPLASH_INITIAL_SETTLE_DELAY_MS
import com.example.gosummit.feature.splash.ui.SPLASH_STAGE1_DURATION_MS
import com.example.gosummit.feature.splash.ui.calculateChronographHeadingDegrees
import com.example.gosummit.feature.splash.ui.computeCompassRidgefoldTimeline
import com.example.gosummit.feature.splash.ui.formatAltimeterElevation
import com.example.gosummit.feature.splash.ui.formatChronographHeading
import com.example.gosummit.feature.splash.ui.resolveSplashStage1DurationMs
import com.example.gosummit.feature.splash.ui.resolveSplashTotalDurationMs
import com.example.gosummit.feature.splash.ui.resolveStaticEmblemAlpha
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SplashScreenLogicTest {

    @Test
    fun resolveSplashTotalDuration_isExactlyThreeSeconds() {
        assertEquals(SPLASH_STAGE1_DURATION_MS, resolveSplashStage1DurationMs())
        assertEquals(
            SPLASH_INITIAL_SETTLE_DELAY_MS + SPLASH_STAGE1_DURATION_MS + SPLASH_HERO_FLIGHT_DURATION_MS,
            resolveSplashTotalDurationMs()
        )
        assertEquals(3000L, resolveSplashTotalDurationMs())
    }

    @Test
    fun formatAltimeterElevation_formatsIndonesianThousandsAndClampsBounds() {
        assertEquals("0", formatAltimeterElevation(-0.2f))
        assertEquals("0", formatAltimeterElevation(0f))
        assertEquals("3.726", formatAltimeterElevation(1f))
        assertEquals("3.726", formatAltimeterElevation(1.4f))
    }

    @Test
    fun chronographHeading_sweepsAndLocksAtTrueNorth() {
        assertEquals(0, calculateChronographHeadingDegrees(0f))
        assertEquals(180, calculateChronographHeadingDegrees(0.5f))
        assertEquals(0, calculateChronographHeadingDegrees(1f))
        assertEquals("180° N", formatChronographHeading(0.5f))
        assertEquals("000° N", formatChronographHeading(1f))
        assertEquals("08°24'S  116°27'E", SPLASH_COORDINATES_LABEL)
    }

    @Test
    fun computeCompassRidgefoldTimeline_interlocksDialSweepOrigamiFoldAndLockup() {
        val t0 = computeCompassRidgefoldTimeline(0f)
        assertFalse(t0.isNorthLocked)
        assertEquals(0f, t0.leftFacetFold, 0.001f)
        assertEquals(0f, t0.rightFacetFold, 0.001f)
        assertEquals(0f, t0.crestFacetFold, 0.001f)
        assertEquals(0f, t0.wordmarkRevealProgress, 0.001f)
        assertEquals(0f, t0.coordinatesRevealProgress, 0.001f)
        assertEquals(1f, t0.dialDimFactor, 0.001f)

        // Act 1 (0.25 -> 600ms): bezel expanding, horizon extended, wireframe rising, facets not folded yet
        val tAct1 = computeCompassRidgefoldTimeline(0.25f)
        assertFalse(tAct1.isNorthLocked)
        assertTrue(tAct1.dialExpandProgress > 0.8f)
        assertEquals(1f, tAct1.horizonExtendProgress, 0.001f)
        assertTrue(tAct1.wireframeRisePrimary > 0.4f)
        assertEquals(0f, tAct1.leftFacetFold, 0.001f)

        // Act 2 (0.55 -> 1320ms): True-North locked, origami facets folding sequentially (left > right > crest)
        val tAct2 = computeCompassRidgefoldTimeline(0.55f)
        assertTrue(tAct2.isNorthLocked)
        assertTrue(tAct2.leftFacetFold > tAct2.rightFacetFold)
        assertTrue(tAct2.rightFacetFold > tAct2.crestFacetFold)
        assertTrue(tAct2.crestFacetFold > 0f)

        // Act 3 (0.80 -> 1920ms): facets complete, crystal glint active, wordmark & coordinates revealing
        val tAct3 = computeCompassRidgefoldTimeline(0.80f)
        assertEquals(1f, tAct3.leftFacetFold, 0.001f)
        assertEquals(1f, tAct3.rightFacetFold, 0.001f)
        assertEquals(1f, tAct3.crestFacetFold, 0.001f)
        assertTrue(tAct3.crystalGlintProgress in 0.5f..0.95f)
        assertTrue(tAct3.beaconPopProgress > 0.7f)
        assertTrue(tAct3.wordmarkRevealProgress > 0.5f)
        assertTrue(tAct3.coordinatesRevealProgress > 0.2f)
        assertTrue(tAct3.dialDimFactor < 0.85f)

        // End of Stage 1 (1.0 -> 2400ms): completely settled for Hero Flight
        val tEnd = computeCompassRidgefoldTimeline(1f)
        assertTrue(tEnd.isNorthLocked)
        assertEquals(1f, tEnd.leftFacetFold, 0.0001f)
        assertEquals(1f, tEnd.rightFacetFold, 0.0001f)
        assertEquals(1f, tEnd.crestFacetFold, 0.0001f)
        assertEquals(1f, tEnd.swooshMorphProgress, 0.0001f)
        assertEquals(1f, tEnd.altimeterProgress, 0.0001f)
        assertEquals(1f, tEnd.wordmarkRevealProgress, 0.0001f)
        assertEquals(1f, tEnd.coordinatesRevealProgress, 0.0001f)
        assertEquals(1f, tEnd.footerRevealProgress, 0.0001f)
        assertEquals(0.44f, tEnd.dialDimFactor, 0.01f)
    }

    @Test
    fun interpolateHeroRect_lerpsSourceToTarget() {
        val src = Rect(100f, 200f, 204f, 304f)
        val dst = Rect(24f, 50f, 72f, 98f)

        assertEquals(src, interpolateHeroRect(src, dst, 0f))
        assertEquals(dst, interpolateHeroRect(src, dst, 1f))

        val mid = interpolateHeroRect(src, dst, 0.5f)
        assertEquals(62f, mid.left, 0.01f)
        assertEquals(125f, mid.top, 0.01f)
    }

    @Test
    fun heroTransitionCoordinator_managesVisibilityAndRevealAcrossPhases() {
        val coordinator = HeroTransitionCoordinator()

        assertEquals(SplashPhase.RUNNING, coordinator.phase)
        assertTrue(coordinator.shouldHideDestinationHeroLogo)
        assertFalse(coordinator.shouldShowBottomBar)
        assertEquals(0f, coordinator.destinationRevealFraction(0.3f, 0.9f), 0.001f)

        coordinator.phase = SplashPhase.HERO_FLIGHT
        coordinator.heroFlightProgress = 0.60f
        assertTrue(coordinator.shouldHideDestinationHeroLogo)
        assertTrue(coordinator.shouldShowBottomBar)
        assertEquals(0.5f, coordinator.destinationRevealFraction(0.3f, 0.9f), 0.001f)

        coordinator.heroFlightProgress = 0.96f
        assertFalse(coordinator.shouldHideDestinationHeroLogo)

        coordinator.phase = SplashPhase.COMPLETED
        assertFalse(coordinator.shouldHideDestinationHeroLogo)
        assertTrue(coordinator.shouldShowBottomBar)
        assertEquals(1f, coordinator.destinationRevealFraction(0.3f, 0.9f), 0.001f)
    }

    @Test
    fun staticSplashEmblem_remainsHiddenAfterHeroFlightAndCompletion() {
        assertEquals(1f, resolveStaticEmblemAlpha(SplashPhase.RUNNING), 0.0001f)
        assertEquals(0f, resolveStaticEmblemAlpha(SplashPhase.HERO_FLIGHT), 0.0001f)
        assertEquals(0f, resolveStaticEmblemAlpha(SplashPhase.COMPLETED), 0.0001f)
    }
}
