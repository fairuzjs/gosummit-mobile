package com.example.gosummit.feature.splash.ui

import android.animation.ValueAnimator
import android.app.Activity
import android.content.ContextWrapper
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.core.view.WindowCompat
import com.example.gosummit.core.common.GoSummitBrandMark
import com.example.gosummit.core.navigation.HeroTransitionCoordinator
import com.example.gosummit.core.navigation.LocalHeroTransition
import com.example.gosummit.core.navigation.SplashPhase
import com.example.gosummit.core.navigation.interpolateHeroRect
import com.example.gosummit.ui.theme.AlpineBlueAccent
import com.example.gosummit.ui.theme.AlpineEmerald
import com.example.gosummit.ui.theme.AlpineEmeraldDark
import com.example.gosummit.ui.theme.AlpineLightBg
import com.example.gosummit.ui.theme.AlpineLightTextMuted
import com.example.gosummit.ui.theme.AlpineLightTextPrimary
import com.example.gosummit.ui.theme.AlpineLightTextSecondary
import com.example.gosummit.ui.theme.AlpineNavyBg
import com.example.gosummit.ui.theme.AlpineSkyAccent
import com.example.gosummit.ui.theme.AlpineTextPrimary
import com.example.gosummit.ui.theme.AlpineTextSecondary
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

internal const val SPLASH_TARGET_ELEVATION_METERS = 3726
internal const val SPLASH_COORDINATES_LABEL = "08°24'S  116°27'E"
internal const val SPLASH_INITIAL_SETTLE_DELAY_MS = 60L
internal const val SPLASH_STAGE1_DURATION_MS = 2340
internal const val SPLASH_HERO_FLIGHT_DURATION_MS = 600
internal const val SPLASH_REDUCED_MOTION_HOLD_MS = 450L
private const val SPLASH_STORYBOARD_VIRTUAL_MS = 2400f
private const val SPLASH_MAX_FRAME_DELTA_MS = 34f

private val SplashDarkSlateBg = Color(0xFF060B16)

private val SplashOutExpoEasing = CubicBezierEasing(0.16f, 1f, 0.30f, 1f)
private val SplashDecelerateEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val SplashInOutCubicEasing = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)
private val SplashBackOutEasing = CubicBezierEasing(0.34f, 1.38f, 0.64f, 1f)

internal data class CompassRidgefoldTimeline(
    val dialExpandProgress: Float,
    val ticksRevealProgress: Float,
    val chronographSweepProgress: Float,
    val isNorthLocked: Boolean,
    val horizonExtendProgress: Float,
    val wireframeRisePrimary: Float,
    val wireframeRiseSecondary: Float,
    val wireframeAlpha: Float,
    val leftFacetFold: Float,
    val rightFacetFold: Float,
    val crestFacetFold: Float,
    val swooshMorphProgress: Float,
    val crystalGlintProgress: Float,
    val beaconPopProgress: Float,
    val shockwaveProgress: Float,
    val dialDimFactor: Float,
    val altimeterProgress: Float,
    val wordmarkRevealProgress: Float,
    val coordinatesRevealProgress: Float,
    val footerRevealProgress: Float
)

private fun invLerpClamped(start: Float, end: Float, value: Float): Float {
    if (end <= start) return if (value >= end) 1f else 0f
    return ((value - start) / (end - start)).coerceIn(0f, 1f)
}

private fun springPop(t: Float): Float {
    val u = t.coerceIn(0f, 1f)
    if (u <= 0f || u >= 1f) return u
    return (1.0 - exp(-6.2 * u) * cos(9.0 * u)).toFloat()
}

internal fun computeCompassRidgefoldTimeline(normalizedTime: Float): CompassRidgefoldTimeline {
    val ms = normalizedTime.coerceIn(0f, 1f) * SPLASH_STORYBOARD_VIRTUAL_MS

    val dialExpand = SplashOutExpoEasing.transform(invLerpClamped(0f, 680f, ms))
    val ticksReveal = SplashOutExpoEasing.transform(invLerpClamped(50f, 740f, ms))
    val chronoSweep = SplashInOutCubicEasing.transform(invLerpClamped(100f, 1200f, ms))
    val northLocked = chronoSweep >= 0.995f

    val horizonExtend = SplashOutExpoEasing.transform(invLerpClamped(120f, 480f, ms))
    val risePrimary = SplashBackOutEasing.transform(invLerpClamped(320f, 860f, ms))
    val riseSecondary = SplashBackOutEasing.transform(invLerpClamped(420f, 940f, ms))
    val wireIn = SplashDecelerateEasing.transform(invLerpClamped(280f, 520f, ms))
    val wireOut = SplashDecelerateEasing.transform(invLerpClamped(1220f, 1660f, ms))
    val wireAlpha = (wireIn * (1f - wireOut * 0.88f)).coerceIn(0f, 1f)

    val leftFold = SplashOutExpoEasing.transform(invLerpClamped(900f, 1340f, ms))
    val rightFold = SplashOutExpoEasing.transform(invLerpClamped(1060f, 1520f, ms))
    val crestFold = SplashOutExpoEasing.transform(invLerpClamped(1240f, 1660f, ms))
    val swooshMorph = SplashInOutCubicEasing.transform(invLerpClamped(1260f, 1760f, ms))

    val crystalGlint = invLerpClamped(1540f, 2020f, ms)
    val beaconPop = springPop(invLerpClamped(1640f, 2040f, ms))
    val shockwave = SplashOutExpoEasing.transform(invLerpClamped(1700f, 2320f, ms))
    val dialDim = lerp(1f, 0.44f, SplashDecelerateEasing.transform(invLerpClamped(1780f, 2240f, ms)))

    val altimeter = SplashOutExpoEasing.transform(invLerpClamped(100f, 1650f, ms))
    val wordmarkReveal = SplashOutExpoEasing.transform(invLerpClamped(1640f, 2200f, ms))
    val coordinatesReveal = SplashDecelerateEasing.transform(invLerpClamped(1820f, 2280f, ms))
    val footerReveal = SplashDecelerateEasing.transform(invLerpClamped(1500f, 2100f, ms))

    return CompassRidgefoldTimeline(
        dialExpandProgress = dialExpand,
        ticksRevealProgress = ticksReveal,
        chronographSweepProgress = chronoSweep,
        isNorthLocked = northLocked,
        horizonExtendProgress = horizonExtend,
        wireframeRisePrimary = risePrimary,
        wireframeRiseSecondary = riseSecondary,
        wireframeAlpha = wireAlpha,
        leftFacetFold = leftFold,
        rightFacetFold = rightFold,
        crestFacetFold = crestFold,
        swooshMorphProgress = swooshMorph,
        crystalGlintProgress = crystalGlint,
        beaconPopProgress = beaconPop,
        shockwaveProgress = shockwave,
        dialDimFactor = dialDim,
        altimeterProgress = altimeter,
        wordmarkRevealProgress = wordmarkReveal,
        coordinatesRevealProgress = coordinatesReveal,
        footerRevealProgress = footerReveal
    )
}

private val IndonesianIntegerFormatter = ThreadLocal.withInitial {
    NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID"))
}

internal fun resolveSplashStage1DurationMs(): Int = SPLASH_STAGE1_DURATION_MS

internal fun resolveSplashTotalDurationMs(): Long {
    return SPLASH_INITIAL_SETTLE_DELAY_MS +
        SPLASH_STAGE1_DURATION_MS.toLong() +
        SPLASH_HERO_FLIGHT_DURATION_MS.toLong()
}

internal fun formatAltimeterMeters(meters: Int): String {
    val clamped = meters.coerceIn(0, SPLASH_TARGET_ELEVATION_METERS)
    return try {
        IndonesianIntegerFormatter.get()?.format(clamped) ?: clamped.toString()
    } catch (_: Exception) {
        clamped.toString()
    }
}

internal fun formatAltimeterElevation(progress: Float): String {
    val clamped = progress.coerceIn(0f, 1f)
    return formatAltimeterMeters((SPLASH_TARGET_ELEVATION_METERS * clamped).roundToInt())
}

internal fun calculateChronographHeadingDegrees(sweepProgress: Float): Int {
    val clamped = sweepProgress.coerceIn(0f, 1f)
    return lerp(360f, 0f, clamped).roundToInt() % 360
}

internal fun formatChronographHeading(sweepProgress: Float): String {
    return "%03d° N".format(Locale.US, calculateChronographHeadingDegrees(sweepProgress))
}

internal fun resolveStaticEmblemAlpha(phase: SplashPhase): Float {
    return if (phase == SplashPhase.RUNNING) 1f else 0f
}

/**
 * Summit Compass × Ridgefold Origami Splash Screen (3.00s).
 *
 * Combines a 360° expedition chronograph bezel with an interlocking geometric origami
 * fold of the unified GoSummit faceted mountain mark, precision coordinates telemetry
 * (`[ 08°24'S  116°27'E  |  3.726 M ]`), and a seamless shared-element Hero Flight
 * into either [HomeScreen] or [LoginScreen].
 */
@Composable
fun SplashScreen(
    isLoggedIn: Boolean,
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier,
    onSplashReady: () -> Unit = {},
    heroCoordinator: HeroTransitionCoordinator? = LocalHeroTransition.current
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val summitColors = GoSummitThemeColors.current
    // Auth screens are always Dark Alpine; logged-in flow seamlessly matches user Dark/Light theme.
    val isSplashDark = !isLoggedIn || summitColors.isDark

    val currentOnSplashFinished by rememberUpdatedState(onSplashFinished)
    val currentOnReady by rememberUpdatedState(onSplashReady)

    // Dismiss Android 12+ system splash immediately on first frame of Compose UI
    SideEffect {
        currentOnReady()
    }

    BackHandler {
        (context as? ComponentActivity)?.finish()
    }

    // Align system bar icon contrast with active splash palette
    val activity = (context as? Activity) ?: (context as? ContextWrapper)?.baseContext as? Activity
    DisposableEffect(activity, isSplashDark) {
        val window = activity?.window
        val insetsController = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        val originalLightStatus = insetsController?.isAppearanceLightStatusBars
        val originalLightNav = insetsController?.isAppearanceLightNavigationBars

        insetsController?.isAppearanceLightStatusBars = !isSplashDark
        insetsController?.isAppearanceLightNavigationBars = !isSplashDark

        onDispose {
            if (originalLightStatus != null) {
                insetsController.isAppearanceLightStatusBars = originalLightStatus
            }
            if (originalLightNav != null) {
                insetsController.isAppearanceLightNavigationBars = originalLightNav
            }
        }
    }

    // Zero-allocation choreography frame state (read strictly inside draw/graphicsLayer/leaf scopes)
    val stage1NormalizedState = remember { mutableFloatStateOf(0f) }
    val heroFlightState = remember { mutableFloatStateOf(0f) }

    var sourceEmblemBounds by remember { mutableStateOf<Rect?>(null) }
    var splashOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var screenSize by remember { mutableStateOf(Size.Zero) }
    var hasFinished by remember { mutableStateOf(false) }

    LaunchedEffect(isLoggedIn) {
        heroCoordinator?.phase = SplashPhase.RUNNING
        heroCoordinator?.heroFlightProgress = 0f
        stage1NormalizedState.floatValue = 0f
        heroFlightState.floatValue = 0f

        // Respect OS Reduced Motion / Remove Animations accessibility setting
        if (!ValueAnimator.areAnimatorsEnabled()) {
            stage1NormalizedState.floatValue = 1f
            delay(SPLASH_REDUCED_MOTION_HOLD_MS)
            heroCoordinator?.heroFlightProgress = 1f
            heroCoordinator?.phase = SplashPhase.COMPLETED
            if (!hasFinished) {
                hasFinished = true
                currentOnSplashFinished()
            }
            return@LaunchedEffect
        }

        // Warm up initial Compose frames so Android 12+ splash dissolves cleanly before 0.00s
        repeat(2) { withFrameNanos { } }
        delay(SPLASH_INITIAL_SETTLE_DELAY_MS)

        // Stage 1 (0.00s -> 2.34s): Interlocked Summit Compass × Ridgefold Origami choreography
        val stage1Duration = resolveSplashStage1DurationMs().toFloat()
        var stage1ElapsedMs = 0f
        var lastStage1Nanos = withFrameNanos { it }
        while (stage1ElapsedMs < stage1Duration) {
            val nowNanos = withFrameNanos { it }
            val dtMs = ((nowNanos - lastStage1Nanos) / 1_000_000f).coerceIn(0f, SPLASH_MAX_FRAME_DELTA_MS)
            lastStage1Nanos = nowNanos
            stage1ElapsedMs = (stage1ElapsedMs + dtMs).coerceAtMost(stage1Duration)
            stage1NormalizedState.floatValue = (stage1ElapsedMs / stage1Duration).coerceIn(0f, 1f)
        }
        stage1NormalizedState.floatValue = 1f

        // Stage 2 (2.40s -> 3.00s): Bezel radial expand dissolve + parabolic faceted Hero Flight
        heroCoordinator?.phase = SplashPhase.HERO_FLIGHT
        val flightDuration = SPLASH_HERO_FLIGHT_DURATION_MS.toFloat()
        var flightElapsedMs = 0f
        var lastFlightNanos = withFrameNanos { it }
        while (flightElapsedMs < flightDuration) {
            val nowNanos = withFrameNanos { it }
            val dtMs = ((nowNanos - lastFlightNanos) / 1_000_000f).coerceIn(0f, SPLASH_MAX_FRAME_DELTA_MS)
            lastFlightNanos = nowNanos
            flightElapsedMs = (flightElapsedMs + dtMs).coerceAtMost(flightDuration)

            val rawT = (flightElapsedMs / flightDuration).coerceIn(0f, 1f)
            val easedFlight = SplashDecelerateEasing.transform(rawT)
            heroFlightState.floatValue = easedFlight
            heroCoordinator?.heroFlightProgress = easedFlight
        }

        heroCoordinator?.heroFlightProgress = 1f
        heroCoordinator?.phase = SplashPhase.COMPLETED
        if (!hasFinished) {
            hasFinished = true
            currentOnSplashFinished()
        }
    }

    val phase = heroCoordinator?.phase ?: SplashPhase.RUNNING
    val isInFlight = phase == SplashPhase.HERO_FLIGHT

    val chromeAlphaProvider = remember(heroCoordinator) {
        {
            when (heroCoordinator?.phase ?: SplashPhase.RUNNING) {
                SplashPhase.RUNNING -> 1f
                SplashPhase.HERO_FLIGHT -> (1f - (heroFlightState.floatValue / 0.36f)).coerceIn(0f, 1f)
                SplashPhase.COMPLETED -> 0f
            }
        }
    }
    val backgroundAlphaProvider = remember(heroCoordinator) {
        {
            when (heroCoordinator?.phase ?: SplashPhase.RUNNING) {
                SplashPhase.RUNNING -> 1f
                SplashPhase.HERO_FLIGHT -> (1f - (heroFlightState.floatValue / 0.68f)).coerceIn(0f, 1f)
                SplashPhase.COMPLETED -> 0f
            }
        }
    }
    val timelineProvider = remember {
        { computeCompassRidgefoldTimeline(stage1NormalizedState.floatValue) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    screenSize = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
                    splashOriginInRoot = coords.boundsInRoot().topLeft
                }
            }
            .pointerInput(phase) {
                // Swallow stray taps while splash is running; release touch immediately after completion
            }
    ) {
        // Layer 0: Adaptive Ambient Alpine Aurora Backdrop (Zero per-frame allocations)
        SplashAlpineBackdrop(
            isDark = isSplashDark,
            progressProvider = { stage1NormalizedState.floatValue },
            alphaProvider = backgroundAlphaProvider,
            modifier = Modifier.fillMaxSize()
        )

        // Layer 1: Top Expedition Telemetry Readout ("ALT 3.726 M  •  000° N")
        TopInstrumentTelemetry(
            isDark = isSplashDark,
            timelineProvider = timelineProvider,
            chromeAlphaProvider = chromeAlphaProvider,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 26.dp)
        )

        // Layer 2: Centerpiece — Summit Compass Chronograph Dial + Ridgefold Origami Logo + Wordmark + Coordinates
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp)
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(240.dp),
                contentAlignment = Alignment.Center
            ) {
                // 360° Expedition Chronograph Bezel & Inner Liquid Glass Lens
                SummitCompassDialCanvas(
                    isDark = isSplashDark,
                    timelineProvider = timelineProvider,
                    heroFlightProvider = { if (heroCoordinator?.phase == SplashPhase.HERO_FLIGHT) heroFlightState.floatValue else 0f },
                    chromeAlphaProvider = chromeAlphaProvider,
                    modifier = Modifier.fillMaxSize()
                )

                // Ridgefold Geometric Origami Logo centered inside the frosted glass lens
                RidgefoldOrigamiLogoCanvas(
                    isDark = isSplashDark,
                    timelineProvider = timelineProvider,
                    modifier = Modifier
                        .size(104.dp)
                        .onGloballyPositioned { coords ->
                            if (coords.isAttached && phase == SplashPhase.RUNNING) {
                                sourceEmblemBounds = coords.boundsInRoot()
                            }
                        }
                        .graphicsLayer {
                            alpha = resolveStaticEmblemAlpha(phase)
                        }
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Masked Editorial Wordmark ("GoSummit" with tracking tighten & upward clip reveal)
            EditorialWordmarkReveal(
                isDark = isSplashDark,
                timelineProvider = timelineProvider,
                chromeAlphaProvider = chromeAlphaProvider
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Varian B: Precision Coordinates Strip ("[ 08°24'S  116°27'E  |  3.726 M ]")
            PrecisionCoordinatesStrip(
                isDark = isSplashDark,
                timelineProvider = timelineProvider,
                chromeAlphaProvider = chromeAlphaProvider
            )
        }

        // Layer 3: Subtle Micro-Footer Credit (preserved cleanly at bottom safe zone)
        Text(
            text = "Danendra Fairuz • 152022123",
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.5.sp,
            letterSpacing = 0.4.sp,
            color = if (isSplashDark) {
                AlpineTextSecondary.copy(alpha = 0.62f)
            } else {
                AlpineLightTextMuted.copy(alpha = 0.72f)
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 22.dp)
                .graphicsLayer {
                    val tl = timelineProvider()
                    alpha = tl.footerRevealProgress * chromeAlphaProvider()
                }
        )

        // Layer 4: Hardware-Accelerated Shared-Element Hero Flight Overlay
        if (isInFlight && screenSize.width > 0f && screenSize.height > 0f) {
            val defaultCenterEmblem = remember(screenSize, density, splashOriginInRoot) {
                val boxPx = with(density) { 104.dp.toPx() }
                val cx = splashOriginInRoot.x + screenSize.width / 2f
                val cy = splashOriginInRoot.y + screenSize.height * 0.42f
                Rect(cx - boxPx / 2f, cy - boxPx / 2f, cx + boxPx / 2f, cy + boxPx / 2f)
            }
            val rawStart = sourceEmblemBounds ?: defaultCenterEmblem
            val emblemStart = rawStart.translate(-splashOriginInRoot.x, -splashOriginInRoot.y)
            val flightProvider = remember { { heroFlightState.floatValue } }

            if (isLoggedIn) {
                val defaultHomeBadge = remember(density) {
                    val badgePx = with(density) { 20.dp.toPx() }
                    val left = with(density) { (20.dp + 48.dp - 20.dp).toPx() }
                    val top = with(density) { (42.dp + 48.dp - 20.dp).toPx() }
                    Rect(left, top, left + badgePx, top + badgePx)
                }
                val targetBadge = heroCoordinator?.homeBadgeBounds
                    ?.translate(-splashOriginInRoot.x, -splashOriginInRoot.y)
                    ?: defaultHomeBadge

                HeroFlyingLogoToAvatarBadge(
                    sourceRect = emblemStart,
                    targetRect = targetBadge,
                    isDarkTheme = isSplashDark,
                    flightProvider = flightProvider,
                    density = density
                )
            } else {
                val defaultLoginTarget = remember(density) {
                    val logoPx = with(density) { 48.dp.toPx() }
                    val left = with(density) { 24.dp.toPx() }
                    val top = with(density) { 54.dp.toPx() }
                    Rect(left, top, left + logoPx, top + logoPx)
                }
                val targetLoginLogo = heroCoordinator?.loginLogoBounds
                    ?.translate(-splashOriginInRoot.x, -splashOriginInRoot.y)
                    ?: defaultLoginTarget

                HeroFlyingLogoToLoginHeader(
                    sourceRect = emblemStart,
                    targetRect = targetLoginLogo,
                    flightProvider = flightProvider,
                    density = density
                )
            }
        }
    }
}

@Composable
private fun SplashAlpineBackdrop(
    isDark: Boolean,
    progressProvider: () -> Float,
    alphaProvider: () -> Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .graphicsLayer { alpha = alphaProvider() }
            .background(if (isDark) SplashDarkSlateBg else AlpineLightBg)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val topOrbRadius = w * 0.90f
                val rightOrbRadius = w * 0.84f
                val lowerOrbRadius = w * 0.82f

                val topCenterBase = Offset(w * 0.16f, h * 0.14f)
                val rightCenterBase = Offset(w * 0.90f, h * 0.30f)
                val lowerCenterBase = Offset(w * 0.22f, h * 0.78f)

                val topBrush = Brush.radialGradient(
                    colors = if (isDark) {
                        listOf(
                            AlpineBlueAccent.copy(alpha = 0.22f),
                            Color(0xFF1D4ED8).copy(alpha = 0.06f),
                            Color.Transparent
                        )
                    } else {
                        listOf(
                            AlpineSkyAccent.copy(alpha = 0.22f),
                            Color(0xFF93C5FD).copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    },
                    center = topCenterBase,
                    radius = topOrbRadius
                )
                val rightBrush = Brush.radialGradient(
                    colors = if (isDark) {
                        listOf(
                            Color(0xFF38BDF8).copy(alpha = 0.15f),
                            Color(0xFF0284C7).copy(alpha = 0.04f),
                            Color.Transparent
                        )
                    } else {
                        listOf(
                            Color(0xFF38BDF8).copy(alpha = 0.16f),
                            Color(0xFFBAE6FD).copy(alpha = 0.06f),
                            Color.Transparent
                        )
                    },
                    center = rightCenterBase,
                    radius = rightOrbRadius
                )
                val lowerBrush = Brush.radialGradient(
                    colors = if (isDark) {
                        listOf(
                            AlpineEmerald.copy(alpha = 0.11f),
                            AlpineEmeraldDark.copy(alpha = 0.03f),
                            Color.Transparent
                        )
                    } else {
                        listOf(
                            Color(0xFF34D399).copy(alpha = 0.13f),
                            Color(0xFFA7F3D0).copy(alpha = 0.05f),
                            Color.Transparent
                        )
                    },
                    center = lowerCenterBase,
                    radius = lowerOrbRadius
                )

                val driftPx = 12.dp.toPx()

                onDrawBehind {
                    val phase = progressProvider() * 0.55f * (2f * PI.toFloat())
                    val dx = sin(phase) * driftPx
                    val dy = cos(phase) * driftPx * 0.75f

                    withTransform({ translate(left = dx, top = dy) }) {
                        drawCircle(brush = topBrush, radius = topOrbRadius, center = topCenterBase)
                    }
                    withTransform({ translate(left = -dx, top = dy * 0.6f) }) {
                        drawCircle(brush = rightBrush, radius = rightOrbRadius, center = rightCenterBase)
                    }
                    withTransform({ translate(left = -dx * 0.5f, top = -dy) }) {
                        drawCircle(brush = lowerBrush, radius = lowerOrbRadius, center = lowerCenterBase)
                    }
                }
            }
    )
}

@Composable
private fun TopInstrumentTelemetry(
    isDark: Boolean,
    timelineProvider: () -> CompassRidgefoldTimeline,
    chromeAlphaProvider: () -> Float,
    modifier: Modifier = Modifier
) {
    val meters by remember {
        derivedStateOf {
            (SPLASH_TARGET_ELEVATION_METERS * timelineProvider().altimeterProgress.coerceIn(0f, 1f)).roundToInt()
        }
    }
    val headingText by remember {
        derivedStateOf { formatChronographHeading(timelineProvider().chronographSweepProgress) }
    }
    val locked by remember {
        derivedStateOf { timelineProvider().altimeterProgress >= 0.96f }
    }

    val textColor = when {
        locked && isDark -> Color(0xFF34D399)
        locked && !isDark -> Color(0xFF047857)
        isDark -> Color(0xFF93C5FD)
        else -> AlpineBlueAccent
    }

    Text(
        text = "ALT ${formatAltimeterMeters(meters)} M  •  $headingText",
        style = TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 0.8.sp,
            color = textColor,
            fontFeatureSettings = "tnum"
        ),
        modifier = modifier.graphicsLayer {
            val tl = timelineProvider()
            alpha = tl.dialExpandProgress * chromeAlphaProvider()
        }
    )
}

@Composable
private fun SummitCompassDialCanvas(
    isDark: Boolean,
    timelineProvider: () -> CompassRidgefoldTimeline,
    heroFlightProvider: () -> Float,
    chromeAlphaProvider: () -> Float,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val cardinalStyle = remember {
        TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp
        )
    }
    val northLayout = remember(textMeasurer, cardinalStyle) { textMeasurer.measure("N", cardinalStyle) }
    val eastLayout = remember(textMeasurer, cardinalStyle) { textMeasurer.measure("E", cardinalStyle) }
    val southLayout = remember(textMeasurer, cardinalStyle) { textMeasurer.measure("S", cardinalStyle) }
    val westLayout = remember(textMeasurer, cardinalStyle) { textMeasurer.measure("W", cardinalStyle) }

    Box(
        modifier = modifier
            .graphicsLayer {
                val tl = timelineProvider()
                val flight = heroFlightProvider()
                val scale = if (flight > 0f) {
                    lerp(1f, 1.58f, flight)
                } else {
                    lerp(0.86f, 1f, tl.dialExpandProgress)
                }
                scaleX = scale
                scaleY = scale
                alpha = tl.dialExpandProgress * chromeAlphaProvider()
            }
            .drawWithCache {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val dialR = 94.dp.toPx()
                val innerR = 62.dp.toPx()
                val cardinalOffset = dialR + 15.dp.toPx()

                val haloRadius = dialR + 36.dp.toPx()
                val haloBrush = Brush.radialGradient(
                    colors = if (isDark) {
                        listOf(
                            AlpineBlueAccent.copy(alpha = 0.20f),
                            AlpineEmerald.copy(alpha = 0.06f),
                            Color.Transparent
                        )
                    } else {
                        listOf(
                            Color(0xFF3B82F6).copy(alpha = 0.14f),
                            AlpineEmerald.copy(alpha = 0.05f),
                            Color.Transparent
                        )
                    },
                    center = Offset(cx, cy),
                    radius = haloRadius
                )

                val lensBrush = Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(
                            Color(0xFF182644).copy(alpha = 0.62f),
                            Color(0xFF0B1222).copy(alpha = 0.74f)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.88f),
                            Color(0xFFEEF5FF).copy(alpha = 0.72f)
                        )
                    },
                    startY = cy - innerR,
                    endY = cy + innerR
                )

                val outerRimStroke = Stroke(width = 1.dp.toPx())
                val sweepArcStroke = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                val arcRadius = dialR - 1.dp.toPx()
                val arcTopLeft = Offset(cx - arcRadius, cy - arcRadius)
                val arcSize = Size(arcRadius * 2f, arcRadius * 2f)

                val majorTickLen = 10.dp.toPx()
                val midTickLen = 6.dp.toPx()
                val minorTickLen = 3.dp.toPx()
                val tickOutR = dialR - 3.dp.toPx()
                val majorTickW = 1.7.dp.toPx()
                val minorTickW = 0.95.dp.toPx()

                // Precompute trig table for 72 degree ticks (0 per-frame trig allocations)
                val cosTable = FloatArray(72) { i ->
                    cos(((i * 5f - 90f) * PI / 180.0)).toFloat()
                }
                val sinTable = FloatArray(72) { i ->
                    sin(((i * 5f - 90f) * PI / 180.0)).toFloat()
                }

                val majorColorBase = if (isDark) Color(0xFFBAE6FD) else AlpineBlueAccent
                val minorColorBase = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
                val bezelColorBase = if (isDark) Color(0xFF93C5FD) else Color(0xFF1E40AF)
                val defaultLensBorder = if (isDark) Color.White.copy(alpha = 0.16f) else Color(0xFFBFDBFE).copy(alpha = 0.85f)
                val baseLensStrokePx = 1.15.dp.toPx()
                val flashLensStrokeBoostPx = 0.65.dp.toPx()
                val tipDotLockedR = 3.4.dp.toPx()
                val tipDotMovingR = 2.9.dp.toPx()

                onDrawBehind {
                    val tl = timelineProvider()
                    val dim = tl.dialDimFactor
                    val northLocked = tl.isNorthLocked
                    val sweep = tl.chronographSweepProgress

                    // Soft radial instrument aura
                    drawCircle(brush = haloBrush, radius = haloRadius, center = Offset(cx, cy))

                    // Hairline outer bezel ring
                    drawCircle(
                        color = bezelColorBase.copy(alpha = (if (isDark) 0.18f else 0.16f) * dim),
                        radius = dialR,
                        center = Offset(cx, cy),
                        style = outerRimStroke
                    )

                    // 72 precision degree ticks
                    val visibleTicks = (72 * tl.ticksRevealProgress).toInt().coerceIn(0, 72)
                    for (i in 0 until visibleTicks) {
                        val isMajor = i % 18 == 0
                        val isMid = i % 6 == 0
                        val tickLen = when {
                            isMajor -> majorTickLen
                            isMid -> midTickLen
                            else -> minorTickLen
                        }
                        val c = cosTable[i]
                        val s = sinTable[i]
                        val rIn = tickOutR - tickLen
                        val tickColor = when {
                            i == 0 && northLocked -> AlpineEmerald
                            isMajor -> majorColorBase.copy(alpha = 0.86f * dim)
                            else -> minorColorBase.copy(alpha = (if (isDark) 0.30f else 0.26f) * dim)
                        }
                        drawLine(
                            color = tickColor,
                            start = Offset(cx + c * rIn, cy + s * rIn),
                            end = Offset(cx + c * tickOutR, cy + s * tickOutR),
                            strokeWidth = if (isMajor) majorTickW else minorTickW,
                            cap = StrokeCap.Round
                        )
                    }

                    // Cardinal labels (N / E / S / W)
                    val northColor = if (northLocked) AlpineEmerald else (if (isDark) Color(0xFF93C5FD) else AlpineBlueAccent)
                    val otherCardinalColor = minorColorBase.copy(alpha = 0.56f * dim)
                    drawText(
                        textLayoutResult = northLayout,
                        color = northColor,
                        topLeft = Offset(cx - northLayout.size.width / 2f, cy - cardinalOffset - northLayout.size.height / 2f)
                    )
                    drawText(
                        textLayoutResult = eastLayout,
                        color = otherCardinalColor,
                        topLeft = Offset(cx + cardinalOffset - eastLayout.size.width / 2f, cy - eastLayout.size.height / 2f)
                    )
                    drawText(
                        textLayoutResult = southLayout,
                        color = otherCardinalColor,
                        topLeft = Offset(cx - southLayout.size.width / 2f, cy + cardinalOffset - southLayout.size.height / 2f)
                    )
                    drawText(
                        textLayoutResult = westLayout,
                        color = otherCardinalColor,
                        topLeft = Offset(cx - cardinalOffset - westLayout.size.width / 2f, cy - westLayout.size.height / 2f)
                    )

                    // Sweeping chronograph arc (0° -> 360° locking at True North)
                    if (sweep > 0.005f) {
                        val arcColor = if (northLocked) {
                            AlpineEmerald.copy(alpha = 0.62f * dim)
                        } else {
                            if (isDark) AlpineSkyAccent else AlpineBlueAccent
                        }
                        drawArc(
                            color = arcColor,
                            startAngle = -90f,
                            sweepAngle = sweep * 360f,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = sweepArcStroke
                        )

                        val endRad = ((-90f + sweep * 360f) * PI / 180.0)
                        val tipPos = Offset(
                            x = cx + cos(endRad).toFloat() * arcRadius,
                            y = cy + sin(endRad).toFloat() * arcRadius
                        )
                        drawCircle(
                            color = if (northLocked) AlpineEmerald else (if (isDark) Color.White else AlpineBlueAccent),
                            radius = if (northLocked) tipDotLockedR else tipDotMovingR,
                            center = tipPos
                        )
                    }

                    // Inner frosted Liquid Glass lens
                    drawCircle(brush = lensBrush, radius = innerR, center = Offset(cx, cy))

                    // Rim flash when emerald summit shockwave reaches the inner glass border
                    val shock = tl.shockwaveProgress
                    val rimFlash = if (shock > 0.35f) {
                        exp(-((shock - 0.62f) / 0.18f).toDouble().pow(2.0)).toFloat()
                    } else 0f
                    val lensBorderColor = if (rimFlash > 0.12f) {
                        AlpineEmerald.copy(alpha = (0.24f + rimFlash * 0.56f).coerceIn(0f, 1f))
                    } else {
                        defaultLensBorder
                    }
                    drawCircle(
                        color = lensBorderColor,
                        radius = innerR,
                        center = Offset(cx, cy),
                        style = Stroke(width = baseLensStrokePx + rimFlash * flashLensStrokeBoostPx)
                    )
                }
            }
    )
}

@Composable
private fun RidgefoldOrigamiLogoCanvas(
    isDark: Boolean,
    timelineProvider: () -> CompassRidgefoldTimeline,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.drawWithCache {
            // Reusable paths (mutated via reset() inside onDrawBehind -> zero per-frame allocations)
            val swooshPath = Path()
            val wireOuterPath = Path()
            val wireRidgePath = Path()
            val leftFacetPath = Path()
            val rightFacetPath = Path()
            val crestFacetPath = Path()
            val glintClipPath = Path().apply {
                moveTo(28f, 68.5f)
                lineTo(46.5f, 35f)
                lineTo(56.5f, 54.5f)
                lineTo(64.5f, 43f)
                lineTo(80f, 68.5f)
                close()
            }

            val leftFacetBrush = if (isDark) {
                Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to Color.White,
                        0.52f to Color(0xFFDBEAFE),
                        1.0f to Color(0xFF93C5FD)
                    ),
                    start = Offset(44f, 35f),
                    end = Offset(48f, 68.5f)
                )
            } else {
                Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF3B82F6),
                        0.55f to Color(0xFF2563EB),
                        1.0f to Color(0xFF1D4ED8)
                    ),
                    start = Offset(44f, 35f),
                    end = Offset(48f, 68.5f)
                )
            }

            val rightFacetBrush = if (isDark) {
                Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF60A5FA),
                        0.65f to Color(0xFF2563EB),
                        1.0f to Color(0xFF1D4ED8)
                    ),
                    start = Offset(52f, 36f),
                    end = Offset(80f, 68.5f)
                )
            } else {
                Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF1D4ED8),
                        0.65f to Color(0xFF1E3A8A),
                        1.0f to Color(0xFF0F172A)
                    ),
                    start = Offset(52f, 36f),
                    end = Offset(80f, 68.5f)
                )
            }

            val crestColor = if (isDark) Color(0xFFBAE6FD) else Color(0xFF93C5FD)
            val swooshBrush = Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFF2563EB),
                    0.5f to Color(0xFF60A5FA),
                    1.0f to Color(0xFF10B981)
                ),
                start = Offset(22f, 74.5f),
                end = Offset(86f, 74.5f)
            )

            val wireOuterStroke = Stroke(width = 1.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val wireRidgeStroke = Stroke(width = 1.1f, cap = StrokeCap.Round)
            val shockwaveStroke = Stroke(width = 1.4f)
            val beaconCenter = Offset(64.5f, 36f)
            val wireColorBase = if (isDark) Color(0xFF93C5FD) else AlpineBlueAccent
            val wireSubColorBase = if (isDark) AlpineSkyAccent else AlpineBlueAccent

            onDrawBehind {
                val tl = timelineProvider()
                val scale = minOf(size.width, size.height) / 108f
                val dx = (size.width - 108f * scale) / 2f
                val dy = (size.height - 108f * scale) / 2f

                withTransform({
                    translate(left = dx, top = dy)
                    scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
                }) {
                    val baseY = 68.5f
                    val p1Y = lerp(baseY, 35f, tl.wireframeRisePrimary)
                    val midY = lerp(baseY, 54.5f, tl.wireframeRisePrimary)
                    val p2Y = lerp(baseY, 43f, tl.wireframeRiseSecondary)
                    val ridgeY = lerp(baseY, 52f, tl.wireframeRisePrimary)

                    // 1. Artificial Horizon Line -> Morphs into Gradient Swoosh
                    if (tl.horizonExtendProgress > 0.01f) {
                        val morph = tl.swooshMorphProgress
                        val xLeft = lerp(54f, lerp(20f, 31.5f, morph), tl.horizonExtendProgress)
                        val xRight = lerp(54f, lerp(88f, 76.5f, morph), tl.horizonExtendProgress)
                        val yBaseLine = lerp(baseY, 74.5f, morph)
                        val ctrlY = lerp(yBaseLine, 69.5f, morph)

                        swooshPath.reset()
                        swooshPath.moveTo(xLeft, yBaseLine)
                        swooshPath.quadraticTo(54f, ctrlY, xRight, yBaseLine)
                        drawPath(
                            path = swooshPath,
                            brush = swooshBrush,
                            style = Stroke(width = lerp(1.5f, 3.0f, morph), cap = StrokeCap.Round)
                        )
                    }

                    // 2. Architectural Wireframe Rise
                    if (tl.wireframeAlpha > 0.01f) {
                        wireOuterPath.reset()
                        wireOuterPath.moveTo(28f, baseY)
                        wireOuterPath.lineTo(46.5f, p1Y)
                        wireOuterPath.lineTo(56.5f, midY)
                        wireOuterPath.lineTo(64.5f, p2Y)
                        wireOuterPath.lineTo(80f, baseY)
                        drawPath(
                            path = wireOuterPath,
                            color = wireColorBase.copy(alpha = tl.wireframeAlpha * 0.88f),
                            style = wireOuterStroke
                        )

                        wireRidgePath.reset()
                        wireRidgePath.moveTo(46.5f, p1Y)
                        wireRidgePath.lineTo(52.5f, ridgeY)
                        wireRidgePath.lineTo(47.5f, baseY)
                        drawPath(
                            path = wireRidgePath,
                            color = wireSubColorBase.copy(alpha = tl.wireframeAlpha * 0.42f),
                            style = wireRidgeStroke
                        )
                    }

                    // 3. Sequential Origami Facet Folds (Left Sunlit -> Right Shaded -> Secondary Crest)
                    if (tl.leftFacetFold > 0.01f) {
                        val xOuter = lerp(47.5f, 28f, tl.leftFacetFold)
                        leftFacetPath.reset()
                        leftFacetPath.moveTo(xOuter, baseY)
                        leftFacetPath.lineTo(46.5f, p1Y)
                        leftFacetPath.lineTo(52.5f, ridgeY)
                        leftFacetPath.lineTo(47.5f, baseY)
                        leftFacetPath.close()
                        drawPath(
                            path = leftFacetPath,
                            brush = leftFacetBrush,
                            alpha = tl.leftFacetFold
                        )
                    }

                    if (tl.rightFacetFold > 0.01f) {
                        val xFar = lerp(52.5f, 80f, tl.rightFacetFold)
                        val xSecPeak = lerp(56.5f, 64.5f, tl.rightFacetFold)
                        rightFacetPath.reset()
                        rightFacetPath.moveTo(46.5f, p1Y)
                        rightFacetPath.lineTo(56.5f, midY)
                        rightFacetPath.lineTo(xSecPeak, p2Y)
                        rightFacetPath.lineTo(xFar, baseY)
                        rightFacetPath.lineTo(47.5f, baseY)
                        rightFacetPath.lineTo(52.5f, ridgeY)
                        rightFacetPath.close()
                        drawPath(
                            path = rightFacetPath,
                            brush = rightFacetBrush,
                            alpha = tl.rightFacetFold
                        )
                    }

                    if (tl.crestFacetFold > 0.01f) {
                        crestFacetPath.reset()
                        crestFacetPath.moveTo(56.5f, midY)
                        crestFacetPath.lineTo(64.5f, p2Y)
                        crestFacetPath.lineTo(
                            lerp(64.5f, 68.5f, tl.crestFacetFold),
                            lerp(p2Y, 51.5f, tl.crestFacetFold)
                        )
                        crestFacetPath.lineTo(61.5f, 56.5f)
                        crestFacetPath.close()
                        drawPath(
                            path = crestFacetPath,
                            color = crestColor.copy(alpha = tl.crestFacetFold)
                        )
                    }

                    // 4. Diagonal Crystal Glint Sweep across folded mountain facets
                    if (tl.crystalGlintProgress > 0.005f && tl.crystalGlintProgress < 0.995f) {
                        val sx = lerp(14f, 98f, tl.crystalGlintProgress)
                        clipPath(glintClipPath) {
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.72f),
                                        Color.Transparent
                                    ),
                                    start = Offset(sx - 16f, 28f),
                                    end = Offset(sx + 16f, 74f)
                                ),
                                topLeft = Offset(20f, 30f),
                                size = Size(70f, 45f)
                            )
                        }
                    }

                    // 5. Emerald Summit Beacon + Expanding Shockwave Ring
                    if (tl.shockwaveProgress > 0.01f && tl.shockwaveProgress < 0.99f) {
                        drawCircle(
                            color = AlpineEmerald.copy(alpha = (1f - tl.shockwaveProgress) * 0.52f),
                            radius = 4f + tl.shockwaveProgress * 32f,
                            center = beaconCenter,
                            style = shockwaveStroke
                        )
                    }
                    if (tl.beaconPopProgress > 0.01f) {
                        val bp = tl.beaconPopProgress.coerceAtLeast(0f)
                        drawCircle(
                            color = AlpineEmerald.copy(alpha = (0.30f * bp).coerceIn(0f, 0.36f)),
                            radius = 5.0f * bp,
                            center = beaconCenter
                        )
                        drawCircle(
                            color = AlpineEmerald,
                            radius = 2.6f * bp,
                            center = beaconCenter
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun EditorialWordmarkReveal(
    isDark: Boolean,
    timelineProvider: () -> CompassRidgefoldTimeline,
    chromeAlphaProvider: () -> Float,
    modifier: Modifier = Modifier
) {
    // Discretize tracking slightly to avoid needless font layout churn while keeping smooth tighten
    val revealBucket by remember {
        derivedStateOf {
            ((timelineProvider().wordmarkRevealProgress * 24f).roundToInt() / 24f).coerceIn(0f, 1f)
        }
    }
    val letterSpacingSp = lerp(2.2f, -0.6f, revealBucket).sp

    Box(
        modifier = modifier.clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = if (isDark) AlpineTextPrimary else AlpineLightTextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                ) {
                    append("Go")
                }
                withStyle(
                    SpanStyle(
                        color = if (isDark) AlpineSkyAccent else AlpineBlueAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                ) {
                    append("Summit")
                }
            },
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 31.sp,
            letterSpacing = letterSpacingSp,
            modifier = Modifier.graphicsLayer {
                val p = timelineProvider().wordmarkRevealProgress
                alpha = p * chromeAlphaProvider()
                translationY = (1f - p) * 20.dp.toPx()
            }
        )
    }
}

/**
 * Varian B — Precision Coordinates Strip:
 * Clean instrument telemetry (`[ 08°24'S  116°27'E  |  3.726 M ]`) framed solely by
 * minimal corner brackets instead of a heavy solid badge pill.
 */
@Composable
private fun PrecisionCoordinatesStrip(
    isDark: Boolean,
    timelineProvider: () -> CompassRidgefoldTimeline,
    chromeAlphaProvider: () -> Float,
    modifier: Modifier = Modifier
) {
    val currentMeters by remember {
        derivedStateOf {
            (SPLASH_TARGET_ELEVATION_METERS * timelineProvider().altimeterProgress.coerceIn(0f, 1f)).roundToInt()
        }
    }
    val elevationLocked by remember {
        derivedStateOf { timelineProvider().altimeterProgress >= 0.96f }
    }

    val bracketColor = if (isDark) {
        AlpineSkyAccent.copy(alpha = 0.44f)
    } else {
        AlpineBlueAccent.copy(alpha = 0.38f)
    }
    val coordColor = if (isDark) Color(0xFFCBD5E1) else AlpineLightTextSecondary
    val separatorColor = if (isDark) Color(0xFF475569) else Color(0xFF94A3B8)
    val elevColor = when {
        elevationLocked && isDark -> Color(0xFF34D399)
        elevationLocked && !isDark -> Color(0xFF047857)
        isDark -> Color(0xFF93C5FD)
        else -> AlpineBlueAccent
    }

    Row(
        modifier = modifier
            .graphicsLayer {
                val p = timelineProvider().coordinatesRevealProgress
                alpha = p * chromeAlphaProvider()
                translationY = (1f - p) * 8.dp.toPx()
            }
            .drawBehind {
                val w = size.width
                val h = size.height
                val arm = 6.dp.toPx()
                val stroke = 1.1.dp.toPx()

                // Left instrument bracket [
                drawLine(bracketColor, Offset(0f, 0f), Offset(arm, 0f), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(0f, 0f), Offset(0f, h), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(0f, h), Offset(arm, h), stroke, StrokeCap.Round)

                // Right instrument bracket ]
                drawLine(bracketColor, Offset(w - arm, 0f), Offset(w, 0f), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(w, 0f), Offset(w, h), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(w - arm, h), Offset(w, h), stroke, StrokeCap.Round)
            }
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = SPLASH_COORDINATES_LABEL,
            style = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.5.sp,
                letterSpacing = 0.4.sp,
                color = coordColor
            )
        )
        Text(
            text = "|",
            style = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 10.5.sp,
                color = separatorColor
            )
        )
        Text(
            text = "${formatAltimeterMeters(currentMeters)} M",
            style = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                letterSpacing = 0.4.sp,
                color = elevColor,
                fontFeatureSettings = "tnum"
            )
        )
    }
}

@Composable
private fun HeroFlyingLogoToAvatarBadge(
    sourceRect: Rect,
    targetRect: Rect,
    isDarkTheme: Boolean,
    flightProvider: () -> Float,
    density: Density
) {
    val fixedWidthDp = with(density) { sourceRect.width.toDp() }
    val fixedHeightDp = with(density) { sourceRect.height.toDp() }
    val outerRingColor = if (isDarkTheme) AlpineNavyBg else AlpineLightBg

    Box(
        modifier = Modifier
            .size(width = fixedWidthDp, height = fixedHeightDp)
            .graphicsLayer {
                val rawFlight = flightProvider()
                val t = (rawFlight / 0.92f).coerceIn(0f, 1f)
                val currentRect = interpolateHeroRect(sourceRect, targetRect, t)
                val arcLiftPx = sin(t * PI).toFloat() * 24.dp.toPx()

                scaleX = (currentRect.width / size.width).coerceAtLeast(0.02f)
                scaleY = (currentRect.height / size.height).coerceAtLeast(0.02f)
                translationX = currentRect.center.x - size.width / 2f
                translationY = (currentRect.center.y - arcLiftPx) - size.height / 2f
                alpha = if (rawFlight > 0.93f) (1f - (rawFlight - 0.93f) / 0.07f).coerceIn(0f, 1f) else 1f
            },
        contentAlignment = Alignment.Center
    ) {
        // Free-floating unified faceted mark dissolving cleanly into the blue circular badge
        GoSummitBrandMark(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val morph = (flightProvider() / 0.92f).coerceIn(0f, 1f)
                    alpha = (1f - morph / 0.55f).coerceIn(0f, 1f)
                },
            onDarkSurface = isDarkTheme
        )

        // Proportional 104dp representation of the 20dp HomeScreen corner badge
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val morph = (flightProvider() / 0.92f).coerceIn(0f, 1f)
                    alpha = ((morph - 0.18f) / 0.36f).coerceIn(0f, 1f)
                }
                .clip(CircleShape)
                .background(outerRingColor)
                .padding(10.dp)
                .clip(CircleShape)
                .background(AlpineBlueAccent),
            contentAlignment = Alignment.Center
        ) {
            GoSummitBrandMark(
                modifier = Modifier.size(78.dp),
                onDarkSurface = true,
                monochromeOnAccent = true
            )
        }
    }
}

@Composable
private fun HeroFlyingLogoToLoginHeader(
    sourceRect: Rect,
    targetRect: Rect,
    flightProvider: () -> Float,
    density: Density
) {
    val fixedWidthDp = with(density) { sourceRect.width.toDp() }
    val fixedHeightDp = with(density) { sourceRect.height.toDp() }

    Box(
        modifier = Modifier
            .size(width = fixedWidthDp, height = fixedHeightDp)
            .graphicsLayer {
                val rawFlight = flightProvider()
                val t = (rawFlight / 0.92f).coerceIn(0f, 1f)
                val currentRect = interpolateHeroRect(sourceRect, targetRect, t)
                val arcLiftPx = sin(t * PI).toFloat() * 26.dp.toPx()

                scaleX = (currentRect.width / size.width).coerceAtLeast(0.02f)
                scaleY = (currentRect.height / size.height).coerceAtLeast(0.02f)
                translationX = currentRect.center.x - size.width / 2f
                translationY = (currentRect.center.y - arcLiftPx) - size.height / 2f
                alpha = if (rawFlight > 0.93f) (1f - (rawFlight - 0.93f) / 0.07f).coerceIn(0f, 1f) else 1f
            },
        contentAlignment = Alignment.Center
    ) {
        // Glass border frame fading in as the faceted mark lands inside AuthLayout's 48dp header box
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val morph = (flightProvider() / 0.92f).coerceIn(0f, 1f)
                    alpha = ((morph - 0.18f) / 0.42f).coerceIn(0f, 1f)
                },
            shape = RoundedCornerShape(32.dp),
            color = SplashDarkSlateBg.copy(alpha = 0.80f),
            border = BorderStroke(
                width = 3.0.dp,
                brush = Brush.linearGradient(
                    colors = listOf(AlpineSkyAccent, AlpineBlueAccent, Color(0xFF6366F1))
                )
            )
        ) {}

        // Continuous unified faceted mark with zero crossfade break during flight!
        GoSummitBrandMark(
            modifier = Modifier.size(82.dp),
            onDarkSurface = true
        )
    }
}
