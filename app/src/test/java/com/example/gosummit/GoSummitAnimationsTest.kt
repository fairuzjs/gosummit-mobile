package com.example.gosummit

import com.example.gosummit.core.common.computeAnimatedIntCountUp
import com.example.gosummit.core.common.computeBookingStepConnectorProgress
import com.example.gosummit.core.common.computeHeroParallaxOffsetPx
import com.example.gosummit.core.common.formatNotificationBadgeCount
import com.example.gosummit.core.common.resolveCounterSlideDirection
import com.example.gosummit.core.navigation.computeBottomBarScrubPosition
import com.example.gosummit.core.navigation.computeSpotlightVelocityTiltDegrees
import com.example.gosummit.core.navigation.resolveBottomBarReleaseTarget
import com.example.gosummit.core.navigation.resolvePagerPageAndOffsetFraction
import org.junit.Assert.assertEquals
import org.junit.Test

class GoSummitAnimationsTest {

    @Test
    fun resolveCounterSlideDirection_returnsExpectedSignForIncrementDecrementAndEqual() {
        assertEquals(1, resolveCounterSlideDirection(initialCount = 2, targetCount = 5))
        assertEquals(-1, resolveCounterSlideDirection(initialCount = 5, targetCount = 2))
        assertEquals(0, resolveCounterSlideDirection(initialCount = 4, targetCount = 4))
    }

    @Test
    fun formatNotificationBadgeCount_capsAboveNineAndClampsNegatives() {
        assertEquals("0", formatNotificationBadgeCount(-3))
        assertEquals("0", formatNotificationBadgeCount(0))
        assertEquals("1", formatNotificationBadgeCount(1))
        assertEquals("9", formatNotificationBadgeCount(9))
        assertEquals("9+", formatNotificationBadgeCount(10))
        assertEquals("9+", formatNotificationBadgeCount(42))
    }

    @Test
    fun computeHeroParallaxOffsetPx_returnsZeroDuringTransitionAndClampsScrollOffset() {
        assertEquals(
            0f,
            computeHeroParallaxOffsetPx(scrollPx = 120, maxOffsetPx = 150f, isHeroTransitionActive = true),
            0.001f
        )
        assertEquals(
            0f,
            computeHeroParallaxOffsetPx(scrollPx = -10, maxOffsetPx = 150f, isHeroTransitionActive = false),
            0.001f
        )
        assertEquals(
            32f,
            computeHeroParallaxOffsetPx(scrollPx = 100, maxOffsetPx = 150f, parallaxFactor = 0.32f),
            0.001f
        )
        assertEquals(
            150f,
            computeHeroParallaxOffsetPx(scrollPx = 1000, maxOffsetPx = 150f, parallaxFactor = 0.32f),
            0.001f
        )
    }

    @Test
    fun computeBookingStepConnectorProgress_reflectsCompletedConnectorsPerStep() {
        assertEquals(0f, computeBookingStepConnectorProgress(currentStep = 1, connectorIndex = 0), 0.001f)
        assertEquals(0f, computeBookingStepConnectorProgress(currentStep = 1, connectorIndex = 1), 0.001f)

        assertEquals(1f, computeBookingStepConnectorProgress(currentStep = 2, connectorIndex = 0), 0.001f)
        assertEquals(0f, computeBookingStepConnectorProgress(currentStep = 2, connectorIndex = 1), 0.001f)

        assertEquals(1f, computeBookingStepConnectorProgress(currentStep = 3, connectorIndex = 0), 0.001f)
        assertEquals(1f, computeBookingStepConnectorProgress(currentStep = 3, connectorIndex = 1), 0.001f)
    }

    @Test
    fun computeAnimatedIntCountUp_interpolatesAndClampsTargetCountsCleanly() {
        assertEquals(0, computeAnimatedIntCountUp(targetValue = -5, progress = 0.5f))
        assertEquals(0, computeAnimatedIntCountUp(targetValue = 12, progress = 0f))
        assertEquals(6, computeAnimatedIntCountUp(targetValue = 12, progress = 0.5f))
        assertEquals(12, computeAnimatedIntCountUp(targetValue = 12, progress = 1f))
        assertEquals(12, computeAnimatedIntCountUp(targetValue = 12, progress = 1.4f))
    }

    @Test
    fun computeBottomBarScrubPosition_mapsTabCentersAndClampsEdges() {
        val widthPx = 420f
        val insetPx = 10f
        val tabCount = 4

        assertEquals(0f, computeBottomBarScrubPosition(60f, widthPx, insetPx, tabCount), 0.001f)
        assertEquals(1f, computeBottomBarScrubPosition(160f, widthPx, insetPx, tabCount), 0.001f)
        assertEquals(2.5f, computeBottomBarScrubPosition(310f, widthPx, insetPx, tabCount), 0.001f)
        assertEquals(3f, computeBottomBarScrubPosition(360f, widthPx, insetPx, tabCount), 0.001f)

        // Edge clamping and invalid bounds safety
        assertEquals(0f, computeBottomBarScrubPosition(-40f, widthPx, insetPx, tabCount), 0.001f)
        assertEquals(3f, computeBottomBarScrubPosition(500f, widthPx, insetPx, tabCount), 0.001f)
        assertEquals(0f, computeBottomBarScrubPosition(100f, 0f, insetPx, tabCount), 0.001f)
        assertEquals(0f, computeBottomBarScrubPosition(100f, widthPx, insetPx, 1), 0.001f)
    }

    @Test
    fun computeSpotlightVelocityTiltDegrees_preservesSignClampsLimitsAndRejectsNonFinite() {
        assertEquals(0f, computeSpotlightVelocityTiltDegrees(0f), 0.001f)
        assertEquals(4.25f, computeSpotlightVelocityTiltDegrees(0.05f), 0.001f)
        assertEquals(-4.25f, computeSpotlightVelocityTiltDegrees(-0.05f), 0.001f)
        assertEquals(7.5f, computeSpotlightVelocityTiltDegrees(0.5f), 0.001f)
        assertEquals(-7.5f, computeSpotlightVelocityTiltDegrees(-0.5f), 0.001f)
        assertEquals(0f, computeSpotlightVelocityTiltDegrees(Float.NaN), 0.001f)
    }

    @Test
    fun resolveBottomBarReleaseTarget_handlesNearestSettleAndDirectionalFlicks() {
        // Gentle release snaps to nearest tab
        assertEquals(0, resolveBottomBarReleaseTarget(0.35f, 0.4f, tabCount = 4))
        assertEquals(2, resolveBottomBarReleaseTarget(1.65f, -0.5f, tabCount = 4))

        // Brisk rightward flick advances cleanly
        assertEquals(1, resolveBottomBarReleaseTarget(0.20f, 2.2f, tabCount = 4))
        assertEquals(1, resolveBottomBarReleaseTarget(0.0f, 2.2f, tabCount = 4))
        assertEquals(2, resolveBottomBarReleaseTarget(1.92f, 2.2f, tabCount = 4))
        assertEquals(3, resolveBottomBarReleaseTarget(2.98f, 3.0f, tabCount = 4))

        // Brisk leftward flick retreats cleanly
        assertEquals(0, resolveBottomBarReleaseTarget(0.82f, -2.1f, tabCount = 4))
        assertEquals(1, resolveBottomBarReleaseTarget(1.90f, -2.1f, tabCount = 4))
        assertEquals(2, resolveBottomBarReleaseTarget(3.0f, -2.1f, tabCount = 4))
        assertEquals(0, resolveBottomBarReleaseTarget(0.02f, -3.0f, tabCount = 4))
    }

    @Test
    fun resolvePagerPageAndOffsetFraction_keepsFractionWithinValidPagerBounds() {
        val (p0, f0) = resolvePagerPageAndOffsetFraction(0.0f, pageCount = 4)
        assertEquals(0, p0)
        assertEquals(0f, f0, 0.001f)

        val (p1, f1) = resolvePagerPageAndOffsetFraction(0.35f, pageCount = 4)
        assertEquals(0, p1)
        assertEquals(0.35f, f1, 0.001f)

        val (p2, f2) = resolvePagerPageAndOffsetFraction(0.75f, pageCount = 4)
        assertEquals(1, p2)
        assertEquals(-0.25f, f2, 0.001f)

        val (p3, f3) = resolvePagerPageAndOffsetFraction(5.5f, pageCount = 4)
        assertEquals(3, p3)
        assertEquals(0f, f3, 0.001f)
    }
}

