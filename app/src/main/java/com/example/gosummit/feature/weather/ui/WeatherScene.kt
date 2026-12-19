package com.example.gosummit.feature.weather.ui

import android.animation.ValueAnimator
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// --- Pseudo-random helper seeded by index for deterministic variety ---
private fun hash(seed: Int): Float {
    val x = (seed * 127 + 311) xor (seed * seed * 7 + 13)
    return abs(x % 10000) / 10000f
}

/** Decorative illustration: never a radar, lightning observation, or terrain map. */
@Composable
fun WeatherScene(code: Int?, isDay: Boolean, wind: Double?, animate: Boolean, modifier: Modifier = Modifier) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var phase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(lifecycle, animate) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var previous = 0L
            while (isActive && animate && ValueAnimator.areAnimatorsEnabled()) {
                withFrameNanos { now ->
                    if (previous != 0L) phase = (phase + (now - previous) / 1_000_000_000f / 32f) % 1f
                    previous = now
                }
            }
        }
    }
    val wet = code in listOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99)
    val heavyRain = code in listOf(63, 65, 82, 95, 96, 99)
    val lightRain = wet && !heavyRain
    val snow = code in listOf(71, 73, 75, 77, 85, 86)
    val fog = code == 45 || code == 48
    val overcast = code == 3
    val partlyCloudy = code == 2
    val mostlyClear = code == 1

    // Sky gradient transitions
    val skyTop by animateColorAsState(when {
        !isDay && wet -> Color(0xFF0D1B2A)
        !isDay -> Color(0xFF0A1628)
        heavyRain -> Color(0xFF2C3E50)
        wet -> Color(0xFF3D566E)
        fog -> Color(0xFF6E8898)
        overcast -> Color(0xFF607D8B)
        else -> Color(0xFF1B6CA8)
    }, tween(1200), label = "skyTop")

    val skyBottom by animateColorAsState(when {
        !isDay && wet -> Color(0xFF1A2A3A)
        !isDay -> Color(0xFF162544)
        heavyRain -> Color(0xFF4A6274)
        wet -> Color(0xFF6A8FA0)
        fog -> Color(0xFF90A4AE)
        overcast -> Color(0xFF90A4AE)
        else -> Color(0xFF62B1D0)
    }, tween(1200), label = "skyBottom")

    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val drift = ((wind ?: 5.0).coerceIn(0.0, 60.0) / 60.0).toFloat()

        // === Sky gradient ===
        drawRect(Brush.verticalGradient(listOf(skyTop, skyBottom)))

        // === Stars (night only, clear/partly) ===
        if (!isDay && !wet && !fog) {
            repeat(35) { i ->
                val sx = hash(i * 3) * w
                val sy = hash(i * 5 + 1) * h * 0.55f
                val baseSize = 0.8f + hash(i * 7 + 2) * 1.4f
                val twinkleSpeed = 1.5f + hash(i * 11 + 3) * 3f
                val twinklePhase = hash(i * 13 + 4) * PI.toFloat() * 2f
                val alpha = (0.35f + 0.35f * sin(phase * twinkleSpeed * 2 * PI.toFloat() + twinklePhase)).coerceIn(0.15f, 0.85f)
                drawCircle(Color.White.copy(alpha = alpha), baseSize, Offset(sx, sy))
            }
        }

        // === Sun or Moon ===
        if (code != null && !wet && !fog && !snow) {
            val celestialBob = sin(phase * 2 * PI.toFloat()) * h * 0.012f
            val cx = w * 0.78f
            val cy = h * 0.26f + celestialBob

            if (isDay) {
                // Sun with multi-layer glow
                drawCircle(Color(0xFFFFE082).copy(alpha = 0.06f), h * 0.28f, Offset(cx, cy))
                drawCircle(Color(0xFFFFD54F).copy(alpha = 0.10f), h * 0.20f, Offset(cx, cy))
                drawCircle(Color(0xFFFFCA28).copy(alpha = 0.16f), h * 0.14f, Offset(cx, cy))
                drawCircle(Color(0xFFFFD677), h * 0.09f, Offset(cx, cy))
                // Subtle sun rays
                repeat(8) { i ->
                    val angle = (i / 8f * 2 * PI.toFloat()) + phase * 0.8f * PI.toFloat()
                    val innerR = h * 0.10f
                    val outerR = h * 0.16f + sin(phase * 4 * PI.toFloat() + i * 0.7f) * h * 0.015f
                    val rayAlpha = 0.08f + 0.04f * sin(phase * 3 * PI.toFloat() + i.toFloat())
                    drawLine(
                        Color(0xFFFFD677).copy(alpha = rayAlpha),
                        Offset(cx + cos(angle) * innerR, cy + sin(angle) * innerR),
                        Offset(cx + cos(angle) * outerR, cy + sin(angle) * outerR),
                        strokeWidth = 2.5f
                    )
                }
            } else {
                // Moon with crescent and subtle glow
                drawCircle(Color(0xFFE8EAF6).copy(alpha = 0.06f), h * 0.22f, Offset(cx, cy))
                drawCircle(Color(0xFFE8EAF6).copy(alpha = 0.10f), h * 0.16f, Offset(cx, cy))
                drawCircle(Color(0xFFE6EEFA), h * 0.10f, Offset(cx, cy))
                drawCircle(skyTop.copy(alpha = 0.92f), h * 0.085f, Offset(cx + h * 0.045f, cy - h * 0.03f))
            }
        }

        // === Organic mountains with smooth curves ===
        drawMountainLayer(w, h, phase,
            baseColor = if (isDay) Color(0xFF5E8A8E) else Color(0xFF1C3A40),
            leftX = -0.15f, peakX = 0.22f, peakY = 0.40f, rightX = 0.65f,
            parallaxAmount = 0.008f)
        drawMountainLayer(w, h, phase,
            baseColor = if (isDay) Color(0xFF3B7275) else Color(0xFF142F34),
            leftX = 0.20f, peakX = 0.62f, peakY = 0.34f, rightX = 1.15f,
            parallaxAmount = 0.012f)
        drawMountainLayer(w, h, phase,
            baseColor = if (isDay) Color(0xFF245558) else Color(0xFF0E2428),
            leftX = -0.20f, peakX = 0.32f, peakY = 0.58f, rightX = 0.80f,
            parallaxAmount = 0.018f)
        drawMountainLayer(w, h, phase,
            baseColor = if (isDay) Color(0xFF174448) else Color(0xFF0A1C20),
            leftX = 0.35f, peakX = 0.85f, peakY = 0.62f, rightX = 1.35f,
            parallaxAmount = 0.024f)

        // === Ground haze / atmosphere ===
        drawRect(
            Brush.verticalGradient(
                listOf(Color.Transparent, skyBottom.copy(alpha = 0.25f)),
                startY = h * 0.6f, endY = h
            )
        )

        // === Clouds ===
        val cloudCount = when {
            heavyRain || fog || overcast -> 7
            wet || snow -> 5
            partlyCloudy -> 4
            mostlyClear -> 2
            code == 0 -> 0
            else -> 3
        }
        repeat(cloudCount) { i ->
            val speed = 0.6f + hash(i * 17) * 0.8f
            val baseX = ((phase * speed + hash(i * 23) * 1.5f) % 1.6f - 0.3f) * w
            val baseY = h * (0.08f + hash(i * 29 + 1) * 0.28f)
            val cloudScale = 0.7f + hash(i * 31 + 2) * 0.6f
            val cloudAlpha = when {
                wet -> 0.50f + hash(i * 37) * 0.25f
                fog -> 0.35f + hash(i * 37) * 0.20f
                else -> 0.40f + hash(i * 37) * 0.30f
            }
            val cloudColor = when {
                heavyRain -> Color(0xFF8A9BAB)
                wet -> Color(0xFFB0BEC5)
                !isDay -> Color(0xFF546E7A)
                else -> Color.White
            }
            drawCloud(baseX, baseY, w * 0.12f * cloudScale, h * 0.08f * cloudScale, cloudColor.copy(alpha = cloudAlpha))
        }

        // === Rain ===
        if (wet) {
            val dropCount = if (heavyRain) 80 else 35
            repeat(dropCount) { i ->
                val dropSpeed = 8f + hash(i * 43) * 12f
                val dropX = ((hash(i * 47) + phase * (1.2f + drift * 0.6f + hash(i * 51) * 0.4f)) % 1.1f) * w
                val dropY = ((hash(i * 53 + 1) + phase * dropSpeed) % 1.2f - 0.1f) * h
                val dropLen = 8f + hash(i * 59) * 14f
                val dropAlpha = 0.20f + hash(i * 61) * 0.30f
                val windOffset = drift * 8f + hash(i * 67) * 3f
                drawLine(
                    Color(0xFFB0D4E8).copy(alpha = dropAlpha),
                    Offset(dropX, dropY),
                    Offset(dropX - windOffset, dropY + dropLen),
                    strokeWidth = if (heavyRain) 1.6f + hash(i * 71) * 0.8f else 1.2f
                )
            }
            // Subtle splash marks at bottom
            if (heavyRain) {
                repeat(12) { i ->
                    val sx = hash(i * 73 + 100) * w
                    val sy = h * (0.88f + hash(i * 79 + 101) * 0.10f)
                    val splashPhase = (phase * 6f + hash(i * 83 + 102)) % 1f
                    if (splashPhase < 0.3f) {
                        val splashAlpha = (0.3f - splashPhase) / 0.3f * 0.25f
                        val splashR = 2f + splashPhase * 8f
                        drawCircle(Color(0xFFB0D4E8).copy(alpha = splashAlpha), splashR, Offset(sx, sy))
                    }
                }
            }
        }

        // === Snow ===
        if (snow) {
            repeat(40) { i ->
                val snowSpeed = 2f + hash(i * 87) * 3f
                val wobbleFreq = 1.5f + hash(i * 89) * 2f
                val wobbleAmp = w * 0.02f + hash(i * 91) * w * 0.03f
                val baseSnowX = hash(i * 93) * w
                val snowY = ((hash(i * 97 + 1) + phase * snowSpeed) % 1.2f - 0.1f) * h
                val snowX = baseSnowX + sin(phase * wobbleFreq * 2 * PI.toFloat() + hash(i * 101) * PI.toFloat() * 2f) * wobbleAmp + drift * 15f * (snowY / h)
                val flakeSize = 1.5f + hash(i * 103) * 2.5f
                val flakeAlpha = 0.50f + hash(i * 107) * 0.35f
                drawCircle(Color.White.copy(alpha = flakeAlpha), flakeSize, Offset(snowX % w, snowY))
            }
        }

        // === Fog ===
        if (fog) {
            repeat(5) { i ->
                val fogY = h * (0.30f + i * 0.13f)
                val fogDrift = sin(phase * (0.8f + i * 0.3f) * 2 * PI.toFloat()) * w * 0.06f
                val fogAlpha = 0.12f + 0.06f * sin(phase * 1.2f * PI.toFloat() * 2 + i * 1.5f)
                drawOval(
                    Color.White.copy(alpha = fogAlpha),
                    Offset(-w * 0.2f + fogDrift, fogY),
                    Size(w * 1.4f, h * 0.18f)
                )
            }
        }

        // === Lightning (storm) ===
        if (code in listOf(95, 96, 99)) {
            val lightningCycle = (phase * 5f) % 1f
            if (lightningCycle < 0.04f) {
                val flashAlpha = (0.04f - lightningCycle) / 0.04f * 0.12f
                drawRect(Color.White.copy(alpha = flashAlpha))
            }
            val secondCycle = ((phase * 5f + 0.5f) % 1f)
            if (secondCycle < 0.03f) {
                val flashAlpha2 = (0.03f - secondCycle) / 0.03f * 0.08f
                drawRect(Color.White.copy(alpha = flashAlpha2))
            }
        }
    }
}

/** Draws a soft, organic mountain silhouette with subtle parallax sway. */
private fun DrawScope.drawMountainLayer(
    w: Float, h: Float, phase: Float,
    baseColor: Color, leftX: Float, peakX: Float, peakY: Float, rightX: Float,
    parallaxAmount: Float
) {
    val sway = sin(phase * 2 * PI.toFloat() * 0.5f) * w * parallaxAmount
    val path = Path().apply {
        moveTo(w * leftX + sway, h)
        // Left slope with subtle curve
        val midLeftX = (leftX + peakX) / 2
        cubicTo(
            w * midLeftX + sway, h * (peakY + 0.25f),
            w * (peakX - 0.06f) + sway, h * (peakY + 0.04f),
            w * peakX + sway, h * peakY
        )
        // Right slope with subtle curve
        val midRightX = (peakX + rightX) / 2
        cubicTo(
            w * (peakX + 0.06f) + sway, h * (peakY + 0.04f),
            w * midRightX + sway, h * (peakY + 0.30f),
            w * rightX + sway, h
        )
        close()
    }
    drawPath(path, baseColor)
}

/** Draws a soft, organic cloud shape using overlapping circles. */
private fun DrawScope.drawCloud(cx: Float, cy: Float, cloudW: Float, cloudH: Float, color: Color) {
    // Main body
    drawOval(color, Offset(cx - cloudW * 0.4f, cy - cloudH * 0.1f), Size(cloudW * 1.2f, cloudH * 0.7f))
    // Bumps on top
    drawCircle(color, cloudH * 0.42f, Offset(cx - cloudW * 0.1f, cy - cloudH * 0.15f))
    drawCircle(color, cloudH * 0.55f, Offset(cx + cloudW * 0.2f, cy - cloudH * 0.22f))
    drawCircle(color, cloudH * 0.38f, Offset(cx + cloudW * 0.5f, cy - cloudH * 0.08f))
    // Side puffs
    drawCircle(color, cloudH * 0.30f, Offset(cx - cloudW * 0.35f, cy + cloudH * 0.05f))
    drawCircle(color, cloudH * 0.28f, Offset(cx + cloudW * 0.6f, cy + cloudH * 0.10f))
}
