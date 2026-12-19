package com.example.gosummit.core.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.GoSummitVisualStyle
import com.example.gosummit.ui.theme.LiquidGlassTier
import com.example.gosummit.ui.theme.LocalGoSummitVisualStyle
import com.example.gosummit.ui.theme.resolveLiquidGlassPalette

@Composable
fun GoSummitPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    val isInteractive = enabled && !isLoading
    val interactionSource = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .pressScale(interactionSource = interactionSource, enabled = isInteractive),
        enabled = isInteractive,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.5.dp
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
fun GoSummitOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    val isInteractive = enabled && !isLoading
    val interactionSource = remember { MutableInteractionSource() }
    val isLiquidGlass = LocalGoSummitVisualStyle.current == GoSummitVisualStyle.LiquidGlass
    val colors = GoSummitThemeColors.current
    val glassPalette = remember(colors.isDark) { resolveLiquidGlassPalette(colors, LiquidGlassTier.Pill) }
    val glassShape = RoundedCornerShape(16.dp)
    OutlinedButton(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .pressScale(interactionSource = interactionSource, enabled = isInteractive),
        enabled = isInteractive,
        shape = if (isLiquidGlass) glassShape else MaterialTheme.shapes.medium,
        colors = if (isLiquidGlass) {
            ButtonDefaults.outlinedButtonColors(
                containerColor = glassPalette.fillTop,
                contentColor = colors.textPrimary
            )
        } else {
            ButtonDefaults.outlinedButtonColors()
        },
        border = if (isLiquidGlass) {
            BorderStroke(
                1.dp,
                Brush.linearGradient(
                    listOf(glassPalette.rimTopStart, glassPalette.rimMid, glassPalette.rimBottomEnd)
                )
            )
        } else {
            ButtonDefaults.outlinedButtonBorder(enabled = isInteractive)
        }
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 2.5.dp
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
