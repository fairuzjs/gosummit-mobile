package com.example.gosummit

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.gosummit.core.common.LocalGoSummitNotifications
import com.example.gosummit.core.navigation.GoSummitBottomBar
import com.example.gosummit.core.navigation.NavRoutes
import com.example.gosummit.ui.theme.ClassicSolidThemeScope
import com.example.gosummit.ui.theme.DarkGoSummitColors
import com.example.gosummit.ui.theme.GoSummitTheme
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.GoSummitVisualStyle
import com.example.gosummit.ui.theme.LightGoSummitColors
import com.example.gosummit.ui.theme.LocalGoSummitHazeState
import com.example.gosummit.ui.theme.LocalGoSummitVisualStyle
import com.example.gosummit.ui.theme.ambientAlpineBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LiquidGlassIsolationTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun userThemeUsesLiquidGlassAndBottomBarWithSpotlightWorks() {
        var observedStyle: GoSummitVisualStyle? = null
        var observedSurfaceAlpha = 1f
        val routes = listOf(NavRoutes.HOME, NavRoutes.EXPLORE, NavRoutes.TICKETS, NavRoutes.PROFILE)

        compose.setContent {
            GoSummitTheme(darkTheme = true) {
                observedStyle = LocalGoSummitVisualStyle.current
                observedSurfaceAlpha = GoSummitThemeColors.current.surface.alpha
                val hazeState = rememberHazeState()
                var selectedIndex by remember { mutableIntStateOf(0) }

                Box(Modifier.fillMaxSize().ambientAlpineBackdrop()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .hazeSource(state = hazeState),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Tab aktif: ${routes[selectedIndex]}")
                    }
                    Box(Modifier.align(Alignment.BottomCenter)) {
                        GoSummitBottomBar(
                            selectedRoute = routes[selectedIndex],
                            onSelectRoute = { route ->
                                val idx = routes.indexOf(route)
                                if (idx >= 0) selectedIndex = idx
                            },
                            hazeState = hazeState
                        )
                    }
                }
            }
        }

        compose.runOnIdle {
            assertEquals(GoSummitVisualStyle.LiquidGlass, observedStyle)
            assertTrue("Expected translucent Liquid Glass surface", observedSurfaceAlpha < 0.95f)
        }
        compose.onNodeWithText("Tab aktif: ${NavRoutes.HOME}").assertIsDisplayed()
        compose.onNodeWithText("Jelajahi").performClick()
        compose.onNodeWithText("Tab aktif: ${NavRoutes.EXPLORE}").assertIsDisplayed()
        compose.onNodeWithText("Profil").performClick()
        compose.onNodeWithText("Tab aktif: ${NavRoutes.PROFILE}").assertIsDisplayed()
    }

    @Test
    fun adminClassicSolidScopeIsolatesDarkThemeAndNotifications() {
        var darkAdminStyle: GoSummitVisualStyle? = null
        var darkAdminSurfaceAlpha = 0f
        var darkAdminBg = DarkGoSummitColors.bg
        var darkAdminHaze: HazeState? = null

        compose.setContent {
            GoSummitTheme(darkTheme = true) {
                val notifications = LocalGoSummitNotifications.current
                ClassicSolidThemeScope {
                    darkAdminStyle = LocalGoSummitVisualStyle.current
                    darkAdminSurfaceAlpha = GoSummitThemeColors.current.surface.alpha
                    darkAdminBg = GoSummitThemeColors.current.bg
                    darkAdminHaze = LocalGoSummitHazeState.current
                    notifications.forceClassicSolid = true

                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Button(onClick = { notifications.show("Aksi admin berhasil disimpan") }) {
                            Text("Simpan Admin")
                        }
                    }
                }
            }
        }

        compose.runOnIdle {
            assertEquals(GoSummitVisualStyle.ClassicSolid, darkAdminStyle)
            assertEquals(1f, darkAdminSurfaceAlpha, 0.001f)
            assertEquals(DarkGoSummitColors.bg, darkAdminBg)
            assertNull(darkAdminHaze)
        }

        compose.onNodeWithText("Simpan Admin").performClick()
        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Aksi admin berhasil disimpan").fetchSemanticsNodes().size == 1
        }
        compose.onNodeWithText("Aksi admin berhasil disimpan").assertIsDisplayed()
    }

    @Test
    fun adminClassicSolidScopeIsolatesLightTheme() {
        var lightAdminStyle: GoSummitVisualStyle? = null
        var lightAdminSurfaceAlpha = 0f
        var lightAdminSurface = LightGoSummitColors.surface

        compose.setContent {
            GoSummitTheme(darkTheme = false) {
                ClassicSolidThemeScope {
                    lightAdminStyle = LocalGoSummitVisualStyle.current
                    lightAdminSurfaceAlpha = GoSummitThemeColors.current.surface.alpha
                    lightAdminSurface = GoSummitThemeColors.current.surface
                    Text("Admin Light Solid")
                }
            }
        }

        compose.onNodeWithText("Admin Light Solid").assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(GoSummitVisualStyle.ClassicSolid, lightAdminStyle)
            assertEquals(1f, lightAdminSurfaceAlpha, 0.001f)
            assertEquals(LightGoSummitColors.surface, lightAdminSurface)
        }
    }
}
