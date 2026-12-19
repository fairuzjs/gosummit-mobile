package com.example.gosummit

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.gosummit.core.navigation.AdminRouteGuard
import com.example.gosummit.core.navigation.BannedAccountLockoutOverlay
import com.example.gosummit.data.repository.AdminRepository
import com.example.gosummit.data.repository.AuthRepository
import com.example.gosummit.data.repository.BookingRepository
import com.example.gosummit.data.repository.PaymentRepository
import com.example.gosummit.data.repository.ReviewRepository
import com.example.gosummit.domain.model.AdminAuditLog
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.Schedule
import com.example.gosummit.domain.model.Ticket
import com.example.gosummit.domain.model.UserProfile
import com.example.gosummit.domain.model.adminToday
import com.example.gosummit.feature.admin.ui.AdminBookingListScreen
import com.example.gosummit.feature.admin.ui.AdminMountainListScreen
import com.example.gosummit.feature.admin.ui.AdminScheduleListScreen
import com.example.gosummit.feature.admin.ui.AdminUserDetailScreen
import com.example.gosummit.feature.admin.ui.AdminUserListScreen
import com.example.gosummit.feature.admin.viewmodel.AdminBookingViewModel
import com.example.gosummit.feature.admin.viewmodel.AdminMountainViewModel
import com.example.gosummit.feature.admin.viewmodel.AdminScheduleViewModel
import com.example.gosummit.feature.admin.viewmodel.AdminUserViewModel
import com.example.gosummit.ui.theme.GoSummitTheme
import com.google.firebase.FirebaseApp
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AdminManagementUiTest {

    @get:Rule
    val compose = createComposeRule()

    private val adminProfile = UserProfile(
        uid = "admin_ui_1",
        fullName = "Admin Utama",
        email = "admin@gosummit.id",
        role = "admin",
        accountStatus = "active",
        createdAt = 1_700_000_000_000L
    )

    private val regularUser = UserProfile(
        uid = "user_ui_budi",
        fullName = "Budi Pendaki",
        email = "budi@gosummit.id",
        phoneNumber = "081234567890",
        role = "user",
        accountStatus = "active",
        createdAt = 1_700_000_100_000L
    )

    private val bannedUser = UserProfile(
        uid = "user_ui_andi",
        fullName = "Andi Terbanned",
        email = "andi@gosummit.id",
        phoneNumber = "081299988877",
        role = "user",
        accountStatus = "banned",
        isBanned = true,
        banReason = "Spam booking berulang",
        createdAt = 1_700_000_050_000L
    )

    private lateinit var authRepo: AuthRepository
    private lateinit var adminRepo: AdminRepository

    @Before
    fun setUp() {
        FirebaseApp.getApps(ApplicationProvider.getApplicationContext()).forEach { it.delete() }
        resetStores()
        authRepo = AuthRepository()
        adminRepo = AdminRepository(authRepository = authRepo, forceOfflineMode = true)
        signInAsDemo(adminProfile)
    }

    @After
    fun tearDown() {
        resetStores()
        FirebaseApp.initializeApp(ApplicationProvider.getApplicationContext())
    }

    private fun resetStores() {
        AuthRepository().logout()
        synchronized(AuthRepository.demoProfiles) {
            AuthRepository.demoProfiles.clear()
        }
        AuthRepository.notifyDemoProfileChanged()
        synchronized(BookingRepository.demoBookings) {
            BookingRepository.demoBookings.clear()
        }
        synchronized(PaymentRepository.demoTickets) {
            PaymentRepository.demoTickets.clear()
        }
        synchronized(ReviewRepository.localSubmittedReviews) {
            ReviewRepository.localSubmittedReviews.clear()
        }
        AdminRepository.clearInMemoryStores()
    }

    private fun seedUsers(vararg profiles: UserProfile) {
        profiles.forEach { AuthRepository.notifyDemoProfileChanged(it) }
    }

    private fun signInAsDemo(profile: UserProfile) {
        AuthRepository.notifyDemoProfileChanged(profile)
        AuthRepository.activeDemoUserId = profile.uid
        AuthRepository.activeDemoEmail = profile.email
    }

    private fun verticalLazyColumn() =
        compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))

    private fun waitForTextToDisappear(text: String, substring: Boolean = false) {
        compose.waitUntil(4_000) {
            compose.onAllNodesWithText(text, substring = substring)
                .fetchSemanticsNodes()
                .isEmpty()
        }
    }

    @Test
    fun adminUserList_searchFilterAndAuditLogWorkProperly() {
        seedUsers(adminProfile, regularUser, bannedUser)
        AdminRepository.demoAuditLogs.add(
            AdminAuditLog(
                id = "audit_ui_1",
                actorUid = adminProfile.uid,
                actorEmail = adminProfile.email,
                actorName = adminProfile.fullName,
                action = "BAN_USER",
                targetType = "user",
                targetId = bannedUser.uid,
                targetLabel = bannedUser.fullName,
                reason = "Spam booking berulang",
                createdAt = System.currentTimeMillis()
            )
        )
        AdminRepository.bumpAuditRevision()

        val viewModel = AdminUserViewModel(adminRepo, authRepo)
        var clickedUserId = ""

        compose.setContent {
            GoSummitTheme(darkTheme = false) {
                AdminUserListScreen(
                    onNavigateBack = {},
                    onNavigateToUserDetail = { clickedUserId = it },
                    viewModel = viewModel
                )
            }
        }

        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Budi Pendaki").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Andi Terbanned").assertIsDisplayed()
        compose.onNodeWithText("Alasan ban: Spam booking berulang").assertIsDisplayed()

        // Search narrows list to matching user
        compose.onNode(hasSetTextAction()).performTextInput("Budi")
        compose.waitForIdle()
        compose.onNodeWithText("Budi Pendaki").assertIsDisplayed()
        compose.onNodeWithText("Andi Terbanned").assertDoesNotExist()

        // Clear search restores all
        compose.onNodeWithContentDescription("Hapus").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Andi Terbanned").assertIsDisplayed()

        // Filter tab "Dibanned (1)" shows only banned user
        compose.onNodeWithText("Dibanned (1)").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Andi Terbanned").assertIsDisplayed()
        compose.onNodeWithText("Budi Pendaki").assertDoesNotExist()

        // Switch back to all and navigate to user detail
        compose.onNodeWithText("Semua (3)").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Budi Pendaki").performClick()
        compose.runOnIdle { assertEquals(regularUser.uid, clickedUserId) }

        // Open Audit Log bottom sheet from top bar
        compose.onNodeWithContentDescription("Audit log admin").performClick()
        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Audit Log Administrator").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Ban Pengguna").assertIsDisplayed()
        compose.onNodeWithText("Alasan: Spam booking berulang").assertIsDisplayed()
        compose.onNodeWithText("Tutup").performClick()
    }

    @Test
    fun adminUserDetail_historyBanAndUnbanUpdateStatusAndShowNotification() {
        seedUsers(adminProfile, regularUser)
        BookingRepository.demoBookings.add(
            Booking(
                id = "bkg_hist_01",
                userId = regularUser.uid,
                mountainId = "semeru",
                mountainName = "Gunung Semeru",
                climbingDate = "20 Desember 2027",
                hikerName = regularUser.fullName,
                hikerIdNumber = "3507010101010001",
                hikerPhone = regularUser.phoneNumber,
                hikerEmail = regularUser.email,
                emergencyContactName = "Siti",
                emergencyContactPhone = "081999888777",
                ticketQuantity = 2,
                totalAmount = 120_000.0,
                bookingStatus = "confirmed",
                createdAt = System.currentTimeMillis()
            )
        )
        AdminRepository.bumpBookingsRevision()

        val viewModel = AdminUserViewModel(adminRepo, authRepo)

        compose.setContent {
            GoSummitTheme(darkTheme = false) {
                AdminUserDetailScreen(
                    userId = regularUser.uid,
                    onNavigateBack = {},
                    viewModel = viewModel
                )
            }
        }

        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Budi Pendaki").fetchSemanticsNodes().isNotEmpty()
        }

        // Scroll to booking history item and open detail sheet
        verticalLazyColumn().performScrollToIndex(4)
        compose.waitForIdle()
        compose.onNodeWithText("Gunung Semeru").assertIsDisplayed().performClick()

        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Detail Booking Pengguna").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Data Rombongan & Darurat").assertIsDisplayed()
        compose.onNodeWithText("Siti · 081999888777").assertIsDisplayed()
        compose.onNodeWithText("Tutup").performClick()
        compose.waitForIdle()

        // Scroll back to moderation actions card and test Ban
        verticalLazyColumn().performScrollToIndex(1)
        compose.waitForIdle()
        compose.onNodeWithText("Ban Akun").performClick()
        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Ban Akun Pengguna?").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Ya, Ban Akun").performClick()

        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("berhasil dibanned", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        waitForTextToDisappear("Ban Akun Pengguna?")
        compose.onNodeWithText("Dibanned").assertIsDisplayed()
        compose.onNodeWithText("Cabut Ban").assertIsDisplayed()
        compose.runOnIdle {
            assertTrue(AuthRepository.demoProfiles[regularUser.uid]?.isAccountBanned == true)
        }

        // Dismiss the first floating notification so the next notification displays immediately
        compose.onAllNodesWithContentDescription("Tutup notifikasi")
            .fetchSemanticsNodes()
            .takeIf { it.isNotEmpty() }
            ?.let {
                compose.onNodeWithContentDescription("Tutup notifikasi").performClick()
                waitForTextToDisappear("berhasil dibanned", substring = true)
            }

        // Unban user back to active
        compose.onNodeWithText("Cabut Ban").performClick()
        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Cabut Ban Akun?").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Ya, Pulihkan Akun").performClick()
        waitForTextToDisappear("Cabut Ban Akun?")

        compose.waitUntil(4_000) {
            compose.onAllNodesWithText("berhasil dicabut", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Ban Akun").assertIsDisplayed()
        compose.runOnIdle {
            assertTrue(AuthRepository.demoProfiles[regularUser.uid]?.isAccountActive == true)
        }
    }

    @Test
    fun adminUserDetail_safeDeleteRequiresActiveConfirmationAndRollsBackQuota() {
        seedUsers(adminProfile, regularUser)
        val sched = Schedule(
            id = "sched_user_del_ui",
            mountainId = "rinjani",
            startDate = "20 Desember 2027",
            capacity = 10,
            reservedCount = 0,
            confirmedCount = 2,
            status = "open"
        )
        AdminRepository.demoSchedules.add(sched)
        val activeBooking = Booking(
            id = "bkg_u_conf_ui",
            userId = regularUser.uid,
            mountainId = "rinjani",
            scheduleId = sched.id,
            mountainName = "Gunung Rinjani",
            hikerName = regularUser.fullName,
            ticketQuantity = 2,
            bookingStatus = "confirmed",
            createdAt = System.currentTimeMillis()
        )
        val historyBooking = Booking(
            id = "bkg_u_done_ui",
            userId = regularUser.uid,
            mountainId = "rinjani",
            scheduleId = sched.id,
            mountainName = "Gunung Rinjani",
            hikerName = regularUser.fullName,
            ticketQuantity = 1,
            bookingStatus = "completed",
            createdAt = System.currentTimeMillis() - 10_000L
        )
        BookingRepository.demoBookings.addAll(listOf(activeBooking, historyBooking))
        PaymentRepository.demoTickets.add(
            Ticket(
                id = "tkt_${activeBooking.id}",
                bookingId = activeBooking.id,
                userId = regularUser.uid,
                ticketStatus = "valid"
            )
        )
        AdminRepository.bumpSchedulesRevision()
        AdminRepository.bumpBookingsRevision()

        val viewModel = AdminUserViewModel(adminRepo, authRepo)

        compose.setContent {
            GoSummitTheme(darkTheme = false) {
                AdminUserDetailScreen(
                    userId = regularUser.uid,
                    onNavigateBack = {},
                    viewModel = viewModel
                )
            }
        }

        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Hapus Akun").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Hapus Akun").performClick()

        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Dampak Penghapusan Akun").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Hapus Akun Secara Aman?").assertIsDisplayed()

        // Must block confirmation until explicit checkbox for active booking cancellation is checked
        compose.onNodeWithText("Ya, Hapus Akun Aman").assertIsNotEnabled()
        compose.onNodeWithText("Saya menyetujui pembatalan", substring = true).performClick()
        compose.onNodeWithText("Ya, Hapus Akun Aman").assertIsEnabled().performClick()

        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("berhasil dihapus dengan aman", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Dihapus").assertIsDisplayed()
        compose.runOnIdle {
            val updatedSched = AdminRepository.demoSchedules.first { it.id == sched.id }
            assertEquals(0, updatedSched.confirmedCount)
            assertEquals("cancelled", BookingRepository.demoBookings.first { it.id == activeBooking.id }.bookingStatus)
            assertEquals("completed", BookingRepository.demoBookings.first { it.id == historyBooking.id }.bookingStatus)
            assertEquals("cancelled", PaymentRepository.demoTickets.first { it.bookingId == activeBooking.id }.ticketStatus)
        }
    }

    @Test
    fun adminUserDetail_selfAccountDisplaysProtectionAndHidesDestructiveActions() {
        seedUsers(adminProfile)
        val viewModel = AdminUserViewModel(adminRepo, authRepo)

        compose.setContent {
            GoSummitTheme(darkTheme = false) {
                AdminUserDetailScreen(
                    userId = adminProfile.uid,
                    onNavigateBack = {},
                    viewModel = viewModel
                )
            }
        }

        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Proteksi Akun Sendiri").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Admin (Anda)").assertIsDisplayed()
        compose.onNodeWithText("Ban Akun").assertDoesNotExist()
        compose.onNodeWithText("Hapus Akun").assertDoesNotExist()
    }

    @Test
    fun adminBookingList_selectiveDeletionRemovesOnlySelectedAndReleasesQuota() {
        seedUsers(adminProfile, regularUser)
        val now = System.currentTimeMillis()
        val sched = Schedule(
            id = "sched_b_sel_ui",
            mountainId = "semeru",
            startDate = "20 Desember 2027",
            capacity = 5,
            reservedCount = 2,
            confirmedCount = 3,
            status = "full"
        )
        AdminRepository.demoSchedules.add(sched)

        val b1 = Booking(
            id = "bkg_sel_1001",
            userId = regularUser.uid,
            mountainId = "semeru",
            mountainName = "Gunung Semeru",
            scheduleId = sched.id,
            hikerName = "Pendaki Terpilih Satu",
            ticketQuantity = 2,
            totalAmount = 100_000.0,
            bookingStatus = "pending_payment",
            paymentDeadline = now + 3_600_000L,
            createdAt = now
        )
        val b2 = Booking(
            id = "bkg_sel_1002",
            userId = regularUser.uid,
            mountainId = "semeru",
            mountainName = "Gunung Semeru",
            scheduleId = sched.id,
            hikerName = "Pendaki Terpilih Dua",
            ticketQuantity = 2,
            totalAmount = 100_000.0,
            bookingStatus = "confirmed",
            createdAt = now - 10_000L
        )
        val b3Keep = Booking(
            id = "bkg_keep_1003",
            userId = regularUser.uid,
            mountainId = "semeru",
            mountainName = "Gunung Semeru",
            scheduleId = sched.id,
            hikerName = "Pendaki Tetap Ada",
            ticketQuantity = 1,
            totalAmount = 50_000.0,
            bookingStatus = "confirmed",
            createdAt = now - 20_000L
        )
        BookingRepository.demoBookings.addAll(listOf(b1, b2, b3Keep))
        AdminRepository.bumpSchedulesRevision()
        AdminRepository.bumpBookingsRevision()

        val viewModel = AdminBookingViewModel(adminRepository = adminRepo)

        compose.setContent {
            GoSummitTheme(darkTheme = false) {
                AdminBookingListScreen(
                    onNavigateBack = {},
                    viewModel = viewModel
                )
            }
        }

        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Pendaki Terpilih Satu").fetchSemanticsNodes().isNotEmpty()
        }

        // Enter selective deletion mode
        compose.onNodeWithText("Pilih").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("0 booking dipilih").assertIsDisplayed()
        compose.onNodeWithText("Hapus Terpilih").assertIsNotEnabled()

        // Select b1 and b2, leave b3 unselected
        compose.onNodeWithText("Pendaki Terpilih Satu").performClick()
        verticalLazyColumn().performScrollToIndex(1)
        compose.waitForIdle()
        compose.onNodeWithText("Pendaki Terpilih Dua").performClick()

        compose.onNodeWithText("2 booking dipilih").assertIsDisplayed()
        compose.onNodeWithText("Hapus Terpilih").assertIsEnabled().performClick()

        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Hapus 2 Booking Terpilih?").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Ringkasan Dampak Penghapusan").assertIsDisplayed()
        compose.onNodeWithText("Ya, Hapus Booking").performClick()

        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("2 data booking terpilih berhasil dihapus.")
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Pendaki Terpilih Satu").assertDoesNotExist()
        compose.onNodeWithText("Pendaki Terpilih Dua").assertDoesNotExist()
        compose.onNodeWithText("Pendaki Tetap Ada").assertIsDisplayed()

        compose.runOnIdle {
            val updated = AdminRepository.demoSchedules.first { it.id == sched.id }
            assertEquals(0, updated.reservedCount)
            assertEquals(1, updated.confirmedCount)
            assertEquals("open", updated.status)
        }
    }

    @Test
    fun adminMountainList_selectiveDeletionRespectsActiveBlockers() {
        seedUsers(adminProfile, regularUser)
        val now = System.currentTimeMillis()
        val mtBlocked = Mountain(
            id = "mt_blk_ui",
            name = "Gunung Rinjani",
            province = "Nusa Tenggara Barat",
            elevationMeters = 3726,
            status = "active",
            createdAt = now
        )
        val mtClean = Mountain(
            id = "mt_cln_ui",
            name = "Gunung Prau",
            province = "Jawa Tengah",
            elevationMeters = 2565,
            status = "active",
            createdAt = now - 10_000L
        )
        AdminRepository.demoMountains.addAll(listOf(mtBlocked, mtClean))
        BookingRepository.demoBookings.addAll(
            listOf(
                Booking(
                    id = "bkg_rinjani_blk",
                    userId = regularUser.uid,
                    mountainId = mtBlocked.id,
                    mountainName = mtBlocked.name,
                    bookingStatus = "pending_payment",
                    paymentDeadline = now + 3_600_000L
                ),
                Booking(
                    id = "bkg_prau_done",
                    userId = regularUser.uid,
                    mountainId = mtClean.id,
                    mountainName = mtClean.name,
                    bookingStatus = "completed"
                )
            )
        )
        AdminRepository.bumpMountainsRevision()
        AdminRepository.bumpBookingsRevision()

        val viewModel = AdminMountainViewModel(adminRepository = adminRepo)

        compose.setContent {
            GoSummitTheme(darkTheme = false) {
                AdminMountainListScreen(
                    onNavigateBack = {},
                    onNavigateToAddMountain = {},
                    onNavigateToEditMountain = {},
                    onNavigateToMountainSchedules = {},
                    viewModel = viewModel
                )
            }
        }

        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Gunung Rinjani").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Gunung Prau").assertIsDisplayed()

        // Blocked mountain (first card by createdAt desc) cannot be deleted
        compose.onAllNodesWithContentDescription("Hapus Gunung").onFirst().performClick()
        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Penghapusan Diblokir").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Tidak Dapat Dihapus").assertIsNotEnabled()
        compose.onNodeWithText("Tutup").performClick()
        waitForTextToDisappear("Penghapusan Diblokir")

        // Selective mode allows deleting clean mountain only
        compose.onNodeWithText("Pilih").performClick()
        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("0 gunung dipilih").fetchSemanticsNodes().isNotEmpty()
        }
        compose.waitForIdle()
        verticalLazyColumn().performScrollToIndex(4)
        compose.waitForIdle()
        compose.onNodeWithText("Gunung Prau", useUnmergedTree = true).performClick()
        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("1 gunung dipilih").fetchSemanticsNodes().isNotEmpty()
        }
        compose.waitForIdle()
        compose.onNodeWithText("1 gunung dipilih").assertIsDisplayed()
        compose.onNodeWithText("Hapus Terpilih").assertIsEnabled().performClick()

        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Analisis Dampak Penghapusan").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Ya, Hapus Data").assertIsEnabled().performClick()
        waitForTextToDisappear("Analisis Dampak Penghapusan")

        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("berhasil dihapus", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Gunung Prau").assertDoesNotExist()
        compose.onNodeWithText("Gunung Rinjani").assertIsDisplayed()
    }

    @Test
    fun adminScheduleList_filtersByMountainAndDateAndDeletesSelected() {
        seedUsers(adminProfile, regularUser)
        val today = adminToday()
        val futureDate = today.plusDays(14)

        val mtSumbing = Mountain(id = "sumbing", name = "Gunung Sumbing", status = "active")
        val mtRinjani = Mountain(id = "rinjani", name = "Gunung Rinjani", status = "active")
        AdminRepository.demoMountains.addAll(listOf(mtSumbing, mtRinjani))

        val schedTodayOccupied = Schedule(
            id = "sched_ui_occ",
            mountainId = mtSumbing.id,
            startDate = today.toString(),
            endDate = today.toString(),
            capacity = 30,
            reservedCount = 4,
            confirmedCount = 0,
            status = "open"
        )
        val schedFutureEmpty = Schedule(
            id = "sched_ui_emp",
            mountainId = mtRinjani.id,
            startDate = futureDate.toString(),
            endDate = futureDate.plusDays(1).toString(),
            capacity = 40,
            reservedCount = 0,
            confirmedCount = 0,
            status = "open"
        )
        AdminRepository.demoSchedules.addAll(listOf(schedTodayOccupied, schedFutureEmpty))
        AdminRepository.bumpMountainsRevision()
        AdminRepository.bumpSchedulesRevision()

        val viewModel = AdminScheduleViewModel(adminRepository = adminRepo)

        compose.setContent {
            GoSummitTheme(darkTheme = false) {
                AdminScheduleListScreen(
                    onNavigateBack = {},
                    onNavigateToAddSchedule = {},
                    onNavigateToEditSchedule = { _, _ -> },
                    viewModel = viewModel
                )
            }
        }

        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("4 / 30 terisi (13%)").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("0 / 40 terisi (0%)").assertIsDisplayed()

        // Filter by mountain
        compose.onAllNodesWithText("Gunung Rinjani").onFirst().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("0 / 40 terisi (0%)").assertIsDisplayed()
        compose.onNodeWithText("4 / 30 terisi (13%)").assertDoesNotExist()

        compose.onNodeWithText("Semua Gunung").performClick()
        compose.waitForIdle()

        // Filter by Today date preset
        compose.onNodeWithText("Hari Ini").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("4 / 30 terisi (13%)").assertIsDisplayed()
        compose.onNodeWithText("0 / 40 terisi (0%)").assertDoesNotExist()

        // Open DatePicker from "Pilih Tanggal" pill then cancel
        compose.onNode(
            hasAnyDescendant(hasText("Semua Tanggal")) and
                SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange)
        ).performScrollToIndex(4)
        compose.onNodeWithText("Pilih Tanggal").performClick()
        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Terapkan").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Batal").performClick()
        waitForTextToDisappear("Terapkan")
        compose.onNode(
            hasAnyDescendant(hasText("Pilih Tanggal")) and
                SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange)
        ).performScrollToIndex(0)
        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Semua Tanggal").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Semua Tanggal").performClick()
        compose.waitForIdle()

        // Occupied schedule cannot be deleted
        compose.onAllNodesWithText("Gunung Sumbing").onFirst().performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Hapus Jadwal").performClick()
        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Kuota Sedang Digunakan").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Tidak Dapat Dihapus").assertIsNotEnabled()
        compose.onNode(hasText("Tutup") and hasClickAction()).performClick()
        waitForTextToDisappear("Kuota Sedang Digunakan")

        // Empty schedule on Rinjani can be selectively deleted
        compose.onAllNodesWithText("Gunung Rinjani").onFirst().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Pilih").performClick()
        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("0 jadwal kuota dipilih").fetchSemanticsNodes().isNotEmpty()
        }
        compose.waitForIdle()
        compose.onNodeWithText("40 kuota tersisa", useUnmergedTree = true).performClick()
        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("1 jadwal kuota dipilih").fetchSemanticsNodes().isNotEmpty()
        }
        compose.waitForIdle()
        compose.onNodeWithText("1 jadwal kuota dipilih").assertIsDisplayed()
        compose.onNodeWithText("Hapus Terpilih").assertIsEnabled().performClick()

        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Ya, Hapus Jadwal").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Ya, Hapus Jadwal").performClick()
        waitForTextToDisappear("Ya, Hapus Jadwal")

        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("berhasil dihapus", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("0 / 40 terisi (0%)").assertDoesNotExist()
        compose.runOnIdle {
            assertTrue(AdminRepository.demoSchedules.first { it.id == schedFutureEmpty.id }.isDeleted)
            assertTrue(!AdminRepository.demoSchedules.first { it.id == schedTodayOccupied.id }.isDeleted)
        }
    }

    @Test
    fun adminRouteGuard_blocksUnauthorizedAndRevokesAccessWhenBannedInRealTime() {
        seedUsers(adminProfile, regularUser)
        var deniedCount = 0
        var sessionEpoch by mutableIntStateOf(0)

        AuthRepository().logout()

        compose.setContent {
            GoSummitTheme(darkTheme = false) {
                key(sessionEpoch) {
                    AdminRouteGuard(
                        authRepository = authRepo,
                        onDenied = { deniedCount++ }
                    ) {
                        Text("Panel Admin Terbuka")
                    }
                }
            }
        }

        // Unauthenticated caller denied
        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Akses Administrator Ditolak").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Panel Admin Terbuka").assertDoesNotExist()
        compose.onNodeWithText("Kembali").performClick()
        compose.runOnIdle { assertEquals(1, deniedCount) }

        // Regular non-admin caller denied
        compose.runOnIdle {
            signInAsDemo(regularUser)
            sessionEpoch++
        }
        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Akses Administrator Ditolak").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Panel Admin Terbuka").assertDoesNotExist()

        // Active admin caller allowed
        compose.runOnIdle {
            signInAsDemo(adminProfile)
            sessionEpoch++
        }
        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Panel Admin Terbuka").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Panel Admin Terbuka").assertIsDisplayed()

        // Banning active admin revokes route access in real time
        compose.runOnIdle {
            AuthRepository.notifyDemoProfileChanged(
                adminProfile.copy(accountStatus = "banned", isBanned = true, banReason = "Audit")
            )
        }
        compose.waitUntil(3_000) {
            compose.onAllNodesWithText("Akses Administrator Ditolak").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Panel Admin Terbuka").assertDoesNotExist()
    }

    @Test
    fun bannedAccountLockoutOverlay_displaysReasonAndTriggersCallbacks() {
        var refreshed = 0
        var loggedOut = 0

        compose.setContent {
            GoSummitTheme(darkTheme = false) {
                BannedAccountLockoutOverlay(
                    profile = bannedUser,
                    isRefreshing = false,
                    onRefreshStatus = { refreshed++ },
                    onLogout = { loggedOut++ }
                )
            }
        }

        compose.onNodeWithText("Akun Anda Dibanned").assertIsDisplayed()
        compose.onNodeWithText("Alasan Pembekuan").assertIsDisplayed()
        compose.onNodeWithText("Spam booking berulang").assertIsDisplayed()

        compose.onNodeWithText("Periksa Status Akun").performClick()
        compose.onNodeWithText("Keluar dari Akun").performClick()

        compose.runOnIdle {
            assertEquals(1, refreshed)
            assertEquals(1, loggedOut)
        }
    }
}

