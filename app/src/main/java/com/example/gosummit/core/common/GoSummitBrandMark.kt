package com.example.gosummit.core.common

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform

/**
 * Unified GoSummit faceted alpine mountain mark matching `ic_launcher_foreground.xml`
 * (108x108 reference coordinate space).
 *
 * Zero per-frame allocations via [drawWithCache] so it can safely be used inside
 * SplashScreen, Hero Flight overlays, AuthLayout, and HomeScreen badges.
 */
@Composable
fun GoSummitBrandMark(
    modifier: Modifier = Modifier,
    onDarkSurface: Boolean = true,
    monochromeOnAccent: Boolean = false
) {
    Box(
        modifier = modifier.drawWithCache {
            val leftSlopePath = Path().apply {
                moveTo(28f, 68.5f)
                lineTo(46.5f, 35f)
                lineTo(52.5f, 52f)
                lineTo(47.5f, 68.5f)
                close()
            }
            val rightSlopePath = Path().apply {
                moveTo(46.5f, 35f)
                lineTo(56.5f, 54.5f)
                lineTo(64.5f, 43f)
                lineTo(80f, 68.5f)
                lineTo(47.5f, 68.5f)
                lineTo(52.5f, 52f)
                close()
            }
            val crestPath = Path().apply {
                moveTo(56.5f, 54.5f)
                lineTo(64.5f, 43f)
                lineTo(68.5f, 51.5f)
                lineTo(61.5f, 56.5f)
                close()
            }
            val swooshPath = Path().apply {
                moveTo(31.5f, 74.5f)
                quadraticTo(54f, 69.5f, 76.5f, 74.5f)
            }

            val leftBrush = when {
                monochromeOnAccent -> Brush.linearGradient(
                    colors = listOf(Color.White, Color(0xFFE0F2FE)),
                    start = Offset(44f, 35f),
                    end = Offset(48f, 68.5f)
                )
                onDarkSurface -> Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to Color.White,
                        0.52f to Color(0xFFDBEAFE),
                        1.0f to Color(0xFF93C5FD)
                    ),
                    start = Offset(44f, 35f),
                    end = Offset(48f, 68.5f)
                )
                else -> Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF3B82F6),
                        0.55f to Color(0xFF2563EB),
                        1.0f to Color(0xFF1D4ED8)
                    ),
                    start = Offset(44f, 35f),
                    end = Offset(48f, 68.5f)
                )
            }

            val rightBrush = when {
                monochromeOnAccent -> Brush.linearGradient(
                    colors = listOf(Color(0xFFBAE6FD), Color(0xFF93C5FD)),
                    start = Offset(52f, 36f),
                    end = Offset(80f, 68.5f)
                )
                onDarkSurface -> Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF60A5FA),
                        0.65f to Color(0xFF2563EB),
                        1.0f to Color(0xFF1D4ED8)
                    ),
                    start = Offset(52f, 36f),
                    end = Offset(80f, 68.5f)
                )
                else -> Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF1D4ED8),
                        0.65f to Color(0xFF1E3A8A),
                        1.0f to Color(0xFF0F172A)
                    ),
                    start = Offset(52f, 36f),
                    end = Offset(80f, 68.5f)
                )
            }

            val crestColor = when {
                monochromeOnAccent -> Color.White
                onDarkSurface -> Color(0xFFBAE6FD)
                else -> Color(0xFF93C5FD)
            }

            val swooshBrush = if (monochromeOnAccent) {
                Brush.linearGradient(
                    colors = listOf(Color(0xFFE0F2FE), Color(0xFF6EE7B7)),
                    start = Offset(31.5f, 74.5f),
                    end = Offset(76.5f, 74.5f)
                )
            } else {
                Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF2563EB),
                        0.5f to Color(0xFF60A5FA),
                        1.0f to Color(0xFF10B981)
                    ),
                    start = Offset(31.5f, 74.5f),
                    end = Offset(76.5f, 74.5f)
                )
            }

            val swooshStroke = Stroke(width = if (monochromeOnAccent) 3.4f else 2.8f, cap = StrokeCap.Round)
            val beaconHaloColor = if (monochromeOnAccent) Color(0x6634D399) else Color(0x4D10B981)
            val beaconCoreColor = if (monochromeOnAccent) Color(0xFF6EE7B7) else Color(0xFF10B981)
            val beaconCenter = Offset(64.5f, 36f)

            onDrawBehind {
                drawGoSummitMarkPaths(
                    leftSlopePath = leftSlopePath,
                    rightSlopePath = rightSlopePath,
                    crestPath = crestPath,
                    swooshPath = swooshPath,
                    leftBrush = leftBrush,
                    rightBrush = rightBrush,
                    crestColor = crestColor,
                    swooshBrush = swooshBrush,
                    swooshStroke = swooshStroke,
                    beaconHaloColor = beaconHaloColor,
                    beaconCoreColor = beaconCoreColor,
                    beaconCenter = beaconCenter
                )
            }
        }
    )
}

private fun DrawScope.drawGoSummitMarkPaths(
    leftSlopePath: Path,
    rightSlopePath: Path,
    crestPath: Path,
    swooshPath: Path,
    leftBrush: Brush,
    rightBrush: Brush,
    crestColor: Color,
    swooshBrush: Brush,
    swooshStroke: Stroke,
    beaconHaloColor: Color,
    beaconCoreColor: Color,
    beaconCenter: Offset
) {
    val scale = minOf(size.width, size.height) / 108f
    val dx = (size.width - 108f * scale) / 2f
    val dy = (size.height - 108f * scale) / 2f
    withTransform({
        translate(left = dx, top = dy)
        scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
    }) {
        drawPath(path = leftSlopePath, brush = leftBrush)
        drawPath(path = rightSlopePath, brush = rightBrush)
        drawPath(path = crestPath, color = crestColor)
        drawPath(path = swooshPath, brush = swooshBrush, style = swooshStroke)
        drawCircle(color = beaconHaloColor, radius = 4.5f, center = beaconCenter)
        drawCircle(color = beaconCoreColor, radius = 2.5f, center = beaconCenter)
    }
}
