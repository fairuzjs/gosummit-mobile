package com.example.gosummit

import androidx.compose.ui.unit.dp
import com.example.gosummit.ui.theme.DarkGoSummitColors
import com.example.gosummit.ui.theme.DarkLiquidGlassColors
import com.example.gosummit.ui.theme.LightGoSummitColors
import com.example.gosummit.ui.theme.LightLiquidGlassColors
import com.example.gosummit.ui.theme.LiquidGlassTier
import com.example.gosummit.ui.theme.resolveLiquidGlassPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LiquidGlassThemeTest {

    @Test
    fun balancedFrostedPalettesRemainTranslucentWithSpecularRimInDarkAndLight() {
        val palettes = listOf(DarkLiquidGlassColors, LightLiquidGlassColors)
        palettes.forEach { colors ->
            LiquidGlassTier.entries.forEach { tier ->
                val p = resolveLiquidGlassPalette(colors, tier)
                assertTrue(
                    "Expected translucent top fill for isDark=${colors.isDark} tier=$tier",
                    p.fillTop.alpha in 0.45f..0.96f
                )
                assertTrue(
                    "Expected translucent bottom fill for isDark=${colors.isDark} tier=$tier",
                    p.fillBottom.alpha in 0.45f..0.95f
                )
                assertTrue("Expected positive blur radius for $tier", p.blurRadius > 0.dp)
                assertTrue("Expected visible Fresnel rim for $tier", p.rimTopStart.alpha > 0.1f)
                assertTrue("Expected positive border width for $tier", p.borderWidth > 0.dp)
            }
        }
    }

    @Test
    fun adminClassicSolidTokensRemainFullyOpaqueWhileMatchingBaseBackground() {
        assertEquals(1f, DarkGoSummitColors.surface.alpha, 0.001f)
        assertEquals(1f, LightGoSummitColors.surface.alpha, 0.001f)
        assertEquals(1f, DarkGoSummitColors.bg.alpha, 0.001f)
        assertEquals(1f, LightGoSummitColors.bg.alpha, 0.001f)

        // Base backgrounds must match so top-fading banners melt seamlessly without alpha seams.
        assertEquals(DarkGoSummitColors.bg, DarkLiquidGlassColors.bg)
        assertEquals(LightGoSummitColors.bg, LightLiquidGlassColors.bg)

        // User Liquid Glass surface tokens must be translucent.
        assertTrue(DarkLiquidGlassColors.surface.alpha < 0.95f)
        assertTrue(LightLiquidGlassColors.surface.alpha < 0.95f)
    }
}
