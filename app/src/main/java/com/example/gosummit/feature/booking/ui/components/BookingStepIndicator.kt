package com.example.gosummit.feature.booking.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.LiquidGlassTier
import com.example.gosummit.ui.theme.liquidGlass

@Composable
fun BookingStepIndicator(
    currentStep: Int,
    modifier: Modifier = Modifier,
    availableSteps: Set<Int> = setOf(currentStep),
    onStepClick: (Int) -> Unit = {}
) {
    val colors = GoSummitThemeColors.current
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .liquidGlass(
                shape = RoundedCornerShape(16.dp),
                tier = LiquidGlassTier.Pill,
                elevationOverride = 0.dp
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf("Data Pendaki", "Ringkasan", "Pembayaran").forEachIndexed { index, label ->
            val step = index + 1
            val active = currentStep == step
            val completed = currentStep > step
            val tint by animateColorAsState(
                if (active) colors.skyAccent else if (completed) colors.emeraldText else colors.textMuted,
                label = "step-$step"
            )
            Column(
                Modifier.weight(1f).clip(MaterialTheme.shapes.medium)
                    .selectable(active, enabled = step in availableSteps, role = Role.Tab) { onStepClick(step) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(Modifier.size(28.dp).clip(CircleShape)
                    .background(if (active) colors.primarySolid else if (completed) colors.emeraldBg else colors.surfaceElevated),
                    contentAlignment = Alignment.Center) {
                    if (completed) Icon(Icons.Default.Check, null, Modifier.size(16.dp), colors.emeraldText)
                    else Text("$step", color = if (active) colors.textPrimary else tint,
                        fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelMedium)
                }
                Text("$step. $label", color = tint, style = MaterialTheme.typography.labelSmall)
            }
            if (step < 3) HorizontalDivider(Modifier.width(12.dp), color = if (completed) colors.emerald else colors.border)
        }
    }
}
