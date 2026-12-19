package com.example.gosummit.feature.auth.ui

import android.app.Activity
import android.content.ContextWrapper
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.gosummit.core.common.GoSummitFeedbackProvider
import com.example.gosummit.ui.theme.DarkGoSummitColors
import com.example.gosummit.ui.theme.DarkLiquidGlassColors
import com.example.gosummit.ui.theme.GoSummitVisualStyle
import com.example.gosummit.ui.theme.LocalGoSummitColors
import com.example.gosummit.ui.theme.LocalGoSummitVisualStyle
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily

@Composable
internal fun AuthTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            var context = view.context
            while (context is ContextWrapper && context !is Activity) {
                context = context.baseContext
            }
            (context as? Activity)?.window?.let { window ->
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }
    }

    val base = MaterialTheme.typography
    val typography = base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = PlusJakartaSansFontFamily),
        displayMedium = base.displayMedium.copy(fontFamily = PlusJakartaSansFontFamily),
        displaySmall = base.displaySmall.copy(fontFamily = PlusJakartaSansFontFamily),
        headlineLarge = base.headlineLarge.copy(fontFamily = PlusJakartaSansFontFamily),
        headlineMedium = base.headlineMedium.copy(fontFamily = PlusJakartaSansFontFamily),
        headlineSmall = base.headlineSmall.copy(fontFamily = PlusJakartaSansFontFamily),
        titleLarge = base.titleLarge.copy(fontFamily = PlusJakartaSansFontFamily),
        titleMedium = base.titleMedium.copy(fontFamily = PlusJakartaSansFontFamily),
        titleSmall = base.titleSmall.copy(fontFamily = PlusJakartaSansFontFamily),
        bodyLarge = base.bodyLarge.copy(fontFamily = PlusJakartaSansFontFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = PlusJakartaSansFontFamily),
        bodySmall = base.bodySmall.copy(fontFamily = PlusJakartaSansFontFamily),
        labelLarge = base.labelLarge.copy(fontFamily = PlusJakartaSansFontFamily),
        labelMedium = base.labelMedium.copy(fontFamily = PlusJakartaSansFontFamily),
        labelSmall = base.labelSmall.copy(fontFamily = PlusJakartaSansFontFamily)
    )
    val visualStyle = LocalGoSummitVisualStyle.current
    val authColors = (if (visualStyle == GoSummitVisualStyle.LiquidGlass) DarkLiquidGlassColors else DarkGoSummitColors)
        .copy(bg = AuthNavy)
    CompositionLocalProvider(LocalGoSummitColors provides authColors) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = AuthSky,
                onPrimary = AuthNavy,
                primaryContainer = AuthBlue,
                onPrimaryContainer = Color.White,
                background = AuthNavy,
                onBackground = Color(0xFFF5F8FF),
                surface = authColors.surface,
                onSurface = Color(0xFFF5F8FF),
                onSurfaceVariant = AuthMuted,
                outline = authColors.border,
                error = Color(0xFFFFB4AB),
                errorContainer = Color(0xFF42232C),
                onErrorContainer = Color(0xFFFFDAD6)
            ),
            typography = typography,
            content = { GoSummitFeedbackProvider(content) }
        )
    }
}
