package com.example.gosummit.core.navigation

import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.util.lerp

enum class SplashPhase {
    RUNNING,
    HERO_FLIGHT,
    COMPLETED
}

/**
 * Coordinates the shared-element Hero transition from SplashScreen into either
 * HomeScreen (Logo Dock to avatar badge + staggered section reveal) or LoginScreen
 * (Header Logo flight + staggered form reveal).
 *
 * When null (e.g. standalone UI tests or previews), destination screens render statically
 * with zero delay or staggered alpha suppression.
 */
@Stable
class HeroTransitionCoordinator {
    var phase by mutableStateOf(SplashPhase.RUNNING)
    var heroFlightProgress by mutableFloatStateOf(0f)

    // Measured root coordinates from underlying destination screens
    var loginLogoBounds by mutableStateOf<Rect?>(null)
    var homeBadgeBounds by mutableStateOf<Rect?>(null)

    val shouldHideDestinationHeroLogo: Boolean by derivedStateOf {
        phase == SplashPhase.RUNNING ||
            (phase == SplashPhase.HERO_FLIGHT && heroFlightProgress < 0.94f)
    }

    val shouldShowBottomBar: Boolean by derivedStateOf {
        when (phase) {
            SplashPhase.RUNNING -> false
            SplashPhase.HERO_FLIGHT -> heroFlightProgress >= 0.42f
            SplashPhase.COMPLETED -> true
        }
    }

    fun destinationRevealFraction(startAt: Float, endAt: Float): Float {
        return when (phase) {
            SplashPhase.COMPLETED -> 1f
            SplashPhase.RUNNING -> 0f
            SplashPhase.HERO_FLIGHT -> {
                if (endAt <= startAt) 1f
                else ((heroFlightProgress - startAt) / (endAt - startAt)).coerceIn(0f, 1f)
            }
        }
    }
}

val LocalHeroTransition = staticCompositionLocalOf<HeroTransitionCoordinator?> { null }

internal fun interpolateHeroRect(source: Rect, target: Rect, fraction: Float): Rect {
    val t = fraction.coerceIn(0f, 1f)
    return Rect(
        left = lerp(source.left, target.left, t),
        top = lerp(source.top, target.top, t),
        right = lerp(source.right, target.right, t),
        bottom = lerp(source.bottom, target.bottom, t)
    )
}
