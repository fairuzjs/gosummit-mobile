package com.example.gosummit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.gosummit.data.repository.AuthRepository
import com.example.gosummit.data.repository.BookingRepository
import com.example.gosummit.domain.model.UserProfile
import com.example.gosummit.feature.profile.ui.EditProfileScreen
import com.example.gosummit.feature.profile.ui.ProfileScreen
import com.example.gosummit.feature.profile.viewmodel.ProfileViewModel
import com.example.gosummit.ui.theme.GoSummitTheme
import com.google.firebase.FirebaseApp
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileBannerTest {

    @get:Rule
    val compose = createComposeRule()

    @Before
    fun setUp() {
        FirebaseApp.getApps(ApplicationProvider.getApplicationContext()).forEach { it.delete() }
        AuthRepository().logout()
        AuthRepository.demoProfiles.clear()
        BookingRepository.demoBookings.clear()
    }

    @After
    fun tearDown() {
        AuthRepository().logout()
        AuthRepository.demoProfiles.clear()
        BookingRepository.demoBookings.clear()
        FirebaseApp.initializeApp(ApplicationProvider.getApplicationContext())
    }

    @Test
    fun profileScreen_keepsCleanHeaderInDarkAndLightModes() {
        val uid = "user_banner_clean_header"
        AuthRepository.demoProfiles[uid] = UserProfile(
            uid = uid,
            fullName = "Fairuz Pendaki",
            email = "fairuz@gosummit.id",
            bannerUrl = "https://images.gosummit.id/banners/custom_sunset.jpg"
        )

        val viewModel = ProfileViewModel(AuthRepository(), BookingRepository())
        viewModel.loadProfile(uid, forceRefresh = true)

        var darkMode by mutableStateOf(true)
        compose.setContent {
            GoSummitTheme(darkTheme = darkMode) {
                ProfileScreen(
                    onLogout = {},
                    viewModel = viewModel
                )
            }
        }

        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("Fairuz Pendaki").fetchSemanticsNodes().isNotEmpty()
        }

        // Dark mode: clean header with PASPOR PENDAKI, Profil Saya, ID QR, and NO banner edit button
        compose.onNodeWithText("PASPOR PENDAKI").assertIsDisplayed()
        compose.onNodeWithText("Profil Saya").assertIsDisplayed()
        compose.onNodeWithText("ID QR").assertIsDisplayed()
        compose.onNodeWithText("Ubah Banner").assertDoesNotExist()

        // Switch to Light mode (Daylight Mist) and verify header remains clean and readable
        compose.runOnIdle { darkMode = false }
        compose.waitForIdle()
        compose.onNodeWithText("PASPOR PENDAKI").assertIsDisplayed()
        compose.onNodeWithText("Profil Saya").assertIsDisplayed()
        compose.onNodeWithText("ID QR").assertIsDisplayed()
        compose.onNodeWithText("Ubah Banner").assertDoesNotExist()
    }

    @Test
    fun editProfileScreen_showsBannerControlsSourceDialogAndResetFlow() {
        val uid = "user_banner_edit_ui"
        AuthRepository.demoProfiles[uid] = UserProfile(
            uid = uid,
            fullName = "Fairuz Pendaki",
            email = "fairuz@gosummit.id",
            bannerUrl = "https://images.gosummit.id/banners/custom_peak.jpg"
        )

        val viewModel = ProfileViewModel(AuthRepository(), BookingRepository())
        viewModel.loadProfile(uid, forceRefresh = true)
        viewModel.startEditing()

        var navigatedBack = 0
        compose.setContent {
            GoSummitTheme(darkTheme = false) {
                EditProfileScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navigatedBack++ }
                )
            }
        }

        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("Banner Header Profil").fetchSemanticsNodes().isNotEmpty()
        }

        compose.onNodeWithText("Banner Header Profil").assertIsDisplayed()
        compose.onNodeWithText("Banner Kustom").assertIsDisplayed()
        compose.onNodeWithText("Ubah Banner").assertIsDisplayed()

        // Open banner source picker dialog
        compose.onNodeWithText("Ubah Banner").performClick()
        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Ubah Banner Profil").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Foto Kamera").assertIsDisplayed()
        compose.onNodeWithText("Upload Galeri").assertIsDisplayed()
        compose.onNodeWithText("Batal").performClick()
        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Ubah Banner Profil").fetchSemanticsNodes().isEmpty()
        }

        // Open reset banner confirmation dialog and confirm reset to default
        compose.onNodeWithContentDescription("Kembalikan Banner Bawaan").performClick()
        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Kembalikan Banner Bawaan?").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Gunakan Banner Bawaan").performClick()
        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Kembalikan Banner Bawaan?").fetchSemanticsNodes().isEmpty()
        }
        compose.onNodeWithText("Banner Bawaan").assertIsDisplayed()

        // Save changes and verify bannerUrl is cleared in repository
        compose.onNodeWithText("Simpan Perubahan").performClick()
        compose.waitUntil(3_000) { navigatedBack == 1 }
        assertEquals("", viewModel.uiState.value.userProfile?.bannerUrl)
    }
}

