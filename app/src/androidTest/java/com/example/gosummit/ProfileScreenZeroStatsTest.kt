package com.example.gosummit

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.gosummit.data.repository.AuthRepository
import com.example.gosummit.data.repository.BookingRepository
import com.example.gosummit.domain.model.UserProfile
import com.example.gosummit.feature.profile.ui.ProfileScreen
import com.example.gosummit.feature.profile.viewmodel.ProfileViewModel
import com.example.gosummit.ui.theme.GoSummitTheme
import com.google.firebase.FirebaseApp
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class ProfileScreenZeroStatsTest {

    @get:Rule
    val compose = createComposeRule()

    @Before
    fun setUp() {
        // Keep demo-profile assertions offline, independent of previous Firebase fixtures.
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
    fun newlyRegisteredUser_displaysAllZeroStatisticsAndCleanDefaults() {
        val newUid = "user_new_zero_ui"
        AuthRepository.demoProfiles[newUid] = UserProfile(
            uid = newUid,
            fullName = "Testing",
            email = "testing@gmail.com",
            phoneNumber = "",
            instagramUrl = "",
            tiktokUrl = "",
            savedHikers = emptyList()
        )
        BookingRepository.demoBookings.clear()

        val profileViewModel = ProfileViewModel(AuthRepository(), BookingRepository())
        profileViewModel.loadProfile(newUid, forceRefresh = true)

        compose.setContent {
            GoSummitTheme(darkTheme = true) {
                ProfileScreen(
                    onLogout = {},
                    viewModel = profileViewModel
                )
            }
        }

        compose.waitForIdle()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithText("Testing").fetchSemanticsNodes().isNotEmpty()
        }
        // Let CountUpIntText finish settling
        android.os.SystemClock.sleep(1_100)
        compose.waitForIdle()

        compose.onNodeWithText("Testing").assertIsDisplayed()
        compose.onNodeWithText("testing@gmail.com").assertIsDisplayed()
        compose.onNodeWithText("Belum diisi").assertIsDisplayed()
        compose.onNodeWithText("Tambah IG").assertIsDisplayed()
        compose.onNodeWithText("Tambah TikTok").assertIsDisplayed()

        // All 3 statistics cards must show 0 and empty-state badges
        assert(compose.onAllNodesWithText("0").fetchSemanticsNodes().size >= 4) {
            "Expected zero counters (3 stats + empty roster badge) on newly registered profile"
        }
        compose.onNodeWithText("0%").assertIsDisplayed()
        compose.onNodeWithText("Kosong").assertIsDisplayed()
        compose.onNodeWithText("Belum").assertIsDisplayed()
        compose.onNodeWithText("Pendakian").assertIsDisplayed()
        compose.onNodeWithText("Tiket Booking").assertIsDisplayed()
        compose.onNodeWithText("Gunung").assertIsDisplayed()
        compose.onNodeWithText("Belum ada rombongan • Ketuk atur").assertIsDisplayed()

        // Hardcoded developer personal defaults must NOT leak to new accounts
        assert(compose.onAllNodesWithText("danendra", substring = true, ignoreCase = true).fetchSemanticsNodes().isEmpty())
        assert(compose.onAllNodesWithText("0812-3456-7891").fetchSemanticsNodes().isEmpty())
        assert(compose.onAllNodesWithText("Ketua & 4 Anggota Siap").fetchSemanticsNodes().isEmpty())
        assert(compose.onAllNodesWithText("100%").fetchSemanticsNodes().isEmpty())

        val app = ApplicationProvider.getApplicationContext<Application>()
        val bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        File(app.getExternalFilesDir(null), "profile-new-user-zero-stats.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        bitmap.recycle()
    }
}

