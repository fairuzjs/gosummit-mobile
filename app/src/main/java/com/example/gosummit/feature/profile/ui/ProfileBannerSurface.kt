package com.example.gosummit.feature.profile.ui

import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.gosummit.ui.theme.GoSummitColors
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.isActive

internal const val DEFAULT_PROFILE_BANNER_URL =
    "https://images.unsplash.com/photo-1519681393784-d120267933ba?w=1080&q=80"

/** Luxury tempo rotation period (48s/rev) aligned with Splash & Auth Kinetic Compass. */
internal const val PROFILE_COMPASS_HALO_PERIOD_SEC = 48f

internal fun normalizeProfileHaloDegrees(degrees: Float): Float {
    val mod = degrees % 360f
    return if (mod < 0f) mod + 360f else mod
}

internal fun advanceProfileCompassHaloDegrees(
    currentDegrees: Float,
    dtSeconds: Float
): Float {
    val safeDt = dtSeconds.coerceIn(0f, 0.05f)
    return normalizeProfileHaloDegrees(
        currentDegrees + (safeDt / PROFILE_COMPASS_HALO_PERIOD_SEC) * 360f
    )
}

internal fun formatHikerPassportId(uid: String): String {
    val suffix = uid.trim().takeLast(6).uppercase().ifBlank { "000001" }
    return "GS-$suffix"
}

/**
 * Reusable seamless atmospheric profile banner supporting both Dark Mode and Light Mode (Daylight Mist).
 *
 * Uses a 4-layer composition (fallback backdrop -> crossfaded image with subtle parallax ->
 * adaptive top legibility mist -> 7-stop non-linear eased bottom fade + soft side vignette)
 * calibrated so any user-uploaded photo—including high-key snow/sky scenes or dark nightscapes—
 * melts organically into [GoSummitColors.bg] while keeping header text crisp.
 */
@Composable
internal fun ProfileAtmosphericBanner(
    bannerModel: Any?,
    colors: GoSummitColors,
    modifier: Modifier = Modifier,
    contentDescription: String = "Banner Profil Pendaki",
    scrollOffsetProvider: () -> Float = { 0f },
    overlayContent: @Composable BoxScope.() -> Unit = {}
) {
    val context = LocalContext.current
    val resolvedPrimaryModel = remember(bannerModel) {
        when (bannerModel) {
            is String -> bannerModel.trim().ifBlank { DEFAULT_PROFILE_BANNER_URL }
            null -> DEFAULT_PROFILE_BANNER_URL
            else -> bannerModel
        }
    }

    var fallbackToDefault by remember(resolvedPrimaryModel) { mutableStateOf(false) }
    LaunchedEffect(resolvedPrimaryModel) {
        fallbackToDefault = false
    }

    val activeModel = if (fallbackToDefault) DEFAULT_PROFILE_BANNER_URL else resolvedPrimaryModel
    val imageRequest = remember(context, activeModel) {
        ImageRequest.Builder(context)
            .data(activeModel)
            .crossfade(320)
            .build()
    }

    val baseBackdropBrush = remember(colors.isDark, colors.bg, colors.surfaceInset, colors.infoBg) {
        if (colors.isDark) {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF13213D),
                    colors.surfaceInset,
                    colors.bg
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    colors.infoBg,
                    colors.surfaceInset,
                    colors.bg
                )
            )
        }
    }

    // Adaptive Top Legibility Scrim: protects header typography over bright starry/sky/snow photos
    val topLegibilityBrush = remember(colors.isDark, colors.bg) {
        if (colors.isDark) {
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.00f to Color(0xFF060B16).copy(alpha = 0.78f),
                    0.20f to Color(0xFF060B16).copy(alpha = 0.44f),
                    0.36f to Color(0xFF060B16).copy(alpha = 0.16f),
                    0.50f to Color.Transparent
                )
            )
        } else {
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.00f to colors.bg.copy(alpha = 0.86f),
                    0.20f to colors.bg.copy(alpha = 0.62f),
                    0.36f to colors.bg.copy(alpha = 0.26f),
                    0.50f to Color.Transparent
                )
            )
        }
    }

    // 10-stop smoothstep cubic alpha mask (BlendMode.DstIn) so the banner dissolves directly into
    // whatever dynamic ambientAlpineBackdrop sits behind it with zero horizontal seam or Mach banding.
    val bottomAlphaMaskBrush = remember {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color.Black,
                0.34f to Color.Black,
                0.45f to Color.Black.copy(alpha = 0.94f),
                0.55f to Color.Black.copy(alpha = 0.80f),
                0.65f to Color.Black.copy(alpha = 0.60f),
                0.75f to Color.Black.copy(alpha = 0.37f),
                0.84f to Color.Black.copy(alpha = 0.17f),
                0.92f to Color.Black.copy(alpha = 0.05f),
                0.97f to Color.Black.copy(alpha = 0.01f),
                1.00f to Color.Transparent
            )
        )
    }

    // Subtle horizontal edge softening so wide photos integrate gently with screen margins
    val sideVignetteBrush = remember(colors.isDark, colors.bg) {
        val edgeColor = if (colors.isDark) Color(0xFF060B16) else colors.bg
        val edgeAlpha = if (colors.isDark) 0.20f else 0.12f
        Brush.horizontalGradient(
            colorStops = arrayOf(
                0.00f to edgeColor.copy(alpha = edgeAlpha),
                0.08f to Color.Transparent,
                0.92f to Color.Transparent,
                1.00f to edgeColor.copy(alpha = edgeAlpha)
            )
        )
    }

    Box(
        modifier = modifier.clipToBounds()
    ) {
        // Offscreen masked photographic stage: smoothly fades alpha to 0 at bottom edge
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = bottomAlphaMaskBrush,
                        blendMode = BlendMode.DstIn
                    )
                }
        ) {
            // Layer 0: Fallback backdrop while image loads (masked cleanly with the same smooth fade)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(baseBackdropBrush)
            )

            // Layer 1: Banner image with smooth crossfade & gentle scroll parallax
            AsyncImage(
                model = imageRequest,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                onError = {
                    if (!fallbackToDefault && activeModel != DEFAULT_PROFILE_BANNER_URL) {
                        fallbackToDefault = true
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val scroll = scrollOffsetProvider().coerceAtLeast(0f)
                        translationY = scroll * 0.28f
                        alpha = (1f - (scroll / 600f)).coerceIn(0.45f, 1f)
                    }
            )

            // Layer 2a: Subtle daylight harmonizer veil in Light Mode so dark photos stay airy & cohesive
            if (!colors.isDark) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.bg.copy(alpha = 0.10f))
                )
            }

            // Layer 2b: Adaptive top mist protecting status bar & header typography
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(topLegibilityBrush)
            )

            // Layer 3: Subtle side edge softening
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(sideVignetteBrush)
            )
        }

        // Overlay header content stays outside the alpha mask at 100% crispness
        overlayContent()
    }
}

/**
 * Alpine Editorial Atelier circular portrait framed by a calm 48-second Luxury Compass Halo.
 * Includes a subtle radial backdrop behind the halo so it remains crisp over busy custom banners,
 * and pauses automatically when backgrounded or when system Reduced Motion is active.
 */
@Composable
internal fun AtelierCompassHaloAvatar(
    photoModel: Any?,
    initials: String,
    contentDescription: String,
    colors: GoSummitColors,
    modifier: Modifier = Modifier,
    outerSize: Dp = 92.dp,
    avatarSize: Dp = 72.dp,
    initialsFontSize: TextUnit = 22.sp,
    animateHalo: Boolean = true
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val reducedMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }

    var haloDegrees by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(animateHalo, reducedMotion, lifecycleOwner) {
        if (!animateHalo || reducedMotion) return@LaunchedEffect
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            var lastNanos = 0L
            while (isActive) {
                withFrameNanos { frameNanos ->
                    if (lastNanos != 0L) {
                        val dtSeconds = (frameNanos - lastNanos) / 1_000_000_000f
                        haloDegrees = advanceProfileCompassHaloDegrees(haloDegrees, dtSeconds)
                    }
                    lastNanos = frameNanos
                }
            }
        }
    }

    val radialBackdropColor = colors.bg
    val ringColor = colors.skyAccent.copy(alpha = if (colors.isDark) 0.58f else 0.52f)
    val arcColor = colors.emeraldText.copy(alpha = if (colors.isDark) 0.92f else 0.88f)
    val northDotColor = colors.skyAccent
    val avatarFallbackBrush = remember(colors.isDark) {
        if (colors.isDark) {
            Brush.linearGradient(
                colors = listOf(Color(0xFF182A4E), Color(0xFF0A1326))
            )
        } else {
            Brush.linearGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFE6EFFC))
            )
        }
    }

    val hasPhoto = when (photoModel) {
        is String -> photoModel.isNotBlank()
        null -> false
        else -> true
    }

    Box(
        modifier = modifier.size(outerSize),
        contentAlignment = Alignment.Center
    ) {
        // Gentle radial cushion behind halo so compass lines read cleanly without creating a dark blob
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension * 0.5f
            val center = Offset(size.width * 0.5f, size.height * 0.5f)

            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.00f to radialBackdropColor.copy(alpha = 0.46f),
                        0.70f to radialBackdropColor.copy(alpha = 0.20f),
                        1.00f to Color.Transparent
                    ),
                    center = center,
                    radius = radius * 1.16f
                ),
                radius = radius * 1.16f,
                center = center
            )

            val strokePx = 1.1.dp.toPx()
            val arcStrokePx = 1.8.dp.toPx()
            val ringRadius = radius - arcStrokePx
            val topLeft = Offset(center.x - ringRadius, center.y - ringRadius)
            val arcSize = Size(ringRadius * 2f, ringRadius * 2f)

            rotate(degrees = haloDegrees, pivot = center) {
                // Fine dashed compass meridian ring
                drawCircle(
                    color = ringColor,
                    radius = ringRadius,
                    center = center,
                    style = Stroke(
                        width = strokePx,
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(2.4.dp.toPx(), 5.2.dp.toPx()),
                            0f
                        )
                    )
                )

                // Emerald expedition arc segment
                drawArc(
                    color = arcColor,
                    startAngle = -88f,
                    sweepAngle = 56f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = arcStrokePx, cap = StrokeCap.Round)
                )

                // Subtle north cardinal index dot
                drawCircle(
                    color = northDotColor,
                    radius = 1.8.dp.toPx(),
                    center = Offset(center.x, center.y - ringRadius)
                )
            }
        }

        // Circular portrait with clean background cutout border
        Box(
            modifier = Modifier
                .size(avatarSize)
                .shadow(
                    elevation = if (colors.isDark) 10.dp else 6.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.35f),
                    spotColor = Color.Black.copy(alpha = 0.35f)
                )
                .clip(CircleShape)
                .background(avatarFallbackBrush)
                .border(2.5.dp, colors.bg, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (hasPhoto) {
                AsyncImage(
                    model = photoModel,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = initials,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = initialsFontSize,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    letterSpacing = (-0.3).sp
                )
            }
        }
    }
}
