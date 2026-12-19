package com.example.gosummit

import android.graphics.Bitmap
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.example.gosummit.core.navigation.GoSummitBottomBar
import com.example.gosummit.core.navigation.NavRoutes
import com.example.gosummit.data.repository.AuthRepository
import com.example.gosummit.data.repository.BookingRepository
import com.example.gosummit.domain.model.UserProfile
import com.example.gosummit.feature.profile.ui.ProfileScreen
import com.example.gosummit.feature.profile.viewmodel.ProfileViewModel
import com.example.gosummit.ui.theme.GoSummitTheme
import com.google.firebase.FirebaseApp
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.File

class ProfileRosterFeedbackTest {
    @get:Rule val compose = createComposeRule()

    @Before fun offlineFixtures() {
        FirebaseApp.getApps(ApplicationProvider.getApplicationContext()).forEach { it.delete() }
        AuthRepository.demoProfiles.clear()
        BookingRepository.demoBookings.clear()
    }

    @After fun restoreFirebase() {
        AuthRepository.demoProfiles.clear()
        BookingRepository.demoBookings.clear()
        FirebaseApp.initializeApp(ApplicationProvider.getApplicationContext())
    }

    @Test fun savingRosterClosesEditorAndShowsFeedbackAboveActualBottomBar() {
        val uid = "feedback_roster_test"
        AuthRepository.demoProfiles[uid] = UserProfile(uid = uid, fullName = "Pendaki Uji", email = "pendaki@example.com")
        val model = ProfileViewModel(AuthRepository(), BookingRepository())
        model.loadProfile(uid, forceRefresh = true)
        compose.setContent {
            GoSummitTheme(darkTheme = true) {
                Box(Modifier.fillMaxSize()) {
                    ProfileScreen(onLogout = {}, viewModel = model)
                    GoSummitBottomBar(
                        selectedRoute = NavRoutes.PROFILE, onSelectRoute = {},
                        modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }
            }
        }
        compose.waitUntil(5_000) { model.uiState.value.userProfile?.uid == uid }
        compose.runOnIdle { model.openRosterManagement() }
        compose.onNodeWithText("Simpan Rombongan").assertIsDisplayed().performClick()
        compose.waitUntil(5_000) { !model.uiState.value.showRosterSheet && model.uiState.value.userProfile?.savedHikers?.isNotEmpty() == true }
        compose.waitUntil(3_000) { compose.onAllNodesWithText("Berhasil memperbarui data rombongan").fetchSemanticsNodes().size == 1 }
        compose.onNodeWithText("Berhasil memperbarui data rombongan").assertIsDisplayed()
        compose.onNodeWithText("Simpan Rombongan").assertDoesNotExist()
        val banner = compose.onNodeWithText("Berhasil memperbarui data rombongan").fetchSemanticsNode().boundsInWindow
        val bottomBar = compose.onNodeWithText("Beranda").fetchSemanticsNode().boundsInWindow
        assertTrue(banner.bottom < bottomBar.top)
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val bitmap = instrumentation.uiAutomation.takeScreenshot()
        File(instrumentation.targetContext.getExternalFilesDir(null), "feedback-profile-roster.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        bitmap.recycle()
        assertEquals("Pendaki Uji", AuthRepository.demoProfiles[uid]?.savedHikers?.firstOrNull()?.name)
    }
}
