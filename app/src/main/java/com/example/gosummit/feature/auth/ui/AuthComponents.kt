package com.example.gosummit.feature.auth.ui

import android.animation.ValueAnimator
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.gosummit.core.common.GoSummitBrandMark
import com.example.gosummit.core.common.pressScale
import com.example.gosummit.core.navigation.LocalHeroTransition
import com.example.gosummit.core.navigation.SplashPhase
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.LiquidGlassTier
import com.example.gosummit.ui.theme.LocalGoSummitHazeState
import com.example.gosummit.ui.theme.liquidGlass
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin

internal val AuthNavy = Color(0xFF060B16)
internal val AuthCard = Color(0xFF111A2E)
internal val AuthBlue = Color(0xFF2563EB)
internal val AuthBlueLight = Color(0xFF3B82F6)
internal val AuthSky = Color(0xFF60A5FA)
internal val AuthEmerald = Color(0xFF10B981)
internal val AuthEmeraldText = Color(0xFF34D399)
internal val AuthMuted = Color(0xFF94A3B8)
internal val AuthBorder = Color(0xFF22304D)
internal val AuthEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

// Luxury Tempo Preset constants for KineticCompassBackdrop (symmetrical top-center crown)
internal const val AUTH_COMPASS_BEZEL_PERIOD_SEC = 48f
internal const val AUTH_COMPASS_INNER_PERIOD_SEC = 32f
internal const val AUTH_COMPASS_ARC_PERIOD_SEC = 16f
internal const val AUTH_COMPASS_IMPULSE_DEGREES = 45f

// Lower Horizon Option 01 (Luminous Ridge Silhouette & Summit Beacon) — Subtle Intensity + Dynamic Tempo
internal const val AUTH_RIDGE_SUBTLE_INTENSITY = 0.68f
internal const val AUTH_RIDGE_REGISTER_DIM_FACTOR = 0.72f
internal const val AUTH_RIDGE_DYNAMIC_TEMPO = 1.65f
private const val AUTH_RIDGE_CLOCK_WRAP_SEC = 10_000f

internal data class AuthCompassAngles(
    val bezelDeg: Float,
    val innerDeg: Float,
    val arcDeg: Float
)

internal fun normalizeDegrees(degrees: Float): Float {
    val mod = degrees % 360f
    return if (mod < 0f) mod + 360f else mod
}

internal fun advanceAuthCompassAngles(
    current: AuthCompassAngles,
    dtSeconds: Float
): AuthCompassAngles {
    val safeDt = dtSeconds.coerceIn(0f, 0.05f)
    return AuthCompassAngles(
        bezelDeg = normalizeDegrees(current.bezelDeg + (safeDt / AUTH_COMPASS_BEZEL_PERIOD_SEC) * 360f),
        innerDeg = normalizeDegrees(current.innerDeg - (safeDt / AUTH_COMPASS_INNER_PERIOD_SEC) * 360f),
        arcDeg = normalizeDegrees(current.arcDeg + (safeDt / AUTH_COMPASS_ARC_PERIOD_SEC) * 360f)
    )
}

internal fun advanceAuthRidgeClock(currentSec: Float, dtSeconds: Float): Float {
    val safeDt = dtSeconds.coerceIn(0f, 0.05f)
    return (currentSec + safeDt * AUTH_RIDGE_DYNAMIC_TEMPO) % AUTH_RIDGE_CLOCK_WRAP_SEC
}

internal fun effectiveAuthRidgeIntensity(isRegisterMode: Boolean): Float {
    return AUTH_RIDGE_SUBTLE_INTENSITY * if (isRegisterMode) AUTH_RIDGE_REGISTER_DIM_FACTOR else 1f
}

internal fun computeTopCrownCenter(width: Float, topOffsetPx: Float): Offset {
    return Offset(x = width * 0.50f, y = topOffsetPx)
}

private data class RidgeMistParticle(
    val xFrac: Float,
    val yOffset: Float,
    val radiusDp: Float,
    val speed: Float,
    val isEmerald: Boolean,
    val phase: Float
)

private val AUTH_RIDGE_MIST_PARTICLES = List(24) { i ->
    RidgeMistParticle(
        xFrac = ((i * 37.3f + 11f) % 100f) / 100f,
        yOffset = ((i * 53.7f + 7f) % 100f) / 100f,
        radiusDp = 0.85f + (i % 3) * 0.55f,
        speed = 0.018f + (i % 5) * 0.007f,
        isEmerald = i % 3 == 0,
        phase = i * 1.1f
    )
}

internal fun sampleRidgePolyline(
    xs: FloatArray,
    ys: FloatArray,
    cumLens: FloatArray,
    totalLen: Float,
    fraction: Float
): Offset {
    if (xs.isEmpty() || totalLen <= 0f) return Offset.Zero
    val target = fraction.coerceIn(0f, 1f) * totalLen
    for (i in 1 until xs.size) {
        if (target <= cumLens[i]) {
            val segLen = (cumLens[i] - cumLens[i - 1]).coerceAtLeast(0.0001f)
            val local = (target - cumLens[i - 1]) / segLen
            return Offset(
                x = xs[i - 1] + (xs[i] - xs[i - 1]) * local,
                y = ys[i - 1] + (ys[i] - ys[i - 1]) * local
            )
        }
    }
    return Offset(xs.last(), ys.last())
}

/**
 * Shared Alpine Chronograph chrome: stays outside the form transition so the brand
 * header (`auth-brand`) never shifts between Masuk Akun and Daftar Baru modes.
 */
@Composable
internal fun AuthLayout(
    register: Boolean,
    onModeSelected: (Boolean) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val loginScroll = rememberScrollState()
    val registerScroll = rememberScrollState()
    val heroCoordinator = LocalHeroTransition.current
    val authHazeState = rememberHazeState()

    // Reactive spring impulse (+45° on Register, -45° back on Login)
    val compassImpulse = remember { Animatable(0f) }
    val previousMode = remember { arrayOf<Boolean?>(null) }
    LaunchedEffect(register) {
        val prev = previousMode[0]
        previousMode[0] = register
        if (prev != null && prev != register) {
            val delta = if (register) AUTH_COMPASS_IMPULSE_DEGREES else -AUTH_COMPASS_IMPULSE_DEGREES
            compassImpulse.animateTo(
                targetValue = compassImpulse.targetValue + delta,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
    }

    val landingScaleProvider = remember(heroCoordinator) {
        {
            if (heroCoordinator != null && heroCoordinator.phase != SplashPhase.COMPLETED) {
                val reveal = heroCoordinator.destinationRevealFraction(0.18f, 0.92f)
                lerp(1.18f, 1.0f, reveal)
            } else {
                1.0f
            }
        }
    }

    val ridgeIntensity by animateFloatAsState(
        targetValue = effectiveAuthRidgeIntensity(register),
        animationSpec = tween(durationMillis = 320, easing = AuthEasing),
        label = "auth-ridge-intensity"
    )

    Surface(modifier.fillMaxSize(), color = AuthNavy) {
        Box(Modifier.fillMaxSize()) {
            // Layer 0: Kinetic Top-Crown Chronograph + Lower Luminous Ridge Silhouette inside hazeSource
            KineticCompassBackdrop(
                impulseDegreesProvider = { compassImpulse.value },
                landingScaleProvider = landingScaleProvider,
                ridgeIntensityProvider = { ridgeIntensity },
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = authHazeState)
            )

            CompositionLocalProvider(LocalGoSummitHazeState provides authHazeState) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .imePadding(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        Modifier
                            .widthIn(max = 480.dp)
                            .fillMaxWidth()
                            .verticalScroll(if (register) registerScroll else loginScroll)
                            .testTag("auth-content")
                            .padding(horizontal = 24.dp)
                            .padding(top = 18.dp, bottom = 28.dp)
                    ) {
                        // Brand Row + Precision Coordinate Micro-Tag (fixed 48dp height keeps auth-brand bounds rock-solid)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .testTag("auth-brand"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    Modifier
                                        .size(48.dp)
                                        .onGloballyPositioned { coords ->
                                            if (coords.isAttached) {
                                                heroCoordinator?.loginLogoBounds = coords.boundsInRoot()
                                            }
                                        }
                                        .graphicsLayer {
                                            alpha = if (heroCoordinator?.shouldHideDestinationHeroLogo == true) 0f else 1f
                                        }
                                        .border(
                                            1.4.dp,
                                            Brush.linearGradient(listOf(AuthSky, AuthBlue, Color(0xFF6366F1))),
                                            RoundedCornerShape(15.dp)
                                        )
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    Color(0xFF182644).copy(alpha = 0.80f),
                                                    AuthNavy.copy(alpha = 0.88f)
                                                )
                                            ),
                                            RoundedCornerShape(15.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    GoSummitBrandMark(
                                        modifier = Modifier.size(38.dp),
                                        onDarkSurface = true
                                    )
                                }
                                Column(
                                    modifier = Modifier.graphicsLayer {
                                        alpha = heroCoordinator?.destinationRevealFraction(0.45f, 0.92f) ?: 1f
                                    },
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                                                append("Go")
                                            }
                                            withStyle(SpanStyle(color = AuthSky, fontWeight = FontWeight.ExtraBold)) {
                                                append("Summit")
                                            }
                                        },
                                        style = MaterialTheme.typography.headlineMedium,
                                        letterSpacing = (-0.8).sp
                                    )
                                    Text(
                                        text = "PORTAL PENDAKIAN RESMI",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 9.5.sp,
                                        letterSpacing = 0.8.sp,
                                        color = AuthMuted,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            AuthInstrumentTag(
                                text = if (register) "REG • PASPOR" else "08°24'S • 3.726M",
                                emeraldAccent = register,
                                modifier = Modifier.graphicsLayer {
                                    alpha = heroCoordinator?.destinationRevealFraction(0.48f, 0.94f) ?: 1f
                                }
                            )
                        }

                        Spacer(Modifier.height(26.dp))

                        Box(
                            modifier = Modifier.graphicsLayer {
                                val active = heroCoordinator != null && heroCoordinator.phase != SplashPhase.COMPLETED
                                if (active) {
                                    val headerReveal = heroCoordinator.destinationRevealFraction(0.50f, 0.95f)
                                    alpha = headerReveal
                                    translationY = (1f - headerReveal) * 16.dp.toPx()
                                } else {
                                    alpha = 1f
                                    translationY = 0f
                                }
                            }
                        ) {
                            Column {
                                AnimatedContent(
                                    targetState = register,
                                    transitionSpec = { fadeIn(tween(220, 60)) togetherWith fadeOut(tween(140)) },
                                    label = "auth-heading"
                                ) { isRegister ->
                                    AuthHeading(
                                        if (isRegister) "Mulai petualanganmu" else "Selamat datang kembali",
                                        if (isRegister) "Buat akun untuk memesan tiket pendakian." else "Masuk untuk melanjutkan petualanganmu."
                                    )
                                }
                                Spacer(Modifier.height(20.dp))
                                AuthModeSwitcher(register, enabled, onModeSelected)
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        Box(
                            modifier = Modifier.graphicsLayer {
                                val active = heroCoordinator != null && heroCoordinator.phase != SplashPhase.COMPLETED
                                if (active) {
                                    val formReveal = heroCoordinator.destinationRevealFraction(0.62f, 1.0f)
                                    alpha = formReveal
                                    translationY = (1f - formReveal) * 24.dp.toPx()
                                } else {
                                    alpha = 1f
                                    translationY = 0f
                                }
                            }
                        ) {
                            Column(content = content)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Bracketed precision telemetry micro-tag matching SplashScreen's Varian B instrument style.
 */
@Composable
internal fun AuthInstrumentTag(
    text: String,
    emeraldAccent: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bracketColor = if (emeraldAccent) {
        AuthEmerald.copy(alpha = 0.52f)
    } else {
        AuthSky.copy(alpha = 0.44f)
    }
    val textColor = if (emeraldAccent) Color(0xFF6EE7B7) else Color(0xFF93C5FD)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF0F172A).copy(alpha = 0.48f))
            .drawBehind {
                val stroke = 1.1.dp.toPx()
                drawLine(bracketColor, Offset(0f, 0f), Offset(0f, size.height), stroke)
                drawLine(bracketColor, Offset(size.width, 0f), Offset(size.width, size.height), stroke)
            }
            .padding(horizontal = 8.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 9.sp,
                letterSpacing = 0.4.sp,
                color = textColor,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1
        )
    }
}

/**
 * 4-Layer Counter-Rotating Kinetic Chronograph Backdrop positioned as a symmetrical
 * top-center crown ("Mahkota Atas Tengah") using the Luxury tempo preset (48s / 32s / 16s).
 *
 * - Runs strictly in `drawWithCache` / `onDrawBehind` (zero form recompositions, zero allocations).
 * - Automatically pauses when not RESUMED or when OS Reduced Motion is enabled.
 */
@Composable
internal fun KineticCompassBackdrop(
    modifier: Modifier = Modifier,
    impulseDegreesProvider: () -> Float = { 0f },
    landingScaleProvider: () -> Float = { 1f },
    ridgeIntensityProvider: () -> Float = { AUTH_RIDGE_SUBTLE_INTENSITY }
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val bezelDegState = remember { mutableFloatStateOf(0f) }
    val innerDegState = remember { mutableFloatStateOf(0f) }
    val arcDegState = remember { mutableFloatStateOf(40f) }
    val auroraPhaseState = remember { mutableFloatStateOf(0f) }
    val ridgeTimeState = remember { mutableFloatStateOf(0f) }

    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var previousNanos = 0L
            while (isActive && ValueAnimator.areAnimatorsEnabled()) {
                withFrameNanos { now ->
                    if (previousNanos != 0L) {
                        val dtSec = ((now - previousNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                        val next = advanceAuthCompassAngles(
                            current = AuthCompassAngles(
                                bezelDeg = bezelDegState.floatValue,
                                innerDeg = innerDegState.floatValue,
                                arcDeg = arcDegState.floatValue
                            ),
                            dtSeconds = dtSec
                        )
                        bezelDegState.floatValue = next.bezelDeg
                        innerDegState.floatValue = next.innerDeg
                        arcDegState.floatValue = next.arcDeg
                        auroraPhaseState.floatValue = (auroraPhaseState.floatValue + dtSec / 28f) % 1f
                        ridgeTimeState.floatValue = advanceAuthRidgeClock(ridgeTimeState.floatValue, dtSec)
                    }
                    previousNanos = now
                }
            }
        }
    }

    val textMeasurer = rememberTextMeasurer()
    val cardinalStyle = remember {
        TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 8.5.sp
        )
    }
    val summitTagStyle = remember {
        TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 8.5.sp,
            letterSpacing = 0.4.sp
        )
    }
    val northLayout = remember(textMeasurer, cardinalStyle) { textMeasurer.measure("N", cardinalStyle) }
    val eastLayout = remember(textMeasurer, cardinalStyle) { textMeasurer.measure("E", cardinalStyle) }
    val southLayout = remember(textMeasurer, cardinalStyle) { textMeasurer.measure("S", cardinalStyle) }
    val westLayout = remember(textMeasurer, cardinalStyle) { textMeasurer.measure("W", cardinalStyle) }
    val summitTagLayout = remember(textMeasurer, summitTagStyle) { textMeasurer.measure("3.726M ▲", summitTagStyle) }

    Box(
        modifier = modifier
            .background(AuthNavy)
            .drawWithCache {
                val w = size.width
                val h = size.height

                // Symmetrical Top-Center Crown ("Mahkota Atas Tengah")
                val crownCenter = computeTopCrownCenter(w, (-18).dp.toPx())
                val baseOuterR = minOf(w * 0.54f, 198.dp.toPx())

                // Ambient Alpine Aurora Orbs (zero per-frame Brush allocation)
                val orb1Center = Offset(w * 0.14f, h * 0.12f)
                val orb1Radius = w * 0.85f
                val orb1Brush = Brush.radialGradient(
                    colors = listOf(AuthBlue.copy(alpha = 0.24f), Color(0xFF1D4ED8).copy(alpha = 0.06f), Color.Transparent),
                    center = orb1Center,
                    radius = orb1Radius
                )
                val orb2Center = Offset(w * 0.88f, h * 0.28f)
                val orb2Radius = w * 0.78f
                val orb2Brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.17f), Color(0xFF0284C7).copy(alpha = 0.04f), Color.Transparent),
                    center = orb2Center,
                    radius = orb2Radius
                )
                val orb3Center = Offset(w * 0.20f, h * 0.82f)
                val orb3Radius = w * 0.82f
                val orb3Brush = Brush.radialGradient(
                    colors = listOf(AuthEmerald.copy(alpha = 0.13f), Color(0xFF059669).copy(alpha = 0.03f), Color.Transparent),
                    center = orb3Center,
                    radius = orb3Radius
                )
                val orb4Center = Offset(w * 0.84f, h * 0.92f)
                val orb4Radius = w * 0.72f
                val orb4Brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF4F46E5).copy(alpha = 0.14f), Color(0xFF3730A3).copy(alpha = 0.03f), Color.Transparent),
                    center = orb4Center,
                    radius = orb4Radius
                )

                val dialHaloRadius = baseOuterR + 40.dp.toPx()
                val dialHaloBrush = Brush.radialGradient(
                    colors = listOf(
                        AuthBlue.copy(alpha = 0.18f),
                        AuthEmerald.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = crownCenter,
                    radius = dialHaloRadius
                )

                val outerRimStroke = Stroke(width = 1.dp.toPx())
                val innerDashStroke = Stroke(
                    width = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.5.dp.toPx(), 7.dp.toPx()))
                )
                val coreRimStroke = Stroke(width = 0.85.dp.toPx())
                val oppArcStroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)

                val majorLen = 10.5.dp.toPx()
                val midLen = 6.dp.toPx()
                val minorLen = 3.dp.toPx()
                val majorW = 1.5.dp.toPx()
                val minorW = 0.85.dp.toPx()
                val tickInset = 3.dp.toPx()
                val cardinalInset = 21.dp.toPx()
                val arcInset = 1.dp.toPx()
                val beaconHaloR = 11.dp.toPx()
                val beaconCoreR = 2.4.dp.toPx()
                val driftPx = 11.dp.toPx()

                // Precompute 72 tick unit vectors & 24 arc sweep segment strokes (0 per-frame allocations)
                val cosTable = FloatArray(72) { i -> cos((i * 5.0 * PI) / 180.0).toFloat() }
                val sinTable = FloatArray(72) { i -> sin((i * 5.0 * PI) / 180.0).toFloat() }
                val arcSegments = 24
                val arcSegmentStrokes = Array(arcSegments) { s ->
                    val u1 = (s + 1f) / arcSegments
                    Stroke(width = (1.1f + u1 * 1.4f).dp.toPx(), cap = StrokeCap.Round)
                }
                val arcSegmentColors = Array(arcSegments) { s ->
                    val u1 = (s + 1f) / arcSegments
                    val alpha = u1.toDouble().pow(1.8).toFloat() * 0.62f
                    if (u1 > 0.65f) AuthEmerald.copy(alpha = alpha) else AuthSky.copy(alpha = alpha)
                }

                // Pre-allocated Lower Horizon Option 01 (Luminous Ridge Silhouette & Summit Beacon) assets
                val ridgePadX = 20.dp.toPx()
                val ridgeShiftMaxPx = 14.dp.toPx()
                val ridgeBreatheMaxPx = 4.dp.toPx()
                val mistDriftPx = 7.dp.toPx()
                val summitBeaconMinR = 5.dp.toPx()
                val summitBeaconSpanR = 26.dp.toPx()
                val summitGlowR = 16.dp.toPx()
                val summitCoreR = 2.5.dp.toPx()
                val summitRingStroke = Stroke(width = 1.15.dp.toPx())
                val summitLabelOffsetX = 10.dp.toPx()
                val summitLabelOffsetY = 12.dp.toPx()

                val farRidgeStroke = Stroke(width = 0.9.dp.toPx(), join = StrokeJoin.Round)
                val midRidgeStroke = Stroke(width = 1.1.dp.toPx(), join = StrokeJoin.Round)
                val foreRidgeStroke = Stroke(width = 1.0.dp.toPx(), join = StrokeJoin.Round)
                val facetStroke = Stroke(width = 0.85.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

                val farFillBrush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF1E3A8A).copy(alpha = 0.22f), AuthNavy.copy(alpha = 0.96f)),
                    startY = h * 0.72f,
                    endY = h
                )
                val midFillBrush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F2242).copy(alpha = 0.62f), AuthNavy.copy(alpha = 0.98f)),
                    startY = h * 0.75f,
                    endY = h
                )
                val foreFillBrush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A1426).copy(alpha = 0.88f), Color(0xFF050912)),
                    startY = h * 0.85f,
                    endY = h
                )
                val horizonGlowCenter = Offset(w * 0.56f, h * 0.77f)
                val horizonGlowRadius = w * 0.56f
                val horizonGlowBrush = Brush.radialGradient(
                    colors = listOf(
                        AuthEmerald.copy(alpha = 0.14f),
                        AuthBlueLight.copy(alpha = 0.09f),
                        Color.Transparent
                    ),
                    center = horizonGlowCenter,
                    radius = horizonGlowRadius
                )

                val farFillPath = Path()
                val farStrokePath = Path()
                val midFillPath = Path()
                val midStrokePath = Path()
                val foreFillPath = Path()
                val foreStrokePath = Path()
                val facetPath = Path()

                val farXs = FloatArray(7)
                val farYs = FloatArray(7)
                val midXs = FloatArray(7)
                val midYs = FloatArray(7)
                val midCumLens = FloatArray(7)
                val foreXs = FloatArray(6)
                val foreYs = FloatArray(6)

                val pulseSteps = 22
                val pulseWidths = FloatArray(pulseSteps) { s ->
                    val ratio = (s + 1f) / pulseSteps
                    (1.1f + ratio * 1.5f).dp.toPx()
                }
                val pulseAlphaFactors = FloatArray(pulseSteps) { s ->
                    val ratio = (s + 1f) / pulseSteps
                    ratio * ratio * 0.72f
                }
                val particleRadiiPx = FloatArray(AUTH_RIDGE_MIST_PARTICLES.size) { i ->
                    AUTH_RIDGE_MIST_PARTICLES[i].radiusDp.dp.toPx()
                }

                onDrawBehind {
                    val phaseRad = auroraPhaseState.floatValue * 2f * PI.toFloat()
                    val driftX = sin(phaseRad) * driftPx
                    val driftY = cos(phaseRad) * driftPx * 0.75f

                    // Ambient Aurora Orbs
                    drawCircle(brush = orb1Brush, radius = orb1Radius, center = Offset(orb1Center.x + driftX, orb1Center.y + driftY))
                    drawCircle(brush = orb2Brush, radius = orb2Radius, center = Offset(orb2Center.x - driftX, orb2Center.y + driftY * 0.6f))
                    drawCircle(brush = orb3Brush, radius = orb3Radius, center = Offset(orb3Center.x - driftX * 0.5f, orb3Center.y - driftY))
                    drawCircle(brush = orb4Brush, radius = orb4Radius, center = Offset(orb4Center.x + driftX * 0.4f, orb4Center.y))

                    // Soft Halo Behind Top-Center Crown
                    drawCircle(brush = dialHaloBrush, radius = dialHaloRadius, center = crownCenter)

                    val scale = landingScaleProvider().coerceIn(0.85f, 1.35f)
                    val outerR = baseOuterR * scale
                    val innerR = outerR * 0.74f
                    val coreR = outerR * 0.48f
                    val impulse = impulseDegreesProvider()

                    // Layer 1: Outer 72-Tick Precision Bezel (Slow Clockwise 48s + Mode Impulse)
                    val bezelRot = bezelDegState.floatValue + impulse * 0.45f
                    rotate(degrees = bezelRot, pivot = crownCenter) {
                        drawCircle(
                            color = Color(0xFF93C5FD).copy(alpha = 0.14f),
                            radius = outerR,
                            center = crownCenter,
                            style = outerRimStroke
                        )

                        val rOut = outerR - tickInset
                        for (i in 0 until 72) {
                            val isMajor = i % 18 == 0
                            val isMid = i % 6 == 0
                            val tickLen = when {
                                isMajor -> majorLen
                                isMid -> midLen
                                else -> minorLen
                            }
                            val c = cosTable[i]
                            val s = sinTable[i]
                            val rIn = rOut - tickLen
                            val tickColor = when {
                                i == 0 -> AuthEmerald.copy(alpha = 0.72f)
                                isMajor -> Color(0xFFBAE6FD).copy(alpha = 0.42f)
                                isMid -> AuthMuted.copy(alpha = 0.24f)
                                else -> AuthMuted.copy(alpha = 0.13f)
                            }
                            drawLine(
                                color = tickColor,
                                start = Offset(crownCenter.x + c * rIn, crownCenter.y + s * rIn),
                                end = Offset(crownCenter.x + c * rOut, crownCenter.y + s * rOut),
                                strokeWidth = if (isMajor) majorW else minorW,
                                cap = StrokeCap.Round
                            )
                        }

                        // Upright Counter-Rotated Cardinal Labels (N / E / S / W)
                        val labelR = outerR - cardinalInset
                        val nPos = Offset(crownCenter.x + labelR, crownCenter.y)
                        val ePos = Offset(crownCenter.x, crownCenter.y + labelR)
                        val sPos = Offset(crownCenter.x - labelR, crownCenter.y)
                        val wPos = Offset(crownCenter.x, crownCenter.y - labelR)

                        rotate(degrees = -bezelRot, pivot = nPos) {
                            drawText(northLayout, color = AuthEmeraldText.copy(alpha = 0.76f), topLeft = Offset(nPos.x - northLayout.size.width / 2f, nPos.y - northLayout.size.height / 2f))
                        }
                        rotate(degrees = -bezelRot, pivot = ePos) {
                            drawText(eastLayout, color = AuthMuted.copy(alpha = 0.42f), topLeft = Offset(ePos.x - eastLayout.size.width / 2f, ePos.y - eastLayout.size.height / 2f))
                        }
                        rotate(degrees = -bezelRot, pivot = sPos) {
                            drawText(southLayout, color = AuthMuted.copy(alpha = 0.42f), topLeft = Offset(sPos.x - southLayout.size.width / 2f, sPos.y - southLayout.size.height / 2f))
                        }
                        rotate(degrees = -bezelRot, pivot = wPos) {
                            drawText(westLayout, color = AuthMuted.copy(alpha = 0.42f), topLeft = Offset(wPos.x - westLayout.size.width / 2f, wPos.y - westLayout.size.height / 2f))
                        }
                    }

                    // Layer 2: Inner Dashed Telemetry Ring (Counter-Clockwise 32s) + Core Hairline
                    val innerRot = innerDegState.floatValue - impulse * 0.30f
                    rotate(degrees = innerRot, pivot = crownCenter) {
                        drawCircle(
                            color = AuthSky.copy(alpha = 0.14f),
                            radius = innerR,
                            center = crownCenter,
                            style = innerDashStroke
                        )
                        drawCircle(
                            color = Color(0xFF93C5FD).copy(alpha = 0.08f),
                            radius = coreR,
                            center = crownCenter,
                            style = coreRimStroke
                        )
                    }

                    // Layer 3: Luminous Sweeping Sky -> Emerald Arc (16s) + Orbiting Tip Beacon
                    val leadDeg = arcDegState.floatValue + impulse
                    val sweepSpanDeg = 73f
                    val arcR = outerR - arcInset
                    val arcTopLeft = Offset(crownCenter.x - arcR, crownCenter.y - arcR)
                    val arcSize = Size(arcR * 2f, arcR * 2f)
                    val segSweep = sweepSpanDeg / arcSegments

                    for (s in 0 until arcSegments) {
                        val segStart = leadDeg - sweepSpanDeg + s * segSweep
                        drawArc(
                            color = arcSegmentColors[s],
                            startAngle = segStart,
                            sweepAngle = segSweep + 0.6f,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = arcSegmentStrokes[s]
                        )
                    }

                    // Orbiting Glowing Emerald Beacon at leading tip
                    val leadRad = (leadDeg * PI) / 180.0
                    val tipPos = Offset(
                        x = crownCenter.x + cos(leadRad).toFloat() * arcR,
                        y = crownCenter.y + sin(leadRad).toFloat() * arcR
                    )
                    drawCircle(
                        color = AuthEmeraldText.copy(alpha = 0.26f),
                        radius = beaconHaloR,
                        center = tipPos
                    )
                    drawCircle(
                        color = Color(0xFFA7F3D0),
                        radius = beaconCoreR,
                        center = tipPos
                    )

                    // Opposing faint blue counter-arc on inner ring
                    val oppDeg = -leadDeg * 0.8f + 180f
                    val innerTopLeft = Offset(crownCenter.x - innerR, crownCenter.y - innerR)
                    val innerSize = Size(innerR * 2f, innerR * 2f)
                    drawArc(
                        color = AuthSky.copy(alpha = 0.24f),
                        startAngle = oppDeg - 42f,
                        sweepAngle = 42f,
                        useCenter = false,
                        topLeft = innerTopLeft,
                        size = innerSize,
                        style = oppArcStroke
                    )

                    // =====================================================================
                    // Layer 4: Lower Horizon — Luminous Ridge Silhouette & Summit Beacon
                    // (Subtle intensity + Dynamic 1.65x tempo, zero per-frame allocation)
                    // =====================================================================
                    val ridgeInten = ridgeIntensityProvider().coerceIn(0f, 1.4f)
                    if (ridgeInten > 0.01f) {
                        val rt = ridgeTimeState.floatValue
                        val parallaxShift = sin((impulse * PI / 180.0)).toFloat() * ridgeShiftMaxPx
                        val breathe = sin(rt * 0.45f) * ridgeBreatheMaxPx

                        // Ambient horizon glow behind central peak
                        drawCircle(
                            brush = horizonGlowBrush,
                            radius = horizonGlowRadius,
                            center = Offset(horizonGlowCenter.x + parallaxShift * 0.5f, horizonGlowCenter.y + breathe * 0.5f),
                            alpha = ridgeInten.coerceAtMost(1f)
                        )

                        // Far geometric ridge (subtle counter-parallax)
                        farXs[0] = -ridgePadX; farYs[0] = h * 0.89f
                        farXs[1] = w * 0.14f - parallaxShift * 0.35f; farYs[1] = h * 0.81f - breathe * 0.4f
                        farXs[2] = w * 0.31f - parallaxShift * 0.35f; farYs[2] = h * 0.85f
                        farXs[3] = w * 0.54f - parallaxShift * 0.35f; farYs[3] = h * 0.74f - breathe * 0.6f
                        farXs[4] = w * 0.72f - parallaxShift * 0.35f; farYs[4] = h * 0.82f
                        farXs[5] = w * 0.89f - parallaxShift * 0.35f; farYs[5] = h * 0.77f - breathe * 0.3f
                        farXs[6] = w + ridgePadX; farYs[6] = h * 0.86f

                        farFillPath.reset()
                        farStrokePath.reset()
                        farFillPath.moveTo(farXs[0], farYs[0])
                        farStrokePath.moveTo(farXs[0], farYs[0])
                        for (i in 1 until 7) {
                            farFillPath.lineTo(farXs[i], farYs[i])
                            farStrokePath.lineTo(farXs[i], farYs[i])
                        }
                        farFillPath.lineTo(w + ridgePadX, h + ridgePadX)
                        farFillPath.lineTo(-ridgePadX, h + ridgePadX)
                        farFillPath.close()
                        drawPath(path = farFillPath, brush = farFillBrush, alpha = ridgeInten.coerceAtMost(1f))
                        drawPath(path = farStrokePath, color = AuthSky.copy(alpha = 0.16f * ridgeInten), style = farRidgeStroke)

                        // Mid origami ridge (main peak + ridgefold facet line)
                        midXs[0] = -ridgePadX; midYs[0] = h * 0.93f
                        midXs[1] = w * 0.18f + parallaxShift * 0.45f; midYs[1] = h * 0.83f + breathe * 0.35f
                        midXs[2] = w * 0.36f + parallaxShift * 0.45f; midYs[2] = h * 0.89f
                        midXs[3] = w * 0.56f + parallaxShift * 0.45f; midYs[3] = h * 0.77f + breathe * 0.5f
                        midXs[4] = w * 0.76f + parallaxShift * 0.45f; midYs[4] = h * 0.86f
                        midXs[5] = w * 0.92f + parallaxShift * 0.45f; midYs[5] = h * 0.81f + breathe * 0.25f
                        midXs[6] = w + ridgePadX; midYs[6] = h * 0.90f

                        midFillPath.reset()
                        midStrokePath.reset()
                        midFillPath.moveTo(midXs[0], midYs[0])
                        midStrokePath.moveTo(midXs[0], midYs[0])
                        midCumLens[0] = 0f
                        var midTotalLen = 0f
                        for (i in 1 until 7) {
                            midFillPath.lineTo(midXs[i], midYs[i])
                            midStrokePath.lineTo(midXs[i], midYs[i])
                            midTotalLen += hypot(midXs[i] - midXs[i - 1], midYs[i] - midYs[i - 1])
                            midCumLens[i] = midTotalLen
                        }
                        midFillPath.lineTo(w + ridgePadX, h + ridgePadX)
                        midFillPath.lineTo(-ridgePadX, h + ridgePadX)
                        midFillPath.close()
                        drawPath(path = midFillPath, brush = midFillBrush, alpha = (ridgeInten * 1.15f).coerceAtMost(1f))
                        drawPath(path = midStrokePath, color = AuthSky.copy(alpha = 0.26f * ridgeInten), style = midRidgeStroke)

                        // Origami ridgefold crease downward from summit
                        facetPath.reset()
                        facetPath.moveTo(midXs[3], midYs[3])
                        facetPath.lineTo(midXs[3] - w * 0.06f, h * 0.91f)
                        facetPath.lineTo(midXs[3] + w * 0.09f, h)
                        drawPath(path = facetPath, color = Color(0xFF93C5FD).copy(alpha = 0.14f * ridgeInten), style = facetStroke)

                        // Foreground framing silhouette
                        foreXs[0] = -ridgePadX; foreYs[0] = h * 0.96f
                        foreXs[1] = w * 0.22f + parallaxShift * 0.9f; foreYs[1] = h * 0.89f - breathe * 0.25f
                        foreXs[2] = w * 0.44f + parallaxShift * 0.9f; foreYs[2] = h * 0.94f
                        foreXs[3] = w * 0.69f + parallaxShift * 0.9f; foreYs[3] = h * 0.87f - breathe * 0.3f
                        foreXs[4] = w * 0.88f + parallaxShift * 0.9f; foreYs[4] = h * 0.92f
                        foreXs[5] = w + ridgePadX; foreYs[5] = h * 0.96f

                        foreFillPath.reset()
                        foreStrokePath.reset()
                        foreFillPath.moveTo(foreXs[0], foreYs[0])
                        foreStrokePath.moveTo(foreXs[0], foreYs[0])
                        for (i in 1 until 6) {
                            foreFillPath.lineTo(foreXs[i], foreYs[i])
                            foreStrokePath.lineTo(foreXs[i], foreYs[i])
                        }
                        foreFillPath.lineTo(w + ridgePadX, h + ridgePadX)
                        foreFillPath.lineTo(-ridgePadX, h + ridgePadX)
                        foreFillPath.close()
                        drawPath(path = foreFillPath, brush = foreFillBrush)
                        drawPath(path = foreStrokePath, color = AuthEmeraldText.copy(alpha = 0.18f * ridgeInten), style = foreRidgeStroke)

                        // Luminous traveling trail pulse gliding along mid ridge
                        val pulseProgress = (rt * 0.14f) % 1f
                        val tailSpan = 0.22f
                        for (s in 0 until pulseSteps) {
                            val u0 = pulseProgress - tailSpan + (s.toFloat() / pulseSteps) * tailSpan
                            val u1 = pulseProgress - tailSpan + ((s + 1f) / pulseSteps) * tailSpan
                            if (u1 < 0f || u0 > 1f) continue
                            val p0 = sampleRidgePolyline(midXs, midYs, midCumLens, midTotalLen, u0)
                            val p1 = sampleRidgePolyline(midXs, midYs, midCumLens, midTotalLen, u1)
                            val ratio = (s + 1f) / pulseSteps
                            val alpha = (pulseAlphaFactors[s] * ridgeInten).coerceIn(0f, 1f)
                            drawLine(
                                color = if (ratio > 0.65f) AuthEmeraldText.copy(alpha = alpha) else AuthSky.copy(alpha = alpha),
                                start = p0,
                                end = p1,
                                strokeWidth = pulseWidths[s],
                                cap = StrokeCap.Round
                            )
                        }

                        // Pulsing Summit Beacon at main peak (midXs[3], midYs[3])
                        val summitPos = Offset(midXs[3], midYs[3])
                        val ringProgress = (rt * 0.34f) % 1f
                        val ringR = summitBeaconMinR + ringProgress * summitBeaconSpanR
                        val ringAlpha = ((1f - ringProgress) * 0.48f * ridgeInten).coerceIn(0f, 1f)

                        drawCircle(
                            color = AuthEmeraldText.copy(alpha = ringAlpha),
                            radius = ringR,
                            center = summitPos,
                            style = summitRingStroke
                        )
                        drawCircle(
                            color = AuthEmeraldText.copy(alpha = (0.28f * ridgeInten).coerceIn(0f, 1f)),
                            radius = summitGlowR,
                            center = summitPos
                        )
                        drawCircle(
                            color = Color(0xFFECFDF5).copy(alpha = (0.95f * ridgeInten.coerceAtLeast(0.6f)).coerceIn(0f, 1f)),
                            radius = summitCoreR,
                            center = summitPos
                        )

                        // Subtle elevation micro-tag next to summit beacon
                        drawText(
                            textLayoutResult = summitTagLayout,
                            color = Color(0xFF6EE7B7).copy(alpha = (0.58f * ridgeInten).coerceIn(0f, 1f)),
                            topLeft = Offset(summitPos.x + summitLabelOffsetX, summitPos.y - summitLabelOffsetY)
                        )

                        // Rising alpine starlight / mist motes
                        val topFrac = 0.72f
                        val botFrac = 0.96f
                        val spanFrac = botFrac - topFrac
                        for (i in AUTH_RIDGE_MIST_PARTICLES.indices) {
                            val p = AUTH_RIDGE_MIST_PARTICLES[i]
                            val travel = (p.yOffset + rt * p.speed) % spanFrac
                            val yFrac = botFrac - travel
                            val norm = (botFrac - yFrac) / spanFrac
                            val fade = sin(norm * PI.toFloat())
                            val twinkle = 0.65f + 0.35f * sin(rt * 1.7f + p.phase)
                            val alpha = (fade * twinkle * 0.48f * ridgeInten).coerceIn(0f, 1f)
                            val px = p.xFrac * w + sin(rt * 0.5f + p.phase) * mistDriftPx
                            val py = yFrac * h
                            drawCircle(
                                color = if (p.isEmerald) Color(0xFF6EE7B7).copy(alpha = alpha) else Color(0xFFBAE6FD).copy(alpha = alpha),
                                radius = particleRadiiPx[i],
                                center = Offset(px, py)
                            )
                        }
                    }
                }
            }
    )
}

@Composable
internal fun AuthHeading(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = title,
            fontSize = 25.sp,
            lineHeight = 33.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.9).sp,
            color = Color(0xFFF8FAFC),
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = AuthMuted,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
private fun AuthModeSwitcher(register: Boolean, enabled: Boolean, onModeSelected: (Boolean) -> Unit) {
    val activePillBrush = remember {
        Brush.linearGradient(colors = listOf(AuthBlue, AuthBlueLight))
    }
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .liquidGlass(
                shape = RoundedCornerShape(16.dp),
                tier = LiquidGlassTier.Pill,
                enableLiveBlur = true
            )
            .selectableGroup()
    ) {
        val pillWidth = (maxWidth - 8.dp) / 2
        val offset by animateDpAsState(
            targetValue = if (register) pillWidth + 4.dp else 4.dp,
            animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f),
            label = "auth-pill-position"
        )
        Box(
            Modifier
                .offset(x = offset, y = 4.dp)
                .width(pillWidth)
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(activePillBrush)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.30f), Color.Transparent)
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
        )
        Row(
            Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            listOf("Masuk Akun", "Daftar Baru").forEachIndexed { index, label ->
                val selected = register == (index == 1)
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .selectable(
                            selected = selected,
                            enabled = enabled,
                            role = Role.Tab,
                            onClick = { onModeSelected(index == 1) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.White else AuthMuted
                    )
                }
            }
        }
    }
}

@Composable
internal fun AuthFormCard(content: @Composable ColumnScope.() -> Unit) {
    val cardShape = RoundedCornerShape(24.dp)
    Surface(
        color = Color.Transparent,
        contentColor = Color(0xFFF5F8FF),
        shape = cardShape,
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                shape = cardShape,
                tier = LiquidGlassTier.Card,
                enableLiveBlur = true
            )
    ) {
        Column(
            Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content
        )
    }
}

@Composable
internal fun AuthBadge(
    text: String,
    valid: Boolean = true,
    useEmerald: Boolean = false
) {
    val shape = RoundedCornerShape(50)
    val bgColor = when {
        valid && useEmerald -> AuthEmerald.copy(alpha = 0.16f)
        valid -> AuthSky.copy(alpha = 0.12f)
        else -> Color(0xFF1E293B).copy(alpha = 0.65f)
    }
    val borderColor = when {
        valid && useEmerald -> AuthEmerald.copy(alpha = 0.38f)
        valid -> AuthSky.copy(alpha = 0.26f)
        else -> AuthMuted.copy(alpha = 0.18f)
    }
    val textColor = when {
        valid && useEmerald -> AuthEmeraldText
        valid -> AuthSky
        else -> AuthMuted
    }
    Surface(
        color = bgColor,
        shape = shape,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    error: String? = null,
    enabled: Boolean = true,
    passwordVisible: Boolean? = null,
    onTogglePassword: () -> Unit = {},
    labelAccessory: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFCBD5E1),
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .padding(end = 6.dp)
            )
            labelAccessory?.invoke()
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .semantics { contentDescription = label },
            placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium) },
            singleLine = true,
            enabled = enabled,
            isError = error != null,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.sp
            ),
            shape = RoundedCornerShape(14.dp),
            leadingIcon = { Icon(icon, null, Modifier.size(20.dp), tint = AuthSky) },
            visualTransformation = if (passwordVisible == false) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = if (passwordVisible != null) {
                {
                    IconButton(onClick = onTogglePassword, enabled = enabled) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (passwordVisible) "Sembunyikan $label" else "Tampilkan $label",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else null,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF091020).copy(alpha = 0.84f),
                unfocusedContainerColor = AuthNavy.copy(alpha = 0.58f),
                disabledContainerColor = AuthNavy.copy(alpha = 0.44f),
                errorContainerColor = Color(0xFF1F121A).copy(alpha = 0.65f),
                focusedBorderColor = AuthSky,
                unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedPlaceholderColor = AuthMuted.copy(alpha = 0.60f),
                unfocusedPlaceholderColor = AuthMuted.copy(alpha = 0.58f),
                focusedTrailingIconColor = AuthSky,
                unfocusedTrailingIconColor = AuthMuted,
                cursorColor = AuthSky
            )
        )
        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
    }
}

@Composable
internal fun AuthSubmitButton(
    text: String,
    loadingText: String,
    loading: Boolean,
    onClick: () -> Unit,
    icon: ImageVector = Icons.AutoMirrored.Outlined.ArrowForward
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(14.dp)
    val enabled = !loading
    val gradientBrush = remember(enabled) {
        if (enabled) {
            Brush.linearGradient(colors = listOf(AuthBlue, AuthBlueLight))
        } else {
            Brush.linearGradient(
                colors = listOf(AuthBlue.copy(alpha = 0.48f), AuthBlueLight.copy(alpha = 0.48f))
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .pressScale(interactionSource = interactionSource, enabled = enabled)
            .clip(shape)
            .background(gradientBrush, shape)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = if (enabled) 0.30f else 0.12f), Color.Transparent)
                ),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 15.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (loading) loadingText else text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (enabled) Color.White else Color.White.copy(alpha = 0.72f),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            Spacer(Modifier.width(10.dp))
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Sleek translucent action strip for Guest Demo Access—subordinate to the primary CTA
 * so Login hierarchy stays crisp and uncluttered.
 */
@Composable
internal fun AuthGuestAccess(enabled: Boolean, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val stripShape = RoundedCornerShape(18.dp)

    Spacer(Modifier.height(16.dp))

    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        color = Color.Transparent,
        contentColor = Color(0xFFF5F8FF),
        shape = stripShape,
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource = interactionSource, enabled = enabled)
            .liquidGlass(
                shape = stripShape,
                tier = LiquidGlassTier.Pill,
                enableLiveBlur = true
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = AuthBlueLight.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AuthSky.copy(alpha = 0.26f))
            ) {
                Icon(
                    imageVector = Icons.Outlined.Explore,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(9.dp)
                        .size(20.dp),
                    tint = AuthSky
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Jelajahi demo sebagai tamu",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFE2E8F0)
                )
                Text(
                    text = "Cek kuota jalur & cuaca tanpa login",
                    style = MaterialTheme.typography.bodySmall,
                    color = AuthMuted
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = AuthMuted
            )
        }
    }
}

@Composable
internal fun AuthError(message: String?) {
    if (message != null) {
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { liveRegion = LiveRegionMode.Polite }
        ) {
            Text(
                text = message,
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}

@Composable
internal fun AuthSuccessBanner(message: String?) {
    if (message != null) {
        Surface(
            color = Color(0xFF064E3B).copy(alpha = 0.55f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, AuthEmeraldText.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { liveRegion = LiveRegionMode.Polite }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = AuthEmeraldText,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD1FAE5),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
