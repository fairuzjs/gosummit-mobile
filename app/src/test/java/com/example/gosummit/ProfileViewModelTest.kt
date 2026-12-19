package com.example.gosummit

import com.example.gosummit.core.common.AppDispatchers
import com.example.gosummit.data.repository.AuthRepository
import com.example.gosummit.data.repository.BookingRepository
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.UserProfile
import com.example.gosummit.feature.profile.viewmodel.ProfileViewModel
import com.example.gosummit.feature.profile.viewmodel.SocialUrlValidator
import com.example.gosummit.feature.profile.viewmodel.formatElevationMetersLabel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        AppDispatchers.default = testDispatcher
        AppDispatchers.io = testDispatcher
    }

    @After
    fun tearDown() {
        AppDispatchers.reset()
        Dispatchers.resetMain()
    }

    @Test
    fun socialUrlValidator_validInstagramUrls_returnTrue() {
        assertTrue("Empty URL is valid to allow link removal", SocialUrlValidator.isValidInstagramUrl(""))
        assertTrue(SocialUrlValidator.isValidInstagramUrl("https://instagram.com/danendra_summit"))
        assertTrue(SocialUrlValidator.isValidInstagramUrl("https://www.instagram.com/danendra.summit/"))
        assertTrue(SocialUrlValidator.isValidInstagramUrl("http://instagram.com/danendra_123"))
        assertTrue(SocialUrlValidator.isValidInstagramUrl("instagram.com/danendra"))
        assertTrue(SocialUrlValidator.isValidInstagramUrl("www.instagram.com/danendra"))
    }

    @Test
    fun socialUrlValidator_invalidInstagramUrls_returnFalse() {
        assertFalse(SocialUrlValidator.isValidInstagramUrl("https://facebook.com/danendra"))
        assertFalse(SocialUrlValidator.isValidInstagramUrl("https://twitter.com/danendra"))
        assertFalse(SocialUrlValidator.isValidInstagramUrl("danendra_username"))
        assertFalse(SocialUrlValidator.isValidInstagramUrl("invalid_url"))
    }

    @Test
    fun socialUrlValidator_validTikTokUrls_returnTrue() {
        assertTrue("Empty URL is valid to allow link removal", SocialUrlValidator.isValidTikTokUrl(""))
        assertTrue(SocialUrlValidator.isValidTikTokUrl("https://tiktok.com/@danendra_mountains"))
        assertTrue(SocialUrlValidator.isValidTikTokUrl("https://www.tiktok.com/@danendra.mountains/"))
        assertTrue(SocialUrlValidator.isValidTikTokUrl("tiktok.com/@danendra"))
        assertTrue(SocialUrlValidator.isValidTikTokUrl("www.tiktok.com/@danendra"))
        assertTrue(SocialUrlValidator.isValidTikTokUrl("https://tiktok.com/danendra"))
    }

    @Test
    fun socialUrlValidator_invalidTikTokUrls_returnFalse() {
        assertFalse(SocialUrlValidator.isValidTikTokUrl("https://youtube.com/@danendra"))
        assertFalse(SocialUrlValidator.isValidTikTokUrl("https://instagram.com/@danendra"))
        assertFalse(SocialUrlValidator.isValidTikTokUrl("just_random_text"))
    }

    @Test
    fun profileViewModel_loadProfile_populatesUiState() = runTest {
        val testUid = "user_test_profile_${System.currentTimeMillis()}"
        val initialProfile = UserProfile(
            uid = testUid,
            fullName = "Danendra Fairuz",
            email = "danendra@gosummit.id",
            phoneNumber = "081234567890",
            bio = "Pecinta alam dan pendaki gunung sejati.",
            photoUrl = "https://images.gosummit.id/photos/danendra.jpg",
            instagramUrl = "https://instagram.com/danendra",
            tiktokUrl = "https://tiktok.com/@danendra"
        )
        AuthRepository.demoProfiles[testUid] = initialProfile

        val authRepo = AuthRepository()
        val viewModel = ProfileViewModel(authRepo)
        viewModel.loadProfile(testUid)

        val state = viewModel.uiState.value
        assertNotNull(state.userProfile)
        assertEquals("Danendra Fairuz", state.userProfile?.fullName)
        assertEquals("081234567890", state.userProfile?.phoneNumber)
        assertEquals("Pecinta alam dan pendaki gunung sejati.", state.userProfile?.bio)
        assertEquals("https://images.gosummit.id/photos/danendra.jpg", state.userProfile?.photoUrl)
        assertEquals("https://instagram.com/danendra", state.userProfile?.instagramUrl)
        assertEquals("https://tiktok.com/@danendra", state.userProfile?.tiktokUrl)
    }

    @Test
    fun profileViewModel_saveProfile_withValidFields_updatesProfile() = runTest {
        val testUid = "user_test_update_${System.currentTimeMillis()}"
        val initialProfile = UserProfile(
            uid = testUid,
            fullName = "Pendaki Lama",
            email = "lama@gosummit.id"
        )
        AuthRepository.demoProfiles[testUid] = initialProfile

        val authRepo = AuthRepository()
        val viewModel = ProfileViewModel(authRepo)
        viewModel.loadProfile(testUid)

        viewModel.startEditing()
        viewModel.onFullNameChange("Pendaki Baru")
        viewModel.onPhoneNumberChange("089988776655")
        viewModel.onBioChange("Menuju puncak Mahameru 3676 mdpl.")
        viewModel.onInstagramUrlChange("instagram.com/pendaki_baru")
        viewModel.onTiktokUrlChange("https://www.tiktok.com/@pendaki_baru")

        viewModel.saveProfile()

        val state = viewModel.uiState.value
        assertFalse("Editing mode should close after save", state.isEditing)
        assertNotNull(state.userProfile)
        assertEquals("Pendaki Baru", state.userProfile?.fullName)
        assertEquals("089988776655", state.userProfile?.phoneNumber)
        assertEquals("Menuju puncak Mahameru 3676 mdpl.", state.userProfile?.bio)
        assertEquals("https://instagram.com/pendaki_baru", state.userProfile?.instagramUrl)
        assertEquals("https://www.tiktok.com/@pendaki_baru", state.userProfile?.tiktokUrl)
        assertEquals("Profil berhasil diperbarui.", state.successMessage)
    }

    @Test
    fun profileViewModel_bioLengthConstraint_clampsAndValidatesMax150Chars() = runTest {
        val testUid = "user_test_bio_${System.currentTimeMillis()}"
        val initialProfile = UserProfile(uid = testUid, fullName = "Bio Tester")
        AuthRepository.demoProfiles[testUid] = initialProfile

        val authRepo = AuthRepository()
        val viewModel = ProfileViewModel(authRepo)
        viewModel.loadProfile(testUid)

        viewModel.startEditing()

        // Valid bio <= 150 chars
        val validBio = "A".repeat(150)
        viewModel.onBioChange(validBio)
        assertEquals(150, viewModel.uiState.value.editBio.length)
        assertNull(viewModel.uiState.value.bioError)

        // Typing more than 150 chars triggers validation error and clamps to 150
        val longBio = "B".repeat(180)
        viewModel.onBioChange(longBio)
        assertEquals(150, viewModel.uiState.value.editBio.length)
        assertNotNull(viewModel.uiState.value.bioError)
        assertTrue(viewModel.uiState.value.bioError!!.contains("150"))
    }

    @Test
    fun profileViewModel_saveProfile_withInvalidUrls_setsValidationErrors() = runTest {
        val testUid = "user_test_invalid_${System.currentTimeMillis()}"
        val initialProfile = UserProfile(uid = testUid, fullName = "User Test")
        AuthRepository.demoProfiles[testUid] = initialProfile

        val authRepo = AuthRepository()
        val viewModel = ProfileViewModel(authRepo)
        viewModel.loadProfile(testUid)

        viewModel.startEditing()
        viewModel.onInstagramUrlChange("https://twitter.com/danendra")
        viewModel.onTiktokUrlChange("not_a_valid_tiktok_link")

        viewModel.saveProfile()

        val state = viewModel.uiState.value
        assertTrue("Editing mode should remain open on validation error", state.isEditing)
        assertNotNull(state.instagramUrlError)
        assertTrue(state.instagramUrlError!!.contains("Instagram"))
        assertNotNull(state.tiktokUrlError)
        assertTrue(state.tiktokUrlError!!.contains("TikTok"))
    }

    @Test
    fun profileViewModel_clearSocialUrls_clearsLinksOnSave() = runTest {
        val testUid = "user_test_clear_${System.currentTimeMillis()}"
        val initialProfile = UserProfile(
            uid = testUid,
            fullName = "User Clear",
            instagramUrl = "https://instagram.com/old_ig",
            tiktokUrl = "https://tiktok.com/@old_tiktok"
        )
        AuthRepository.demoProfiles[testUid] = initialProfile

        val authRepo = AuthRepository()
        val viewModel = ProfileViewModel(authRepo)
        viewModel.loadProfile(testUid)

        viewModel.startEditing()
        viewModel.clearInstagramUrl()
        viewModel.clearTiktokUrl()

        viewModel.saveProfile()

        val state = viewModel.uiState.value
        assertEquals("", state.userProfile?.instagramUrl)
        assertEquals("", state.userProfile?.tiktokUrl)
        assertNull(state.instagramUrlError)
        assertNull(state.tiktokUrlError)
    }

    @Test
    fun profileViewModel_photoSelectionAndUpload_updatesPhotoUrl() = runTest {
        val testUid = "user_test_photo_${System.currentTimeMillis()}"
        val initialProfile = UserProfile(
            uid = testUid,
            fullName = "Photo Tester",
            photoUrl = ""
        )
        AuthRepository.demoProfiles[testUid] = initialProfile

        val authRepo = AuthRepository()
        val viewModel = ProfileViewModel(authRepo)
        viewModel.loadProfile(testUid)

        viewModel.startEditing()
        val dummyBytes = byteArrayOf(1, 2, 3, 4, 5)
        viewModel.onPhotoSelected(null, dummyBytes)

        viewModel.saveProfile()

        val state = viewModel.uiState.value
        assertFalse(state.isEditing)
        assertNotNull(state.userProfile)
        assertTrue("Photo URL should be updated after upload", state.userProfile?.photoUrl?.isNotEmpty() == true)
    }

    @Test
    fun profileViewModel_hikingStats_calculatesFromRealConfirmedBookings() = runTest {
        val testUid = "user_stats_test_${System.currentTimeMillis()}"
        val initialProfile = UserProfile(uid = testUid, fullName = "Stats Hiker")
        AuthRepository.demoProfiles[testUid] = initialProfile

        // Seed demo bookings
        BookingRepository.demoBookings.clear()
        BookingRepository.demoBookings.addAll(
            listOf(
                Booking(
                    id = "b1",
                    userId = testUid,
                    mountainId = "sumbing",
                    mountainName = "Gunung Sumbing",
                    bookingStatus = "confirmed",
                    ticketQuantity = 2
                ),
                Booking(
                    id = "b2",
                    userId = testUid,
                    mountainId = "rinjani",
                    mountainName = "Gunung Rinjani",
                    bookingStatus = "confirmed",
                    ticketQuantity = 3
                ),
                Booking(
                    id = "b3",
                    userId = testUid,
                    mountainId = "semeru",
                    mountainName = "Gunung Semeru",
                    bookingStatus = "cancelled", // should NOT count
                    ticketQuantity = 1
                ),
                Booking(
                    id = "b4",
                    userId = testUid,
                    mountainId = "prau",
                    mountainName = "Gunung Prau",
                    bookingStatus = "pending_payment", // should NOT count
                    ticketQuantity = 2
                )
            )
        )

        val authRepo = AuthRepository()
        val bookingRepo = BookingRepository()
        val viewModel = ProfileViewModel(authRepo, bookingRepo)

        viewModel.loadProfile(testUid)

        val stats = viewModel.uiState.value.hikingStats
        assertEquals("Total hikes should only count confirmed bookings", 2, stats.totalHikes)
        assertEquals("Total tickets should be sum of confirmed tickets (2+3)", 5, stats.totalTickets)
        assertEquals("Total mountains should be unique confirmed mountains (sumbing, rinjani)", 2, stats.totalMountains)
    }

    @Test
    fun profileViewModel_hikingStats_zeroForNewUser() = runTest {
        val testUid = "user_new_${System.currentTimeMillis()}"
        val initialProfile = UserProfile(uid = testUid, fullName = "New User")
        AuthRepository.demoProfiles[testUid] = initialProfile

        BookingRepository.demoBookings.clear()

        val authRepo = AuthRepository()
        val bookingRepo = BookingRepository()
        val viewModel = ProfileViewModel(authRepo, bookingRepo)

        viewModel.loadProfile(testUid)

        val stats = viewModel.uiState.value.hikingStats
        assertEquals(0, stats.totalHikes)
        assertEquals(0, stats.totalTickets)
        assertEquals(0, stats.totalMountains)
        assertEquals("", stats.primaryProvinceBadge)
        assertEquals(0, stats.highestElevationMeters)
        assertEquals(0, stats.completedHikesCount)
        assertTrue(viewModel.uiState.value.climbingTimeline.isEmpty())
    }

    @Test
    fun profileViewModel_backwardCompatibility_handlesMissingFieldsGracefully() = runTest {
        val testUid = "user_legacy_${System.currentTimeMillis()}"
        // Legacy profile without bio or photoUrl
        val legacyProfile = UserProfile(
            uid = testUid,
            fullName = "Legacy Hiker",
            email = "legacy@gosummit.id"
        )
        AuthRepository.demoProfiles[testUid] = legacyProfile

        val authRepo = AuthRepository()
        val viewModel = ProfileViewModel(authRepo)
        viewModel.loadProfile(testUid)

        val state = viewModel.uiState.value
        assertNotNull(state.userProfile)
        assertEquals("", state.userProfile?.bio)
        assertEquals("", state.userProfile?.photoUrl)
        assertEquals("", state.userProfile?.bannerUrl)
        assertEquals("", state.userProfile?.instagramUrl)
        assertEquals("", state.userProfile?.tiktokUrl)
    }

    @Test
    fun profileViewModel_logoutConfirmationState_togglesCorrectly() {
        val viewModel = ProfileViewModel()
        assertFalse(viewModel.uiState.value.showLogoutConfirmation)

        viewModel.requestLogout()
        assertTrue(viewModel.uiState.value.showLogoutConfirmation)

        viewModel.dismissLogoutConfirmation()
        assertFalse(viewModel.uiState.value.showLogoutConfirmation)
    }

    @Test
    fun profileViewModel_hikingStats_calculatesFromCompletedBookings() = runTest {
        val testUid = "user_completed_stats_${System.currentTimeMillis()}"
        val initialProfile = UserProfile(uid = testUid, fullName = "Completed Hiker")
        AuthRepository.demoProfiles[testUid] = initialProfile

        BookingRepository.demoBookings.clear()
        BookingRepository.demoBookings.addAll(
            listOf(
                Booking(
                    id = "c1",
                    userId = testUid,
                    mountainId = "merbabu",
                    mountainName = "Gunung Merbabu",
                    bookingStatus = "completed",
                    ticketQuantity = 1
                ),
                Booking(
                    id = "c2",
                    userId = testUid,
                    mountainId = "merbabu",
                    mountainName = "Gunung Merbabu",
                    bookingStatus = "completed",
                    ticketQuantity = 1
                ),
                Booking(
                    id = "c3",
                    userId = testUid,
                    mountainId = "merbabu",
                    mountainName = "Gunung Merbabu",
                    bookingStatus = "completed",
                    ticketQuantity = 1
                ),
                Booking(
                    id = "c4",
                    userId = testUid,
                    mountainId = "prau",
                    mountainName = "Gunung Prau",
                    bookingStatus = "cancelled",
                    ticketQuantity = 1
                )
            )
        )

        val authRepo = AuthRepository()
        val bookingRepo = BookingRepository()
        val viewModel = ProfileViewModel(authRepo, bookingRepo)

        viewModel.loadProfile(testUid)

        val stats = viewModel.uiState.value.hikingStats
        assertEquals(3, stats.totalHikes)
        assertEquals(3, stats.totalTickets)
        assertEquals(1, stats.totalMountains)
    }

    @Test
    fun profileViewModel_openRosterManagement_updatesShowRosterSheetToTrue() = runTest {
        val testUid = "user_test_roster_${System.currentTimeMillis()}"
        val initialProfile = UserProfile(
            uid = testUid,
            fullName = "Fairuz Leader",
            email = "fairuz@gosummit.id",
            phoneNumber = "081234567890"
        )
        AuthRepository.demoProfiles[testUid] = initialProfile

        val authRepo = AuthRepository()
        val viewModel = ProfileViewModel(authRepo)
        viewModel.loadProfile(testUid)

        assertFalse(viewModel.uiState.value.showRosterSheet)

        viewModel.openRosterManagement()

        val stateAfterOpen = viewModel.uiState.value
        assertTrue("showRosterSheet must be true after openRosterManagement()", stateAfterOpen.showRosterSheet)
        assertEquals("Must initialize 5 hiker slots", 5, stateAfterOpen.rosterHikers.size)
        assertTrue("First slot must be leader", stateAfterOpen.rosterHikers[0].isLeader)
        assertEquals("Fairuz Leader", stateAfterOpen.rosterHikers[0].name)

        // Test updating member
        val updatedMember = stateAfterOpen.rosterHikers[1].copy(
            name = "Budi Santoso",
            idNumber = "3301234567890123",
            phone = "081298765432"
        )
        viewModel.updateRosterMember(1, updatedMember)

        val stateAfterUpdate = viewModel.uiState.value
        assertEquals("Budi Santoso", stateAfterUpdate.rosterHikers[1].name)
        assertEquals("3301234567890123", stateAfterUpdate.rosterHikers[1].idNumber)

        // Test closing dialog
        viewModel.closeRosterManagement()
        assertFalse("showRosterSheet must be false after closeRosterManagement()", viewModel.uiState.value.showRosterSheet)
    }

    @Test
    fun profileViewModel_openAndCloseSecurityDialog_updatesStateCorrectly() = runTest {
        val viewModel = ProfileViewModel(AuthRepository())
        assertFalse(viewModel.uiState.value.showSecurityDialog)

        viewModel.openSecurityDialog()
        val stateOpen = viewModel.uiState.value
        assertTrue(stateOpen.showSecurityDialog)
        assertEquals("", stateOpen.currentPassword)
        assertEquals("", stateOpen.newPassword)
        assertEquals("", stateOpen.confirmNewPassword)
        assertNull(stateOpen.currentPasswordError)

        viewModel.closeSecurityDialog()
        assertFalse(viewModel.uiState.value.showSecurityDialog)
    }

    @Test
    fun profileViewModel_togglePasswordVisibility_updatesStateCorrectly() = runTest {
        val viewModel = ProfileViewModel(AuthRepository())
        assertFalse(viewModel.uiState.value.isCurrentPasswordVisible)
        assertFalse(viewModel.uiState.value.isNewPasswordVisible)
        assertFalse(viewModel.uiState.value.isConfirmPasswordVisible)

        viewModel.toggleCurrentPasswordVisibility()
        assertTrue(viewModel.uiState.value.isCurrentPasswordVisible)

        viewModel.toggleNewPasswordVisibility()
        assertTrue(viewModel.uiState.value.isNewPasswordVisible)

        viewModel.toggleConfirmPasswordVisibility()
        assertTrue(viewModel.uiState.value.isConfirmPasswordVisible)
    }

    @Test
    fun profileViewModel_changePassword_validatesEmptyFields() = runTest {
        val viewModel = ProfileViewModel(AuthRepository())
        viewModel.openSecurityDialog()

        // 1. Current password empty
        viewModel.changePassword()
        assertNotNull("Current password must not be empty", viewModel.uiState.value.currentPasswordError)

        // 2. New password too short (< 6 characters)
        viewModel.onCurrentPasswordChange("old_secret_123")
        viewModel.onNewPasswordChange("12345")
        viewModel.onConfirmNewPasswordChange("12345")
        viewModel.changePassword()
        assertNotNull("New password must be at least 6 chars", viewModel.uiState.value.newPasswordError)

        // 3. New password same as current password
        viewModel.onNewPasswordChange("old_secret_123")
        viewModel.onConfirmNewPasswordChange("old_secret_123")
        viewModel.changePassword()
        assertNotNull("New password must not match current password", viewModel.uiState.value.newPasswordError)

        // 4. Confirm password does not match
        viewModel.onNewPasswordChange("new_secret_456")
        viewModel.onConfirmNewPasswordChange("different_pass_789")
        viewModel.changePassword()
        assertNotNull("Confirm password must match new password", viewModel.uiState.value.confirmPasswordError)
    }

    @Test
    fun profileViewModel_changePassword_success_updatesPasswordAndClosesDialog() = runTest {
        val viewModel = ProfileViewModel(AuthRepository())
        viewModel.openSecurityDialog()

        viewModel.onCurrentPasswordChange("old_valid_pass")
        viewModel.onNewPasswordChange("new_secure_pass_789")
        viewModel.onConfirmNewPasswordChange("new_secure_pass_789")

        viewModel.changePassword()

        val state = viewModel.uiState.value
        assertFalse("Security dialog should be closed on success", state.showSecurityDialog)
        assertFalse("isChangingPassword should be false", state.isChangingPassword)
        assertEquals("Kata sandi berhasil diperbarui!", state.successMessage)
        assertEquals("", state.currentPassword)
        assertEquals("", state.newPassword)
        assertEquals("", state.confirmNewPassword)
    }

    @Test
    fun profileViewModel_changePassword_wrongCurrentPassword_showsError() = runTest {
        val viewModel = ProfileViewModel(AuthRepository())
        viewModel.openSecurityDialog()

        viewModel.onCurrentPasswordChange("wrong_password")
        viewModel.onNewPasswordChange("new_secure_pass_789")
        viewModel.onConfirmNewPasswordChange("new_secure_pass_789")

        viewModel.changePassword()

        val state = viewModel.uiState.value
        assertTrue("Security dialog should remain open on error", state.showSecurityDialog)
        assertFalse("isChangingPassword should be false", state.isChangingPassword)
        assertNotNull("Should set currentPasswordError when current password is wrong", state.currentPasswordError)
        assertTrue(state.currentPasswordError!!.contains("saat ini"))
    }

    @Test
    fun profileViewModel_sendForgotPasswordEmail_success_showsSentDialog() = runTest {
        val testUid = "user_test_reset_${System.currentTimeMillis()}"
        val initialProfile = UserProfile(
            uid = testUid,
            fullName = "Fairuz Account",
            email = "fairuzeazy@gmail.com"
        )
        AuthRepository.demoProfiles[testUid] = initialProfile

        val viewModel = ProfileViewModel(AuthRepository())
        viewModel.loadProfile(testUid)

        viewModel.sendForgotPasswordEmail()

        val state = viewModel.uiState.value
        assertTrue("Should show sent dialog", state.showForgotPasswordSentDialog)
        assertEquals("fairuzeazy@gmail.com", state.forgotPasswordSentEmail)

        viewModel.dismissForgotPasswordSentDialog()
        assertFalse("Sent dialog should be dismissed", viewModel.uiState.value.showForgotPasswordSentDialog)
    }

    @Test
    fun profileViewModel_highestPeak_countsOnlyCompletedHikesAndIgnoresConfirmed() = runTest {
        val testUid = "user_highest_peak_${System.currentTimeMillis()}"
        AuthRepository.demoProfiles[testUid] = UserProfile(uid = testUid, fullName = "Summit Seeker")

        BookingRepository.demoBookings.clear()
        BookingRepository.demoBookings.addAll(
            listOf(
                Booking(
                    id = "b_confirmed_rinjani",
                    userId = testUid,
                    mountainId = "rinjani",
                    mountainName = "Gunung Rinjani",
                    climbingDate = "2026-12-20",
                    bookingStatus = "confirmed",
                    ticketQuantity = 2
                ),
                Booking(
                    id = "b_pending_semeru",
                    userId = testUid,
                    mountainId = "semeru",
                    mountainName = "Gunung Semeru",
                    climbingDate = "2026-12-28",
                    bookingStatus = "pending_payment",
                    ticketQuantity = 1
                ),
                Booking(
                    id = "b_completed_prau",
                    userId = testUid,
                    mountainId = "prau",
                    mountainName = "Gunung Prau",
                    climbingDate = "2026-08-10",
                    bookingStatus = "completed",
                    completedAt = 1786320000000L,
                    ticketQuantity = 3
                ),
                Booking(
                    id = "b_completed_sumbing",
                    userId = testUid,
                    mountainId = "sumbing",
                    mountainName = "Gunung Sumbing",
                    climbingDate = "2026-09-14",
                    bookingStatus = "completed",
                    completedAt = 1789344000000L,
                    ticketQuantity = 2
                )
            )
        )

        val viewModel = ProfileViewModel(AuthRepository(), BookingRepository())
        viewModel.loadProfile(testUid)

        val state = viewModel.uiState.value
        assertEquals(3371, state.hikingStats.highestElevationMeters)
        assertEquals("Gunung Sumbing", state.hikingStats.highestMountainName)
        assertEquals(2, state.hikingStats.completedHikesCount)

        val completedItems = state.climbingTimeline.filter { it.status == "completed" }
        assertEquals(2, completedItems.size)
        // Newest completed climb first (2026-09-14 Sumbing before 2026-08-10 Prau)
        assertEquals("Gunung Sumbing", completedItems[0].mountainName)
        assertTrue(completedItems[0].isHighestCompleted)
        assertEquals("Gunung Prau", completedItems[1].mountainName)
        assertFalse(completedItems[1].isHighestCompleted)

        val upcomingItems = state.climbingTimeline.filter { it.status == "confirmed" }
        assertEquals(1, upcomingItems.size)
        assertEquals("Gunung Rinjani", upcomingItems[0].mountainName)
        assertFalse(upcomingItems[0].isHighestCompleted)
    }

    @Test
    fun profileViewModel_highestPeak_zeroWhenNoCompletedHikesYet() = runTest {
        val testUid = "user_no_completed_${System.currentTimeMillis()}"
        AuthRepository.demoProfiles[testUid] = UserProfile(uid = testUid, fullName = "Active Only Hiker")

        BookingRepository.demoBookings.clear()
        BookingRepository.demoBookings.addAll(
            listOf(
                Booking(
                    id = "b_active_rinjani",
                    userId = testUid,
                    mountainId = "rinjani",
                    mountainName = "Gunung Rinjani",
                    climbingDate = "2026-11-14",
                    bookingStatus = "confirmed",
                    ticketQuantity = 1
                )
            )
        )

        val viewModel = ProfileViewModel(AuthRepository(), BookingRepository())
        viewModel.loadProfile(testUid)

        val stats = viewModel.uiState.value.hikingStats
        assertEquals(0, stats.highestElevationMeters)
        assertEquals("", stats.highestMountainName)
        assertEquals(0, stats.completedHikesCount)
        assertEquals(1, viewModel.uiState.value.climbingTimeline.size)
        assertFalse(viewModel.uiState.value.climbingTimeline[0].isHighestCompleted)
    }

    @Test
    fun profileViewModel_openAndCloseClimbingTimeline_updatesDialogState() = runTest {
        val viewModel = ProfileViewModel(AuthRepository(), BookingRepository())
        assertFalse(viewModel.uiState.value.showTimelineDialog)

        viewModel.openClimbingTimeline()
        assertTrue(viewModel.uiState.value.showTimelineDialog)

        viewModel.closeClimbingTimeline()
        assertFalse(viewModel.uiState.value.showTimelineDialog)
    }

    @Test
    fun formatElevationMetersLabel_formatsWithIndonesianGrouping() {
        assertEquals("", formatElevationMetersLabel(0))
        assertEquals("", formatElevationMetersLabel(-100))
        assertEquals("3.371 mdpl", formatElevationMetersLabel(3371))
        assertEquals("3.726 mdpl", formatElevationMetersLabel(3726))
    }

    @Test
    fun profileViewModel_hikingStats_derivesProvinceBadgeAndResetsOnNewUser() = runTest {
        val oldUid = "user_old_${System.currentTimeMillis()}"
        val newUid = "user_new_zero_${System.currentTimeMillis() + 1}"
        AuthRepository.demoProfiles[oldUid] = UserProfile(uid = oldUid, fullName = "Old Hiker")
        AuthRepository.demoProfiles[newUid] = UserProfile(uid = newUid, fullName = "Brand New Hiker")

        BookingRepository.demoBookings.clear()
        BookingRepository.demoBookings.add(
            Booking(
                id = "b_merbabu",
                userId = oldUid,
                mountainId = "merbabu",
                mountainName = "Gunung Merbabu",
                bookingStatus = "confirmed",
                ticketQuantity = 2
            )
        )

        val viewModel = ProfileViewModel(AuthRepository(), BookingRepository())
        viewModel.loadProfile(oldUid)
        assertEquals(1, viewModel.uiState.value.hikingStats.totalHikes)
        assertEquals("Jateng", viewModel.uiState.value.hikingStats.primaryProvinceBadge)

        BookingRepository.demoBookings.add(
            Booking(
                id = "b_rinjani",
                userId = oldUid,
                mountainId = "rinjani",
                mountainName = "Gunung Rinjani",
                bookingStatus = "completed",
                ticketQuantity = 1
            )
        )
        viewModel.loadHikingStats(oldUid, forceRefresh = true)
        assertEquals("2 Prov", viewModel.uiState.value.hikingStats.primaryProvinceBadge)

        // Switching to a freshly registered user with zero bookings must reset all stats to zero
        viewModel.loadProfile(newUid)
        val newStats = viewModel.uiState.value.hikingStats
        assertEquals(0, newStats.totalHikes)
        assertEquals(0, newStats.totalTickets)
        assertEquals(0, newStats.totalMountains)
        assertEquals("", newStats.primaryProvinceBadge)
    }

    @Test
    fun profileViewModel_bannerSelectionAndUpload_updatesBannerUrl() = runTest {
        val testUid = "user_test_banner_${System.currentTimeMillis()}"
        AuthRepository.demoProfiles[testUid] = UserProfile(
            uid = testUid,
            fullName = "Banner Hiker",
            bannerUrl = ""
        )

        val viewModel = ProfileViewModel(AuthRepository())
        viewModel.loadProfile(testUid)

        viewModel.startEditing()
        val dummyBannerBytes = byteArrayOf(10, 20, 30, 40, 50)
        viewModel.onBannerSelected(null, dummyBannerBytes)

        assertFalse(viewModel.uiState.value.removeCustomBanner)
        assertNotNull(viewModel.uiState.value.selectedBannerBytes)

        viewModel.saveProfile()

        val state = viewModel.uiState.value
        assertFalse(state.isEditing)
        assertFalse(state.isUploadingBanner)
        assertNull(state.selectedBannerBytes)
        assertTrue(
            "Banner URL should be populated after upload",
            state.userProfile?.bannerUrl?.contains("banners/$testUid") == true
        )
    }

    @Test
    fun profileViewModel_resetBanner_clearsCustomBannerUrlOnSave() = runTest {
        val testUid = "user_test_banner_reset_${System.currentTimeMillis()}"
        AuthRepository.demoProfiles[testUid] = UserProfile(
            uid = testUid,
            fullName = "Banner Reset Hiker",
            bannerUrl = "https://images.gosummit.id/banners/custom.jpg"
        )

        val viewModel = ProfileViewModel(AuthRepository())
        viewModel.loadProfile(testUid)

        viewModel.startEditing()
        viewModel.markBannerForReset()
        assertTrue(viewModel.uiState.value.removeCustomBanner)

        viewModel.saveProfile()

        val state = viewModel.uiState.value
        assertFalse(state.isEditing)
        assertFalse(state.removeCustomBanner)
        assertEquals("", state.userProfile?.bannerUrl)
        assertEquals("Banner Reset Hiker", state.userProfile?.fullName)
    }

    @Test
    fun profileViewModel_clearPendingBannerChanges_revertsUnsavedDraft() = runTest {
        val testUid = "user_test_banner_draft_${System.currentTimeMillis()}"
        val savedBanner = "https://images.gosummit.id/banners/existing.jpg"
        AuthRepository.demoProfiles[testUid] = UserProfile(
            uid = testUid,
            fullName = "Draft Banner Hiker",
            bannerUrl = savedBanner
        )

        val viewModel = ProfileViewModel(AuthRepository())
        viewModel.loadProfile(testUid)

        viewModel.startEditing()
        viewModel.markBannerForReset()
        assertTrue(viewModel.uiState.value.removeCustomBanner)

        viewModel.clearPendingBannerChanges()
        assertFalse(viewModel.uiState.value.removeCustomBanner)
        assertNull(viewModel.uiState.value.selectedBannerBytes)

        viewModel.saveProfile()
        assertEquals(savedBanner, viewModel.uiState.value.userProfile?.bannerUrl)
    }

}
