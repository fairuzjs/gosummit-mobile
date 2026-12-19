package com.example.gosummit

import com.example.gosummit.ui.theme.DarkGoSummitColors
import com.example.gosummit.ui.theme.LightGoSummitColors
import com.example.gosummit.ui.theme.ThemeMode
import com.example.gosummit.ui.theme.resolveIsDarkTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemePreferencesTest {

    @Test
    fun themeMode_hasExpectedThreeOptionsWithLabels() {
        val entries = ThemeMode.entries
        assertEquals(3, entries.size)
        assertEquals(listOf(ThemeMode.DARK, ThemeMode.LIGHT, ThemeMode.SYSTEM), entries)

        assertEquals("Gelap (Alpine Blue)", ThemeMode.DARK.label)
        assertEquals("Terang", ThemeMode.LIGHT.label)
        assertEquals("Ikuti Sistem", ThemeMode.SYSTEM.label)

        entries.forEach { mode ->
            assertTrue("${mode.name} storageKey must not be blank", mode.storageKey.isNotBlank())
            assertTrue("${mode.name} label must not be blank", mode.label.isNotBlank())
            assertTrue("${mode.name} subtitle must not be blank", mode.subtitle.isNotBlank())
        }
    }

    @Test
    fun themeModeFromStorageKey_parsesCaseInsensitivelyAndFallsBackToDark() {
        assertEquals(ThemeMode.DARK, ThemeMode.fromStorageKey("dark"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromStorageKey("DARK"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromStorageKey("light"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromStorageKey("LiGhT"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageKey("system"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageKey("SYSTEM"))

        assertEquals(ThemeMode.DARK, ThemeMode.fromStorageKey(null))
        assertEquals(ThemeMode.DARK, ThemeMode.fromStorageKey(""))
        assertEquals(ThemeMode.DARK, ThemeMode.fromStorageKey("   "))
        assertEquals(ThemeMode.DARK, ThemeMode.fromStorageKey("unknown_mode"))
    }

    @Test
    fun resolveIsDarkTheme_handlesAllModeAndSystemCombinations() {
        assertTrue(resolveIsDarkTheme(ThemeMode.DARK, systemInDarkTheme = true))
        assertTrue(resolveIsDarkTheme(ThemeMode.DARK, systemInDarkTheme = false))

        assertFalse(resolveIsDarkTheme(ThemeMode.LIGHT, systemInDarkTheme = true))
        assertFalse(resolveIsDarkTheme(ThemeMode.LIGHT, systemInDarkTheme = false))

        assertTrue(resolveIsDarkTheme(ThemeMode.SYSTEM, systemInDarkTheme = true))
        assertFalse(resolveIsDarkTheme(ThemeMode.SYSTEM, systemInDarkTheme = false))
    }

    @Test
    fun goSummitColorPalettes_haveDistinctDarkAndLightTokens() {
        assertTrue(DarkGoSummitColors.isDark)
        assertFalse(LightGoSummitColors.isDark)

        assertNotEquals(DarkGoSummitColors.bg, LightGoSummitColors.bg)
        assertNotEquals(DarkGoSummitColors.surface, LightGoSummitColors.surface)
        assertNotEquals(DarkGoSummitColors.surfaceElevated, LightGoSummitColors.surfaceElevated)
        assertNotEquals(DarkGoSummitColors.border, LightGoSummitColors.border)
        assertNotEquals(DarkGoSummitColors.textPrimary, LightGoSummitColors.textPrimary)
        assertNotEquals(DarkGoSummitColors.textSecondary, LightGoSummitColors.textSecondary)
        assertNotEquals(DarkGoSummitColors.headerBg, LightGoSummitColors.headerBg)
        assertNotEquals(DarkGoSummitColors.bottomBarBg, LightGoSummitColors.bottomBarBg)
    }
}

