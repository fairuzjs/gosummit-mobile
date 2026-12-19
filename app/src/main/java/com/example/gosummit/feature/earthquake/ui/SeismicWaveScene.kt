package com.example.gosummit.feature.earthquake.ui

import android.animation.ValueAnimator
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.gosummit.domain.model.EarthquakeSeverity
import com.example.gosummit.domain.model.TsunamiStatus
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Decorative seismic wave & alpine ridge backdrop for the Earthquake Hero card.
 * Respects lifecycle RESUMED state and system animator settings.
 */
@Composable
fun SeismicWaveScene(
    severity: EarthquakeSeverity,
    tsunamiStatus: TsunamiStatus,
    animate: Boolean,
    modifier: Modifier = Modifier
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var phase by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(lifecycle, animate) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var previous = 0L
            while (isActive && animate && ValueAnimator.areAnimatorsEnabled()) {
                withFrameNanos { now ->
                    if (previous != 0L) {
                        val deltaSec = (now - previous) / 1_000_000_000f
                        phase = (phase + deltaSec / 6f) % 1f
                    }
                    previous = now
                }
            }
        }
    }

    val isCritical = tsunamiStatus == TsunamiStatus.TSUNAMI_WARNING || severity == EarthquakeSeverity.MAJOR
    val isStrong = severity == EarthquakeSeverity.STRONG
    val isModerate = severity == EarthquakeSeverity.MODERATE

    val bgTop by animateColorAsState(
        targetValue = when {
            isCritical -> Color(0xFF2B0A14)
            isStrong -> Color(0xFF2A140A)
            isModerate -> Color(0xFF10203A)
            else -> Color(0xFF0A1A2E)
        },
        animationSpec = tween(900),
        label = "seismicBgTop"
    )

    val bgBottom by animateColorAsState(
        targetValue = when {
            isCritical -> Color(0xFF541423)
            isStrong -> Color(0xFF522813)
            isModerate -> Color(0xFF1E3A5F)
            else -> Color(0xFF143850)
        },
        animationSpec = tween(900),
        label = "seismicBgBottom"
    )

    val waveAccent by animateColorAsState(
        targetValue = when {
            isCritical -> Color(0xFFF87171)
            isStrong -> Color(0xFFFB923C)
            isModerate -> Color(0xFFFBBF24)
            else -> Color(0xFF38BDF8)
        },
        animationSpec = tween(900),
        label = "seismicAccent"
    )

    val waveAmplitudeScale = when {
        isCritical -> 1.0f
        isStrong -> 0.78f
        isModerate -> 0.56f
        else -> 0.38f
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Atmospheric gradient background
        drawRect(Brush.verticalGradient(listOf(bgTop, bgBottom)))

        // 2. Subtle geophysical coordinate grid
        val gridColor = Color.White.copy(alpha = 0.045f)
        val verticalCols = 6
        for (i in 1 until verticalCols) {
            val x = w * i / verticalCols
            drawLine(gridColor, Offset(x, 0f), Offset(x, h * 0.75f), strokeWidth = 1f)
        }
        val horizontalRows = 5
        for (i in 1 until horizontalRows) {
            val y = h * 0.12f * i
            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
        }

        // 3. Concentric epicenter seismic ripples
        val epicenter = Offset(w * 0.50f, h * 0.25f)
        val maxRadius = w * 0.56f
        val ringCount = 4
        for (i in 0 until ringCount) {
            val progress = (phase + i.toFloat() / ringCount) % 1f
            val radius = (0.08f + progress * 0.92f) * maxRadius
            val alpha = (1f - progress) * 0.34f
            drawCircle(
                color = waveAccent.copy(alpha = alpha),
                radius = radius,
                center = epicenter,
                style = Stroke(width = 2.2f + (1f - progress) * 2.2f)
            )
        }

        // Soft epicenter radial glow & core pulse
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    waveAccent.copy(alpha = 0.32f),
                    waveAccent.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = epicenter,
                radius = w * 0.28f
            ),
            radius = w * 0.28f,
            center = epicenter
        )
        val corePulse = 1f + 0.16f * sin(phase * 2f * PI.toFloat())
        drawCircle(waveAccent.copy(alpha = 0.32f), radius = 14f * corePulse, center = epicenter)
        drawCircle(waveAccent, radius = 6.5f, center = epicenter)
        drawCircle(Color.White.copy(alpha = 0.9f), radius = 2.6f, center = epicenter)

        // 4. Seismograph trace across mid-section
        drawSeismographTrace(
            w = w,
            baselineY = h * 0.44f,
            maxAmp = h * 0.065f * waveAmplitudeScale,
            phase = phase,
            color = waveAccent
        )

        // 5. Layered Alpine mountain ridges along the lower half
        drawSeismicMountainLayer(
            w = w,
            h = h,
            baseColor = bgTop.copy(alpha = 0.55f),
            leftX = -0.15f,
            peakX = 0.22f,
            peakY = 0.56f,
            rightX = 0.65f
        )
        drawSeismicMountainLayer(
            w = w,
            h = h,
            baseColor = bgTop.copy(alpha = 0.72f),
            leftX = 0.25f,
            peakX = 0.74f,
            peakY = 0.52f,
            rightX = 1.20f
        )
        drawSeismicMountainLayer(
            w = w,
            h = h,
            baseColor = Color(0xFF0A1322).copy(alpha = 0.85f),
            leftX = -0.10f,
            peakX = 0.44f,
            peakY = 0.68f,
            rightX = 1.05f
        )
    }
}

private fun DrawScope.drawSeismographTrace(
    w: Float,
    baselineY: Float,
    maxAmp: Float,
    phase: Float,
    color: Color
) {
    val steps = 72
    val path = Path()
    for (i in 0..steps) {
        val t = i.toFloat() / steps
        val x = t * w
        // Gaussian envelope centered near middle so edges fade naturally
        val distFromCenter = (t - 0.5f) * 3.2f
        val envelope = exp(-(distFromCenter * distFromCenter))
        val wave = sin((t * 14f - phase * 6f) * PI.toFloat()) * 0.65f +
            sin((t * 27f + phase * 10f) * PI.toFloat()) * 0.35f
        val y = baselineY + wave * maxAmp * envelope
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(
        path = path,
        color = color.copy(alpha = 0.42f),
        style = Stroke(width = 2.4f)
    )
}

private fun DrawScope.drawSeismicMountainLayer(
    w: Float,
    h: Float,
    baseColor: Color,
    leftX: Float,
    peakX: Float,
    peakY: Float,
    rightX: Float
) {
    val path = Path().apply {
        moveTo(w * leftX, h)
        val midLeftX = (leftX + peakX) / 2f
        cubicTo(
            w * midLeftX, h * (peakY + 0.22f),
            w * (peakX - 0.06f), h * (peakY + 0.03f),
            w * peakX, h * peakY
        )
        val midRightX = (peakX + rightX) / 2f
        cubicTo(
            w * (peakX + 0.06f), h * (peakY + 0.03f),
            w * midRightX, h * (peakY + 0.26f),
            w * rightX, h
        )
        close()
    }
    drawPath(path, baseColor)
}
