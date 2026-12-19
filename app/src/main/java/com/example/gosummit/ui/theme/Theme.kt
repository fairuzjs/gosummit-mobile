package com.example.gosummit.ui.theme

import com.example.gosummit.core.common.GoSummitFeedbackProvider
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Semantic GoSummit color tokens adapting cleanly between Alpine Blue (Dark)
 * and Clean Alpine Daylight (Light) across all feature and admin screens.
 */
@Immutable
data class GoSummitColors(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceInset: Color,
    val surfaceSubtle: Color,
    val border: Color,
    val primary: Color,
    val primarySolid: Color,
    val skyAccent: Color,
    val emerald: Color,
    val emeraldText: Color,
    val emeraldBg: Color,
    val emeraldBorder: Color,
    val infoBg: Color,
    val infoBorder: Color,
    val infoText: Color,
    val warningBg: Color,
    val warningBorder: Color,
    val warningText: Color,
    val dangerBg: Color,
    val dangerBorder: Color,
    val dangerText: Color,
    val purpleBg: Color,
    val purpleBorder: Color,
    val purpleText: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val headerBg: Color,
    val headerContent: Color,
    val headerSubtitle: Color,
    val bottomBarBg: Color,
    val bottomBarBorderTop: Color,
    val bottomBarBorderBottom: Color,
    val bottomBarActiveIcon: Color,
    val bottomBarActiveText: Color,
    val bottomBarInactive: Color,
    val bottomBarLampCore: Color,
    val bottomBarLampEdge: Color
)

val DarkGoSummitColors = GoSummitColors(
    isDark = true,
    bg = AlpineNavyBg,
    surface = AlpineCardSurface,
    surfaceElevated = AlpineCardElevated,
    surfaceInset = AlpineCardInset,
    surfaceSubtle = Color(0xFF1A2640),
    border = AlpineBorder,
    primary = AlpineBlueLight,
    primarySolid = AlpineBlueAccent,
    skyAccent = AlpineSkyAccent,
    emerald = AlpineEmerald,
    emeraldText = Color(0xFF34D399),
    emeraldBg = Color(0xFF10B981).copy(alpha = 0.14f),
    emeraldBorder = Color(0xFF10B981).copy(alpha = 0.35f),
    infoBg = Color(0xFF1E3A5F).copy(alpha = 0.55f),
    infoBorder = AlpineBlueLight.copy(alpha = 0.36f),
    infoText = Color(0xFF93C5FD),
    warningBg = Color(0xFF78350F).copy(alpha = 0.34f),
    warningBorder = StatusWarningOrange.copy(alpha = 0.36f),
    warningText = Color(0xFFFBBF24),
    dangerBg = Color(0xFF451A1E),
    dangerBorder = Color(0xFF7F1D1D),
    dangerText = Color(0xFFFCA5A5),
    purpleBg = Color(0xFF6366F1).copy(alpha = 0.16f),
    purpleBorder = Color(0xFF818CF8).copy(alpha = 0.36f),
    purpleText = Color(0xFFC7D2FE),
    textPrimary = AlpineTextPrimary,
    textSecondary = AlpineTextSecondary,
    textMuted = AlpineTextMuted,
    headerBg = AlpineCardSurface,
    headerContent = AlpineTextPrimary,
    headerSubtitle = AlpineTextSecondary,
    bottomBarBg = AlpineBottomBarBg,
    bottomBarBorderTop = Color.White.copy(alpha = 0.14f),
    bottomBarBorderBottom = Color.White.copy(alpha = 0.04f),
    bottomBarActiveIcon = Color.White,
    bottomBarActiveText = Color(0xFFF8FAFC),
    bottomBarInactive = Color(0xFF64748B),
    bottomBarLampCore = Color.White,
    bottomBarLampEdge = Color(0xFF93C5FD).copy(alpha = 0.35f)
)

val LightGoSummitColors = GoSummitColors(
    isDark = false,
    bg = AlpineLightBg,
    surface = AlpineLightSurface,
    surfaceElevated = AlpineLightSurfaceElevated,
    surfaceInset = AlpineLightSurfaceInset,
    surfaceSubtle = Color(0xFFF1F5F9),
    border = AlpineLightBorder,
    primary = AlpineBlueAccent,
    primarySolid = AlpineBlueAccent,
    skyAccent = Color(0xFF1D4ED8),
    emerald = AlpineEmeraldDark,
    emeraldText = Color(0xFF047857),
    emeraldBg = Color(0xFFECFDF5),
    emeraldBorder = Color(0xFFA7F3D0),
    infoBg = Color(0xFFEFF6FF),
    infoBorder = Color(0xFFBFDBFE),
    infoText = Color(0xFF1D4ED8),
    warningBg = Color(0xFFFFFBEB),
    warningBorder = Color(0xFFFDE68A),
    warningText = Color(0xFFB45309),
    dangerBg = Color(0xFFFEF2F2),
    dangerBorder = Color(0xFFFECACA),
    dangerText = Color(0xFFDC2626),
    purpleBg = Color(0xFFEEF2FF),
    purpleBorder = Color(0xFFC7D2FE),
    purpleText = Color(0xFF4338CA),
    textPrimary = AlpineLightTextPrimary,
    textSecondary = AlpineLightTextSecondary,
    textMuted = AlpineLightTextMuted,
    headerBg = Color.White,
    headerContent = AlpineLightTextPrimary,
    headerSubtitle = AlpineLightTextSecondary,
    bottomBarBg = Color.White,
    bottomBarBorderTop = Color(0xFFCBD5E1),
    bottomBarBorderBottom = Color(0xFFE2E8F0),
    bottomBarActiveIcon = AlpineBlueAccent,
    bottomBarActiveText = AlpineBlueAccent,
    bottomBarInactive = Color(0xFF64748B),
    bottomBarLampCore = AlpineBlueAccent,
    bottomBarLampEdge = AlpineBlueLight.copy(alpha = 0.55f)
)

/**
 * Balanced Frosted Liquid Glass palette (Dark Mode) for User-facing screens.
 */
val DarkLiquidGlassColors = DarkGoSummitColors.copy(
    surface = Color(0xFF13203A).copy(alpha = 0.66f),
    surfaceElevated = Color(0xFF1B2C4E).copy(alpha = 0.74f),
    surfaceInset = Color(0xFF0B1426).copy(alpha = 0.58f),
    surfaceSubtle = Color(0xFF1A2947).copy(alpha = 0.50f),
    border = Color.White.copy(alpha = 0.17f),
    infoBg = Color(0xFF1E3A5F).copy(alpha = 0.48f),
    infoBorder = Color(0xFF93C5FD).copy(alpha = 0.34f),
    emeraldBg = Color(0xFF10B981).copy(alpha = 0.16f),
    emeraldBorder = Color(0xFF34D399).copy(alpha = 0.36f),
    warningBg = Color(0xFF78350F).copy(alpha = 0.36f),
    warningBorder = Color(0xFFFBBF24).copy(alpha = 0.36f),
    dangerBg = Color(0xFF451A1E).copy(alpha = 0.76f),
    dangerBorder = Color(0xFFF87171).copy(alpha = 0.36f),
    headerBg = Color(0xFF0E172C).copy(alpha = 0.72f),
    bottomBarBg = Color(0xFF0E172C).copy(alpha = 0.58f),
    bottomBarBorderTop = Color.White.copy(alpha = 0.34f),
    bottomBarBorderBottom = Color(0xFF60A5FA).copy(alpha = 0.22f),
    bottomBarInactive = Color(0xFF94A3B8)
)

/**
 * Balanced Frosted Liquid Glass palette (Light Mode) for User-facing screens.
 */
val LightLiquidGlassColors = LightGoSummitColors.copy(
    surface = Color.White.copy(alpha = 0.76f),
    surfaceElevated = Color.White.copy(alpha = 0.86f),
    surfaceInset = Color(0xFFF3F8FF).copy(alpha = 0.72f),
    surfaceSubtle = Color(0xFFEEF5FD).copy(alpha = 0.68f),
    border = Color(0xFFC4D7F0).copy(alpha = 0.72f),
    infoBg = Color(0xFFE8F2FF).copy(alpha = 0.76f),
    infoBorder = Color(0xFF93C5FD).copy(alpha = 0.65f),
    emeraldBg = Color(0xFFECFDF5).copy(alpha = 0.78f),
    emeraldBorder = Color(0xFF6EE7B7).copy(alpha = 0.70f),
    warningBg = Color(0xFFFFFBEB).copy(alpha = 0.80f),
    warningBorder = Color(0xFFFCD34D).copy(alpha = 0.70f),
    dangerBg = Color(0xFFFEF2F2).copy(alpha = 0.82f),
    dangerBorder = Color(0xFFFCA5A5).copy(alpha = 0.72f),
    headerBg = Color.White.copy(alpha = 0.76f),
    bottomBarBg = Color.White.copy(alpha = 0.68f),
    bottomBarBorderTop = Color.White.copy(alpha = 0.96f),
    bottomBarBorderBottom = Color(0xFFBFDBFE).copy(alpha = 0.62f),
    bottomBarInactive = Color(0xFF475569)
)

/**
 * Isolates Admin Panel routes inside the Classic Solid design tokens so admin screens,
 * dialogs, and notifications retain their crisp solid presentation.
 */
@Composable
fun ClassicSolidThemeScope(content: @Composable () -> Unit) {
    val isDark = GoSummitThemeColors.current.isDark
    val solidColors = if (isDark) DarkGoSummitColors else LightGoSummitColors
    CompositionLocalProvider(
        LocalGoSummitVisualStyle provides GoSummitVisualStyle.ClassicSolid,
        LocalGoSummitColors provides solidColors,
        LocalGoSummitHazeState provides null,
        content = content
    )
}

val LocalGoSummitColors = staticCompositionLocalOf { DarkGoSummitColors }

object GoSummitThemeColors {
    val current: GoSummitColors
        @Composable
        @ReadOnlyComposable
        get() = LocalGoSummitColors.current
}

private val LightColorScheme = lightColorScheme(
    primary = AlpineBlueAccent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = AlpineEmeraldDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCFCE7),
    onSecondaryContainer = Color(0xFF065F46),
    tertiary = AlpineBlueLight,
    onTertiary = Color.White,
    background = AlpineLightBg,
    onBackground = AlpineLightTextPrimary,
    surface = AlpineLightSurface,
    onSurface = AlpineLightTextPrimary,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = AlpineLightTextSecondary,
    outline = AlpineLightBorder,
    outlineVariant = Color(0xFFCBD5E1),
    error = StatusErrorRed,
    onError = Color.White,
    errorContainer = Color(0xFFFEF2F2),
    onErrorContainer = Color(0xFF991B1B)
)

private val DarkColorScheme = darkColorScheme(
    primary = AlpineBlueLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = AlpineEmerald,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF064E3B),
    onSecondaryContainer = Color(0xFF6EE7B7),
    tertiary = AlpineSkyAccent,
    onTertiary = AlpineNavyBg,
    background = AlpineNavyBg,
    onBackground = AlpineTextPrimary,
    surface = AlpineCardSurface,
    onSurface = AlpineTextPrimary,
    surfaceVariant = AlpineCardElevated,
    onSurfaceVariant = AlpineTextSecondary,
    outline = AlpineBorder,
    outlineVariant = Color(0xFF334155),
    error = Color(0xFFEF4444),
    onError = Color.White,
    errorContainer = Color(0xFF451A1E),
    onErrorContainer = Color(0xFFFCA5A5)
)

private fun Context.findActivity(): Activity? {
    var currentContext = this
    while (currentContext is ContextWrapper) {
        if (currentContext is Activity) return currentContext
        currentContext = currentContext.baseContext
    }
    return null
}

@Composable
fun GoSummitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    visualStyle: GoSummitVisualStyle = GoSummitVisualStyle.LiquidGlass,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val summitColors = when (visualStyle) {
        GoSummitVisualStyle.LiquidGlass -> if (darkTheme) DarkLiquidGlassColors else LightLiquidGlassColors
        GoSummitVisualStyle.ClassicSolid -> if (darkTheme) DarkGoSummitColors else LightGoSummitColors
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context.findActivity()
            if (activity != null) {
                val window = activity.window
                @Suppress("DEPRECATION")
                window.statusBarColor = android.graphics.Color.TRANSPARENT
                @Suppress("DEPRECATION")
                window.navigationBarColor = android.graphics.Color.TRANSPARENT
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalGoSummitVisualStyle provides visualStyle,
        LocalGoSummitColors provides summitColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = { GoSummitFeedbackProvider(content) }
        )
    }
}
