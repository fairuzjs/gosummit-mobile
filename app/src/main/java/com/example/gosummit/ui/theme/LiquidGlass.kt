package com.example.gosummit.ui.theme

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.hazeGlass

/**
 * Distinguishes the user-facing Liquid Glass aesthetic from the Classic Solid
 * design system intentionally preserved for the Admin Panel.
 */
enum class GoSummitVisualStyle {
    LiquidGlass,
    ClassicSolid
}

/**
 * Visual hierarchy tiers for Balanced Frosted Liquid Glass surfaces.
 */
enum class LiquidGlassTier {
    /** Hero floating chrome (Bottom Bar, Sticky Action Footers, Floating Top Controls). */
    FloatingChrome,
    /** Translucent specular cards over AmbientAlpineBackdrop (optimized for 60/120fps LazyColumns). */
    Card,
    /** Compact floating pills, filter chips, and status badges. */
    Pill,
    /** Recessed glass fields and inner metric tiles. */
    Inset,
    /** Modals, confirmation dialogs, and top floating notifications. */
    Overlay
}

val LocalGoSummitVisualStyle = staticCompositionLocalOf { GoSummitVisualStyle.LiquidGlass }
val LocalGoSummitHazeState = staticCompositionLocalOf<HazeState?> { null }

@Immutable
data class LiquidGlassPalette(
    val fillTop: Color,
    val fillBottom: Color,
    val blurTint: Color,
    val blurFallbackTint: Color,
    val rimTopStart: Color,
    val rimMid: Color,
    val rimBottomEnd: Color,
    val innerSheenTop: Color,
    val innerSheenMid: Color,
    val blurRadius: Dp,
    val noiseFactor: Float,
    val borderWidth: Dp,
    val shadowElevation: Dp,
    val ambientShadowColor: Color,
    val spotShadowColor: Color
)

/**
 * Balanced Frosted Liquid Glass color tokens for Dark & Light mode.
 * Tuned so glass surfaces feel tactile, luminous, and refractive while preserving
 * crisp WCAG-compliant typography readability across all user screens.
 */
fun resolveLiquidGlassPalette(
    colors: GoSummitColors,
    tier: LiquidGlassTier
): LiquidGlassPalette {
    val isDark = colors.isDark
    return when (tier) {
        LiquidGlassTier.FloatingChrome -> if (isDark) {
            LiquidGlassPalette(
                fillTop = Color(0xFF1A2947).copy(alpha = 0.62f),
                fillBottom = Color(0xFF0D1528).copy(alpha = 0.72f),
                blurTint = Color(0xFF0F1930).copy(alpha = 0.46f),
                blurFallbackTint = Color(0xFF101A31).copy(alpha = 0.88f),
                rimTopStart = Color.White.copy(alpha = 0.34f),
                rimMid = Color(0xFF93C5FD).copy(alpha = 0.14f),
                rimBottomEnd = Color(0xFF60A5FA).copy(alpha = 0.22f),
                innerSheenTop = Color.White.copy(alpha = 0.14f),
                innerSheenMid = Color.White.copy(alpha = 0.03f),
                blurRadius = 24.dp,
                noiseFactor = 0.06f,
                borderWidth = 1.1.dp,
                shadowElevation = 16.dp,
                ambientShadowColor = Color.Black.copy(alpha = 0.45f),
                spotShadowColor = Color(0xFF020617).copy(alpha = 0.65f)
            )
        } else {
            LiquidGlassPalette(
                fillTop = Color.White.copy(alpha = 0.74f),
                fillBottom = Color(0xFFF3F8FF).copy(alpha = 0.64f),
                blurTint = Color.White.copy(alpha = 0.56f),
                blurFallbackTint = Color.White.copy(alpha = 0.90f),
                rimTopStart = Color.White.copy(alpha = 0.96f),
                rimMid = Color(0xFFBFDBFE).copy(alpha = 0.55f),
                rimBottomEnd = Color.White.copy(alpha = 0.82f),
                innerSheenTop = Color.White.copy(alpha = 0.60f),
                innerSheenMid = Color.White.copy(alpha = 0.15f),
                blurRadius = 24.dp,
                noiseFactor = 0.035f,
                borderWidth = 1.2.dp,
                shadowElevation = 12.dp,
                ambientShadowColor = Color(0xFF1E3A8A).copy(alpha = 0.10f),
                spotShadowColor = Color(0xFF0F172A).copy(alpha = 0.14f)
            )
        }

        LiquidGlassTier.Card -> if (isDark) {
            LiquidGlassPalette(
                fillTop = Color(0xFF1A2845).copy(alpha = 0.66f),
                fillBottom = Color(0xFF0E172B).copy(alpha = 0.58f),
                blurTint = Color(0xFF111C34).copy(alpha = 0.50f),
                blurFallbackTint = Color(0xFF121D35).copy(alpha = 0.82f),
                rimTopStart = Color.White.copy(alpha = 0.24f),
                rimMid = Color(0xFF60A5FA).copy(alpha = 0.10f),
                rimBottomEnd = Color.White.copy(alpha = 0.13f),
                innerSheenTop = Color.White.copy(alpha = 0.10f),
                innerSheenMid = Color.White.copy(alpha = 0.02f),
                blurRadius = 18.dp,
                noiseFactor = 0.04f,
                borderWidth = 1.dp,
                shadowElevation = 6.dp,
                ambientShadowColor = Color.Black.copy(alpha = 0.25f),
                spotShadowColor = Color(0xFF020617).copy(alpha = 0.35f)
            )
        } else {
            LiquidGlassPalette(
                fillTop = Color.White.copy(alpha = 0.80f),
                fillBottom = Color(0xFFF7FAFF).copy(alpha = 0.68f),
                blurTint = Color.White.copy(alpha = 0.62f),
                blurFallbackTint = Color.White.copy(alpha = 0.88f),
                rimTopStart = Color.White.copy(alpha = 0.96f),
                rimMid = Color(0xFFCBD5E1).copy(alpha = 0.48f),
                rimBottomEnd = Color.White.copy(alpha = 0.78f),
                innerSheenTop = Color.White.copy(alpha = 0.52f),
                innerSheenMid = Color.White.copy(alpha = 0.12f),
                blurRadius = 18.dp,
                noiseFactor = 0.03f,
                borderWidth = 1.dp,
                shadowElevation = 5.dp,
                ambientShadowColor = Color(0xFF1E3A8A).copy(alpha = 0.07f),
                spotShadowColor = Color(0xFF0F172A).copy(alpha = 0.09f)
            )
        }

        LiquidGlassTier.Pill -> if (isDark) {
            LiquidGlassPalette(
                fillTop = Color(0xFF1F3052).copy(alpha = 0.64f),
                fillBottom = Color(0xFF121E36).copy(alpha = 0.58f),
                blurTint = Color(0xFF13203A).copy(alpha = 0.46f),
                blurFallbackTint = Color(0xFF162440).copy(alpha = 0.84f),
                rimTopStart = Color.White.copy(alpha = 0.30f),
                rimMid = Color(0xFF93C5FD).copy(alpha = 0.14f),
                rimBottomEnd = Color.White.copy(alpha = 0.16f),
                innerSheenTop = Color.White.copy(alpha = 0.14f),
                innerSheenMid = Color.White.copy(alpha = 0.02f),
                blurRadius = 16.dp,
                noiseFactor = 0.04f,
                borderWidth = 1.dp,
                shadowElevation = 4.dp,
                ambientShadowColor = Color.Black.copy(alpha = 0.24f),
                spotShadowColor = Color(0xFF020617).copy(alpha = 0.32f)
            )
        } else {
            LiquidGlassPalette(
                fillTop = Color.White.copy(alpha = 0.82f),
                fillBottom = Color(0xFFF2F7FF).copy(alpha = 0.68f),
                blurTint = Color.White.copy(alpha = 0.60f),
                blurFallbackTint = Color.White.copy(alpha = 0.88f),
                rimTopStart = Color.White.copy(alpha = 0.96f),
                rimMid = Color(0xFFBFDBFE).copy(alpha = 0.52f),
                rimBottomEnd = Color.White.copy(alpha = 0.80f),
                innerSheenTop = Color.White.copy(alpha = 0.55f),
                innerSheenMid = Color.White.copy(alpha = 0.12f),
                blurRadius = 16.dp,
                noiseFactor = 0.03f,
                borderWidth = 1.dp,
                shadowElevation = 3.dp,
                ambientShadowColor = Color(0xFF1E3A8A).copy(alpha = 0.06f),
                spotShadowColor = Color(0xFF0F172A).copy(alpha = 0.08f)
            )
        }

        LiquidGlassTier.Inset -> if (isDark) {
            LiquidGlassPalette(
                fillTop = Color(0xFF0C1528).copy(alpha = 0.64f),
                fillBottom = Color(0xFF091020).copy(alpha = 0.54f),
                blurTint = Color(0xFF0B1325).copy(alpha = 0.52f),
                blurFallbackTint = Color(0xFF0C1528).copy(alpha = 0.78f),
                rimTopStart = Color.White.copy(alpha = 0.16f),
                rimMid = Color(0xFF60A5FA).copy(alpha = 0.08f),
                rimBottomEnd = Color.White.copy(alpha = 0.10f),
                innerSheenTop = Color.White.copy(alpha = 0.06f),
                innerSheenMid = Color.Transparent,
                blurRadius = 12.dp,
                noiseFactor = 0.03f,
                borderWidth = 1.dp,
                shadowElevation = 0.dp,
                ambientShadowColor = Color.Transparent,
                spotShadowColor = Color.Transparent
            )
        } else {
            LiquidGlassPalette(
                fillTop = Color(0xFFF4F8FF).copy(alpha = 0.78f),
                fillBottom = Color(0xFFEDF4FD).copy(alpha = 0.68f),
                blurTint = Color(0xFFF4F8FF).copy(alpha = 0.66f),
                blurFallbackTint = Color(0xFFF4F8FF).copy(alpha = 0.86f),
                rimTopStart = Color.White.copy(alpha = 0.90f),
                rimMid = Color(0xFFCBD5E1).copy(alpha = 0.50f),
                rimBottomEnd = Color.White.copy(alpha = 0.70f),
                innerSheenTop = Color.White.copy(alpha = 0.36f),
                innerSheenMid = Color.Transparent,
                blurRadius = 12.dp,
                noiseFactor = 0.02f,
                borderWidth = 1.dp,
                shadowElevation = 0.dp,
                ambientShadowColor = Color.Transparent,
                spotShadowColor = Color.Transparent
            )
        }

        LiquidGlassTier.Overlay -> if (isDark) {
            LiquidGlassPalette(
                fillTop = Color(0xFF1A2847).copy(alpha = 0.88f),
                fillBottom = Color(0xFF0E172B).copy(alpha = 0.84f),
                blurTint = Color(0xFF101A30).copy(alpha = 0.72f),
                blurFallbackTint = Color(0xFF121E36).copy(alpha = 0.92f),
                rimTopStart = Color.White.copy(alpha = 0.36f),
                rimMid = Color(0xFF93C5FD).copy(alpha = 0.16f),
                rimBottomEnd = Color(0xFF60A5FA).copy(alpha = 0.22f),
                innerSheenTop = Color.White.copy(alpha = 0.16f),
                innerSheenMid = Color.White.copy(alpha = 0.04f),
                blurRadius = 24.dp,
                noiseFactor = 0.05f,
                borderWidth = 1.1.dp,
                shadowElevation = 16.dp,
                ambientShadowColor = Color.Black.copy(alpha = 0.45f),
                spotShadowColor = Color(0xFF020617).copy(alpha = 0.60f)
            )
        } else {
            LiquidGlassPalette(
                fillTop = Color.White.copy(alpha = 0.92f),
                fillBottom = Color(0xFFF4F8FF).copy(alpha = 0.86f),
                blurTint = Color.White.copy(alpha = 0.78f),
                blurFallbackTint = Color.White.copy(alpha = 0.94f),
                rimTopStart = Color.White.copy(alpha = 0.98f),
                rimMid = Color(0xFFBFDBFE).copy(alpha = 0.60f),
                rimBottomEnd = Color.White.copy(alpha = 0.85f),
                innerSheenTop = Color.White.copy(alpha = 0.65f),
                innerSheenMid = Color.White.copy(alpha = 0.18f),
                blurRadius = 24.dp,
                noiseFactor = 0.03f,
                borderWidth = 1.15.dp,
                shadowElevation = 14.dp,
                ambientShadowColor = Color(0xFF1E3A8A).copy(alpha = 0.10f),
                spotShadowColor = Color(0xFF0F172A).copy(alpha = 0.14f)
            )
        }
    }
}

/**
 * Builds a reusable Haze 2.3 Blur style tuned for Balanced Frosted Liquid Glass.
 */
@Composable
fun rememberLiquidHazeBlurStyle(
    tier: LiquidGlassTier = LiquidGlassTier.FloatingChrome,
    tintOverride: Color? = null
): HazeBlurStyle {
    val colors = GoSummitThemeColors.current
    val palette = remember(colors.isDark, tier) { resolveLiquidGlassPalette(colors, tier) }
    val tint = tintOverride ?: palette.blurTint
    val fallbackTint = tintOverride?.copy(alpha = (tintOverride.alpha + 0.28f).coerceAtMost(0.94f))
        ?: palette.blurFallbackTint
    return remember(colors.bg, palette, tint, fallbackTint) {
        HazeBlurStyle {
            blurRadius(palette.blurRadius)
            noiseFactor(palette.noiseFactor)
            backgroundColor(colors.bg)
            colorEffects(listOf(HazeColorEffect.tint(tint)))
            fallbackColorEffect(HazeColorEffect.tint(fallbackTint))
        }
    }
}

/**
 * Builds a Haze 2.3 optical Liquid Glass style (AGSL refraction + specular rim on API 33+,
 * clean frosted fallback below API 33) for hero floating capsules such as GoSummitBottomBar.
 */
@Composable
fun rememberLiquidOpticalGlassStyle(
    shape: RoundedCornerShape,
    tintOverride: Color? = null
): GlassStyle {
    val colors = GoSummitThemeColors.current
    val palette = remember(colors.isDark) {
        resolveLiquidGlassPalette(colors, LiquidGlassTier.FloatingChrome)
    }
    val tint = tintOverride ?: palette.blurTint
    val fallback = palette.blurFallbackTint
    val baseStyle = if (colors.isDark) GlassStyle.regular else GlassStyle.regular
    return remember(colors.isDark, colors.bg, shape, tint, fallback, palette) {
        baseStyle.then {
            shape(shape)
            backgroundColor(colors.bg)
            fallbackColor(fallback)
            tint(tint)
            specularIntensity(if (colors.isDark) 0.55f else 0.72f)
            edgeOutline(
                color = if (colors.isDark) {
                    Color.White.copy(alpha = 0.24f)
                } else {
                    Color.White.copy(alpha = 0.85f)
                },
                width = 1.dp
            )
        }
    }
}

/**
 * Modifier that turns any container into a Balanced Frosted Liquid Glass surface
 * when [LocalGoSummitVisualStyle] is [GoSummitVisualStyle.LiquidGlass].
 *
 * - Set [enableLiveBlur] = `true` on floating chrome (BottomBar, Sticky CTA, Top Controls,
 *   overlays over photography/weather) to apply real-time GPU backdrop blur via Haze 2.3.
 * - Set [useOpticalRefraction] = `true` on hero floating pills to enable AGSL optical glass
 *   refraction on Android 13+ (with automatic `hazeBlur` / translucent fallback on older APIs).
 * - Inside [GoSummitVisualStyle.ClassicSolid] (Admin Panel), gracefully renders a clean
 *   solid surface without blur overhead.
 */
fun Modifier.liquidGlass(
    shape: Shape,
    tier: LiquidGlassTier = LiquidGlassTier.Card,
    enableLiveBlur: Boolean = false,
    useOpticalRefraction: Boolean = false,
    hazeState: HazeState? = null,
    tintOverride: Color? = null,
    borderOverride: Color? = null,
    elevationOverride: Dp? = null
): Modifier = composed {
    val visualStyle = LocalGoSummitVisualStyle.current
    val colors = GoSummitThemeColors.current

    if (visualStyle == GoSummitVisualStyle.ClassicSolid) {
        val solidBg = tintOverride ?: when (tier) {
            LiquidGlassTier.Inset -> colors.surfaceInset
            LiquidGlassTier.FloatingChrome, LiquidGlassTier.Overlay -> colors.surfaceElevated
            else -> colors.surface
        }
        val solidBorder = borderOverride ?: colors.border
        return@composed this
            .clip(shape)
            .background(solidBg, shape)
            .border(1.dp, solidBorder, shape)
    }

    val palette = remember(colors.isDark, tier) { resolveLiquidGlassPalette(colors, tier) }
    val resolvedHazeState = hazeState ?: LocalGoSummitHazeState.current
    val effectiveElevation = elevationOverride ?: palette.shadowElevation
    val activeBlur = enableLiveBlur && resolvedHazeState != null
    val activeRefraction = activeBlur &&
        useOpticalRefraction &&
        shape is RoundedCornerShape &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    val blurStyle = if (activeBlur && !activeRefraction) {
        rememberLiquidHazeBlurStyle(tier = tier, tintOverride = tintOverride)
    } else null

    val opticalGlassStyle = if (activeRefraction) {
        rememberLiquidOpticalGlassStyle(shape = shape, tintOverride = tintOverride)
    } else null

    val fillBrush = remember(palette, tintOverride, activeBlur) {
        if (tintOverride != null) {
            val topAlpha = if (activeBlur) (tintOverride.alpha * 0.55f).coerceIn(0.12f, 0.72f) else tintOverride.alpha
            val botAlpha = if (activeBlur) (tintOverride.alpha * 0.42f).coerceIn(0.08f, 0.62f) else (tintOverride.alpha * 0.88f)
            Brush.verticalGradient(
                listOf(tintOverride.copy(alpha = topAlpha), tintOverride.copy(alpha = botAlpha))
            )
        } else if (activeBlur) {
            Brush.verticalGradient(
                listOf(
                    palette.fillTop.copy(alpha = palette.fillTop.alpha * 0.36f),
                    palette.fillBottom.copy(alpha = palette.fillBottom.alpha * 0.28f)
                )
            )
        } else {
            Brush.verticalGradient(listOf(palette.fillTop, palette.fillBottom))
        }
    }

    val sheenBrush = remember(palette) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to palette.innerSheenTop,
                0.32f to palette.innerSheenMid,
                0.62f to Color.Transparent
            )
        )
    }

    val rimBrush = remember(palette, borderOverride) {
        if (borderOverride != null) {
            Brush.linearGradient(
                colors = listOf(
                    borderOverride.copy(alpha = (borderOverride.alpha * 1.25f).coerceAtMost(0.95f)),
                    borderOverride.copy(alpha = (borderOverride.alpha * 0.55f).coerceAtLeast(0.15f)),
                    borderOverride.copy(alpha = (borderOverride.alpha * 0.90f).coerceAtMost(0.85f))
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    palette.rimTopStart,
                    palette.rimMid,
                    palette.rimBottomEnd
                )
            )
        }
    }

    var mod = this
    if (effectiveElevation > 0.dp) {
        mod = mod.shadow(
            elevation = effectiveElevation,
            shape = shape,
            clip = false,
            ambientColor = palette.ambientShadowColor,
            spotColor = palette.spotShadowColor
        )
    }
    mod = mod.clip(shape)

    if (activeRefraction && opticalGlassStyle != null) {
        mod = mod.hazeGlass(
            input = HazeInput.Sources(resolvedHazeState),
            style = opticalGlassStyle
        )
    } else if (activeBlur && blurStyle != null) {
        mod = mod.hazeBlur(
            input = HazeInput.Sources(resolvedHazeState),
            style = blurStyle
        )
    }

    mod
        .background(fillBrush, shape)
        .background(sheenBrush, shape)
        .border(BorderStroke(palette.borderWidth, rimBrush), shape)
}

/**
 * Reusable Liquid Glass container with balanced frosted optics and automatic ClassicSolid fallback.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    tier: LiquidGlassTier = LiquidGlassTier.Card,
    enableLiveBlur: Boolean = false,
    useOpticalRefraction: Boolean = false,
    hazeState: HazeState? = null,
    tintOverride: Color? = null,
    borderOverride: Color? = null,
    elevationOverride: Dp? = null,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.liquidGlass(
            shape = shape,
            tier = tier,
            enableLiveBlur = enableLiveBlur,
            useOpticalRefraction = useOpticalRefraction,
            hazeState = hazeState,
            tintOverride = tintOverride,
            borderOverride = borderOverride,
            elevationOverride = elevationOverride
        ),
        contentAlignment = contentAlignment,
        content = content
    )
}

/**
 * Zero-allocation Ambient Alpine Mesh Backdrop modifier for User-facing screens.
 * Apply directly to a screen's root `Scaffold(modifier = modifier.fillMaxSize().ambientAlpineBackdrop(), containerColor = Color.Transparent)`
 * so aurora depth shines naturally through every Balanced Frosted Liquid Glass card.
 */
fun Modifier.ambientAlpineBackdrop(
    preserveTopBaseColor: Boolean = false
): Modifier = composed {
    val colors = GoSummitThemeColors.current
    val visualStyle = LocalGoSummitVisualStyle.current
    val baseBg = colors.bg
    if (visualStyle == GoSummitVisualStyle.ClassicSolid) {
        return@composed this.background(baseBg)
    }

    val isDark = colors.isDark
    this
        .background(baseBg)
        .drawWithCache {
            val w = size.width
            val h = size.height

            val topOrbCenter = Offset(
                x = w * 0.14f,
                y = if (preserveTopBaseColor) h * 0.36f else h * 0.10f
            )
            val topOrbRadius = w * 0.92f
            val topOrbBrush = Brush.radialGradient(
                colors = if (isDark) {
                    listOf(
                        Color(0xFF2563EB).copy(alpha = 0.24f),
                        Color(0xFF1D4ED8).copy(alpha = 0.09f),
                        Color.Transparent
                    )
                } else {
                    listOf(
                        Color(0xFF60A5FA).copy(alpha = 0.24f),
                        Color(0xFF93C5FD).copy(alpha = 0.10f),
                        Color.Transparent
                    )
                },
                center = topOrbCenter,
                radius = topOrbRadius
            )

            val rightOrbCenter = Offset(
                x = w * 0.92f,
                y = if (preserveTopBaseColor) h * 0.48f else h * 0.28f
            )
            val rightOrbRadius = w * 0.85f
            val rightOrbBrush = Brush.radialGradient(
                colors = if (isDark) {
                    listOf(
                        Color(0xFF38BDF8).copy(alpha = 0.16f),
                        Color(0xFF0284C7).copy(alpha = 0.05f),
                        Color.Transparent
                    )
                } else {
                    listOf(
                        Color(0xFF38BDF8).copy(alpha = 0.20f),
                        Color(0xFFBAE6FD).copy(alpha = 0.09f),
                        Color.Transparent
                    )
                },
                center = rightOrbCenter,
                radius = rightOrbRadius
            )

            val lowerLeftCenter = Offset(x = w * 0.18f, y = h * 0.72f)
            val lowerLeftRadius = w * 0.88f
            val lowerLeftBrush = Brush.radialGradient(
                colors = if (isDark) {
                    listOf(
                        Color(0xFF10B981).copy(alpha = 0.12f),
                        Color(0xFF059669).copy(alpha = 0.04f),
                        Color.Transparent
                    )
                } else {
                    listOf(
                        Color(0xFF34D399).copy(alpha = 0.15f),
                        Color(0xFFA7F3D0).copy(alpha = 0.06f),
                        Color.Transparent
                    )
                },
                center = lowerLeftCenter,
                radius = lowerLeftRadius
            )

            val bottomRightCenter = Offset(x = w * 0.84f, y = h * 0.90f)
            val bottomRightRadius = w * 0.82f
            val bottomRightBrush = Brush.radialGradient(
                colors = if (isDark) {
                    listOf(
                        Color(0xFF4F46E5).copy(alpha = 0.15f),
                        Color(0xFF3730A3).copy(alpha = 0.05f),
                        Color.Transparent
                    )
                } else {
                    listOf(
                        Color(0xFF818CF8).copy(alpha = 0.16f),
                        Color(0xFFC7D2FE).copy(alpha = 0.07f),
                        Color.Transparent
                    )
                },
                center = bottomRightCenter,
                radius = bottomRightRadius
            )

            onDrawBehind {
                drawCircle(brush = topOrbBrush, radius = topOrbRadius, center = topOrbCenter)
                drawCircle(brush = rightOrbBrush, radius = rightOrbRadius, center = rightOrbCenter)
                drawCircle(brush = lowerLeftBrush, radius = lowerLeftRadius, center = lowerLeftCenter)
                drawCircle(brush = bottomRightBrush, radius = bottomRightRadius, center = bottomRightCenter)
            }
        }
}

@Composable
fun AmbientAlpineBackdrop(
    modifier: Modifier = Modifier,
    preserveTopBaseColor: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .ambientAlpineBackdrop(preserveTopBaseColor = preserveTopBaseColor),
        content = content
    )
}
