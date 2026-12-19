package com.example.gosummit

import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.AdminRepository
import com.example.gosummit.data.repository.AuthRepository
import com.example.gosummit.data.repository.BookingRepository
import com.example.gosummit.data.repository.PaymentRepository
import com.example.gosummit.data.repository.ReviewRepository
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.CommunityReview
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.Payment
import com.example.gosummit.domain.model.Schedule
import com.example.gosummit.domain.model.Ticket
import com.example.gosummit.domain.model.UserProfile
import com.example.gosummit.domain.model.adminToday
import com.example.gosummit.feature.admin.viewmodel.AdminScheduleViewModel
import com.example.gosummit.feature.admin.viewmodel.AdminUserViewModel
import com.example.gosummit.feature.admin.viewmodel.ScheduleDateFilter
import java.time.DayOfWeek
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdminManagementSecurityTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val adminProfile = UserProfile(
        uid = "admin_uid_1",
        fullName = "Admin Utama",
        email = "admin@gosummit.id",
        role = "admin",
        accountStatus = "active"
    )
    private val regularUser = UserProfile(
        uid = "user_pendaki_1",
        fullName = "Budi Pendaki",
        email = "budi@gosummit.id",
        phoneNumber = "081234567890",
        role = "user",
        accountStatus = "active"
    )
    private val secondUser = UserProfile(
        uid = "user_pendaki_2",
        fullName = "Sari Nusantara",
        email = "sari@gosummit.id",
        role = "user",
        accountStatus = "active"
    )

    private lateinit var authRepo: AuthRepository
    private lateinit var adminRepo: AdminRepository
    private lateinit var bookingRepo: BookingRepository
    private lateinit var paymentRepo: PaymentRepository
    private lateinit var reviewRepo: ReviewRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        resetStores()
        authRepo = AuthRepository()
        adminRepo = AdminRepository(authRepository = authRepo, forceOfflineMode = true)
        bookingRepo = BookingRepository()
        paymentRepo = PaymentRepository()
        reviewRepo = ReviewRepository()
    }

    @After
    fun tearDown() {
        resetStores()
        Dispatchers.resetMain()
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

    private fun signInAsDemo(profile: UserProfile) {
        AuthRepository.notifyDemoProfileChanged(profile)
        AuthRepository.activeDemoUserId = profile.uid
        AuthRepository.activeDemoEmail = profile.email
    }

    private fun seedUsers(vararg profiles: UserProfile) {
        profiles.forEach { AuthRepository.notifyDemoProfileChanged(it) }
    }

    @Test
    fun unauthorizedOrBannedActors_areRejectedAcrossAdminReadsAndMutations() = runTest {
        seedUsers(adminProfile, regularUser)
        val mountain = Mountain(id = "mt_test", name = "Gunung Uji", status = "active")
        val schedule = Schedule(id = "sched_test", mountainId = "mt_test", startDate = "20 Desember 2027", capacity = 20)
        val booking = Booking(id = "bkg_test", userId = regularUser.uid, mountainId = mountain.id, scheduleId = schedule.id)
        AdminRepository.demoMountains.add(mountain)
        AdminRepository.demoSchedules.add(schedule)
        BookingRepository.demoBookings.add(booking)

        // 1. Unauthenticated caller
        AuthRepository().logout()
        val unauthUsers = adminRepo.getAllUsersAdmin().first { it !is Resource.Loading }
        assertTrue(unauthUsers is Resource.Error)

        // 2. Non-admin authenticated user
        signInAsDemo(regularUser)
        assertTrue(adminRepo.getAllUsersAdmin().first { it !is Resource.Loading } is Resource.Error)
        assertTrue(adminRepo.getAllBookingsAdmin().first { it !is Resource.Loading } is Resource.Error)
        assertTrue(adminRepo.getBookingsForUserAdmin(regularUser.uid).first { it !is Resource.Loading } is Resource.Error)
        assertTrue(adminRepo.getAdminAuditLogs().first { it !is Resource.Loading } is Resource.Error)
        assertTrue(adminRepo.deleteBookingsSelective(listOf(booking), "coba").first { it !is Resource.Loading } is Resource.Error)
        assertTrue(adminRepo.deleteMountain(mountain.id, "coba").first { it !is Resource.Loading } is Resource.Error)
        assertTrue(adminRepo.deleteSchedulesSelective(listOf(schedule), "coba").first { it !is Resource.Loading } is Resource.Error)
        assertTrue(adminRepo.banUser(adminProfile, "coba").first { it !is Resource.Loading } is Resource.Error)
        assertTrue(adminRepo.deleteUserSafely(adminProfile, true, "coba").first { it !is Resource.Loading } is Resource.Error)

        // 3. Banned admin cannot exercise admin privileges either
        val bannedAdmin = adminProfile.copy(accountStatus = "banned", isBanned = true, banReason = "Suspended")
        signInAsDemo(bannedAdmin)
        val bannedRes = adminRepo.deleteBookingsSelective(listOf(booking), "bypass").first { it !is Resource.Loading }
        assertTrue(bannedRes is Resource.Error)
        assertTrue(BookingRepository.demoBookings.none { it.isDeleted })
    }

    @Test
    fun selectiveBookingDeletion_onlyDeletesSelected_releasesQuota_cancelsTickets_andLogsAudit() = runTest {
        seedUsers(adminProfile, regularUser)
        signInAsDemo(adminProfile)

        val sched = Schedule(
            id = "sched_semeru_dec",
            mountainId = "semeru",
            startDate = "20 Desember 2027",
            endDate = "22 Desember 2027",
            capacity = 6,
            reservedCount = 3,
            confirmedCount = 3,
            status = "full"
        )
        AdminRepository.demoSchedules.add(sched)

        val b1 = Booking(
            id = "bkg_sel_1",
            userId = regularUser.uid,
            mountainId = "semeru",
            scheduleId = sched.id,
            hikerName = "Pendaki 1",
            ticketQuantity = 3,
            bookingStatus = "pending_payment",
            paymentDeadline = System.currentTimeMillis() + 3_600_000L
        )
        val b2 = Booking(
            id = "bkg_sel_2",
            userId = regularUser.uid,
            mountainId = "semeru",
            scheduleId = sched.id,
            hikerName = "Pendaki 2",
            ticketQuantity = 2,
            bookingStatus = "confirmed"
        )
        val b3Keep = Booking(
            id = "bkg_keep_3",
            userId = regularUser.uid,
            mountainId = "semeru",
            scheduleId = sched.id,
            hikerName = "Pendaki 3 Tetap Ada",
            ticketQuantity = 1,
            bookingStatus = "confirmed"
        )
        BookingRepository.demoBookings.addAll(listOf(b1, b2, b3Keep))
        PaymentRepository.demoTickets.add(
            Ticket(id = "tkt_${b2.id}", bookingId = b2.id, userId = regularUser.uid, ticketStatus = "valid")
        )

        val impact = adminRepo.inspectBookingsDeletion(listOf(b1, b2))
        assertEquals(1, impact.pendingCount)
        assertEquals(1, impact.confirmedCount)
        assertEquals(5, impact.totalQuotaToRelease)
        assertEquals(1, impact.linkedTicketsCount)

        val res = adminRepo.deleteBookingsSelective(listOf(b1, b2), "Transaksi duplikat")
            .first { it !is Resource.Loading }
        assertTrue(res is Resource.Success)
        assertEquals(2, (res as Resource.Success).data)

        // Only b1 & b2 deleted; b3 remains intact
        val remainingBookings = (adminRepo.getAllBookingsAdmin().first { it is Resource.Success } as Resource.Success).data
        assertEquals(1, remainingBookings.size)
        assertEquals("bkg_keep_3", remainingBookings.first().id)

        // Schedule quota rolled back from reserved=3, confirmed=3 to reserved=0, confirmed=1, and status re-opened from "full"
        val updatedSched = AdminRepository.demoSchedules.first { it.id == sched.id }
        assertEquals(0, updatedSched.reservedCount)
        assertEquals(1, updatedSched.confirmedCount)
        assertEquals("open", updatedSched.status)

        // Linked ticket cancelled & soft-deleted
        val ticket = PaymentRepository.demoTickets.first { it.bookingId == b2.id }
        assertEquals("cancelled", ticket.ticketStatus)
        assertTrue(ticket.isDeleted)

        // Audit log persisted
        val logs = (adminRepo.getAdminAuditLogs().first { it is Resource.Success } as Resource.Success).data
        assertTrue(logs.any { it.action == "DELETE_BOOKINGS_SELECTIVE" && it.actorUid == adminProfile.uid })
    }

    @Test
    fun selectiveMountainDeletion_blocksWhenActiveBookingsExist_andPreservesHistoricalArchive() = runTest {
        seedUsers(adminProfile, regularUser)
        signInAsDemo(adminProfile)

        val mtBlocked = Mountain(id = "mt_blocked", name = "Gunung Rinjani", status = "active")
        val mtClean = Mountain(id = "mt_clean", name = "Gunung Prau", status = "active")
        val mtUntouched = Mountain(id = "mt_stay", name = "Gunung Merbabu", status = "active")
        AdminRepository.demoMountains.addAll(listOf(mtBlocked, mtClean, mtUntouched))

        val schedBlocked = Schedule(id = "sched_b", mountainId = mtBlocked.id, startDate = "20 Desember 2027", capacity = 20)
        val schedClean = Schedule(id = "sched_c", mountainId = mtClean.id, startDate = "21 Desember 2027", capacity = 20)
        AdminRepository.demoSchedules.addAll(listOf(schedBlocked, schedClean))

        BookingRepository.demoBookings.addAll(
            listOf(
                Booking(
                    id = "bkg_active_rinjani",
                    userId = regularUser.uid,
                    mountainId = mtBlocked.id,
                    scheduleId = schedBlocked.id,
                    bookingStatus = "pending_payment",
                    paymentDeadline = System.currentTimeMillis() + 3_600_000L
                ),
                Booking(
                    id = "bkg_history_prau",
                    userId = regularUser.uid,
                    mountainId = mtClean.id,
                    scheduleId = schedClean.id,
                    bookingStatus = "completed"
                )
            )
        )

        val blockedImpact = (adminRepo.inspectMountainDeletion(mtBlocked.id) as Resource.Success).data
        assertTrue(blockedImpact.isBlocked)
        assertEquals(1, blockedImpact.activeBookingsCount)

        val deleteBlockedRes = adminRepo.deleteMountainsSelective(listOf(mtBlocked), "Coba hapus")
            .first { it !is Resource.Loading }
        assertTrue(deleteBlockedRes is Resource.Error)
        assertFalse(AdminRepository.demoMountains.first { it.id == mtBlocked.id }.isDeleted)

        val cleanImpact = (adminRepo.inspectMountainDeletion(mtClean.id) as Resource.Success).data
        assertFalse(cleanImpact.isBlocked)
        assertEquals(1, cleanImpact.totalSchedulesCount)
        assertEquals(1, cleanImpact.historicalBookingsCount)

        val deleteCleanRes = adminRepo.deleteMountainsSelective(listOf(mtClean), "Penutupan jalur permanen")
            .first { it !is Resource.Loading }
        assertTrue(deleteCleanRes is Resource.Success)
        assertEquals(1, (deleteCleanRes as Resource.Success).data)

        // Clean mountain & its schedule soft-deleted, mtUntouched intact, historical booking preserved
        assertTrue(AdminRepository.demoMountains.first { it.id == mtClean.id }.isDeleted)
        assertFalse(AdminRepository.demoMountains.first { it.id == mtUntouched.id }.isDeleted)
        val deletedSched = AdminRepository.demoSchedules.first { it.id == schedClean.id }
        assertTrue(deletedSched.isDeleted)
        assertEquals("closed", deletedSched.status)

        val archivedBooking = BookingRepository.demoBookings.first { it.id == "bkg_history_prau" }
        assertFalse(archivedBooking.isDeleted)
        assertEquals("completed", archivedBooking.bookingStatus)
    }

    @Test
    fun scheduleDateAndMountainFiltersAndSelectiveDeletionWorkAccurately() = runTest {
        seedUsers(adminProfile, regularUser)
        signInAsDemo(adminProfile)

        val today = adminToday()
        val inThreeDays = today.plusDays(3)
        val upcomingSaturday = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY))
        val farFuture = today.plusDays(45)

        val mtSumbing = Mountain(id = "sumbing", name = "Gunung Sumbing", status = "active")
        val mtRinjani = Mountain(id = "rinjani", name = "Gunung Rinjani", status = "active")
        AdminRepository.demoMountains.addAll(listOf(mtSumbing, mtRinjani))

        val schedTodayOccupied = Schedule(
            id = "sched_today_occ",
            mountainId = mtSumbing.id,
            startDate = today.toString(),
            endDate = today.toString(),
            capacity = 30,
            reservedCount = 4,
            status = "open"
        )
        val schedThreeDaysEmpty = Schedule(
            id = "sched_3d_empty",
            mountainId = mtRinjani.id,
            startDate = inThreeDays.toString(),
            endDate = inThreeDays.plusDays(1).toString(),
            capacity = 40,
            reservedCount = 0,
            confirmedCount = 0,
            status = "open"
        )
        val schedWeekendEmpty = Schedule(
            id = "sched_wknd_empty",
            mountainId = mtSumbing.id,
            startDate = upcomingSaturday.toString(),
            endDate = upcomingSaturday.plusDays(1).toString(),
            capacity = 50,
            reservedCount = 0,
            confirmedCount = 0,
            status = "open"
        )
        val schedFarFutureEmpty = Schedule(
            id = "sched_far_empty",
            mountainId = mtRinjani.id,
            startDate = farFuture.toString(),
            endDate = farFuture.toString(),
            capacity = 25,
            status = "open"
        )
        AdminRepository.demoSchedules.addAll(
            listOf(schedTodayOccupied, schedThreeDaysEmpty, schedWeekendEmpty, schedFarFutureEmpty)
        )

        val scheduleVm = AdminScheduleViewModel(adminRepo)
        assertEquals(4, scheduleVm.uiState.value.filteredSchedules.size)

        scheduleVm.onMountainFilterChanged("rinjani")
        assertEquals(setOf("sched_3d_empty", "sched_far_empty"), scheduleVm.uiState.value.filteredSchedules.map { it.id }.toSet())

        scheduleVm.onMountainFilterChanged("Semua")
        scheduleVm.onDateFilterChanged(ScheduleDateFilter.TODAY)
        assertTrue(scheduleVm.uiState.value.filteredSchedules.any { it.id == "sched_today_occ" })
        assertFalse(scheduleVm.uiState.value.filteredSchedules.any { it.id == "sched_far_empty" })

        scheduleVm.onDateFilterChanged(ScheduleDateFilter.SPECIFIC_DATE, farFuture)
        assertEquals(listOf("sched_far_empty"), scheduleVm.uiState.value.filteredSchedules.map { it.id })

        scheduleVm.clearDateFilter()
        assertEquals(4, scheduleVm.uiState.value.filteredSchedules.size)

        // Occupied schedule deletion must be blocked
        val blockedImpact = (adminRepo.inspectSchedulesDeletion(listOf(schedTodayOccupied)) as Resource.Success).data
        assertTrue(blockedImpact.isBlocked)
        val blockedDelRes = adminRepo.deleteSchedulesSelective(listOf(schedTodayOccupied), "coba hapus")
            .first { it !is Resource.Loading }
        assertTrue(blockedDelRes is Resource.Error)

        // Empty selected schedules can be selectively deleted while others remain
        val delRes = adminRepo.deleteSchedulesSelective(listOf(schedThreeDaysEmpty, schedFarFutureEmpty), "Jadwal diubah")
            .first { it !is Resource.Loading }
        assertTrue(delRes is Resource.Success)
        assertEquals(2, (delRes as Resource.Success).data)
        assertEquals(2, scheduleVm.uiState.value.schedules.size)
    }

    @Test
    fun banAndUnbanUser_enforcesAccessRestrictionsAcrossLoginAndActiveWrites_andPreventsSelfBan() = runTest {
        seedUsers(adminProfile, regularUser, secondUser)
        signInAsDemo(adminProfile)

        // Self-ban prevention
        val selfBanRes = adminRepo.banUser(adminProfile, "self test").first { it !is Resource.Loading }
        assertTrue(selfBanRes is Resource.Error)
        assertTrue((selfBanRes as Resource.Error).message.contains("sendiri", ignoreCase = true))

        // Admin user monitoring filters & booking history inspection
        val userVm = AdminUserViewModel(adminRepo, authRepo)
        assertEquals(3, userVm.listState.value.users.size)
        userVm.onSearchQueryChanged("Budi")
        assertEquals(listOf(regularUser.uid), userVm.listState.value.filteredUsers.map { it.uid })
        userVm.onSearchQueryChanged("")

        // Ban regularUser
        val banRes = adminRepo.banUser(regularUser, "Penyalahgunaan reservasi").first { it !is Resource.Loading }
        assertTrue(banRes is Resource.Success)
        val bannedUser = (banRes as Resource.Success).data
        assertTrue(bannedUser.isAccountBanned)

        // User monitoring filter shows 1 banned user
        userVm.onFilterChanged("banned")
        assertEquals(listOf(regularUser.uid), userVm.listState.value.filteredUsers.map { it.uid })

        // Banned user cannot log in
        AuthRepository().logout()
        val loginRes = authRepo.login(regularUser.email, "secret123").first { it !is Resource.Loading }
        assertTrue(loginRes is Resource.Error)
        assertTrue((loginRes as Resource.Error).message.contains("dibanned", ignoreCase = true))

        // Even with an existing in-memory session, writes are blocked
        signInAsDemo(bannedUser)
        val bookingAttempt = Booking(
            id = "bkg_banned_attempt",
            userId = bannedUser.uid,
            mountainId = "semeru",
            scheduleId = "sched_test",
            hikerName = "Budi",
            ticketQuantity = 1,
            totalAmount = 150000.0
        )
        assertTrue(bookingRepo.createBookingTransaction(bookingAttempt).first { it !is Resource.Loading } is Resource.Error)
        assertTrue(bookingRepo.cancelBooking(bookingAttempt, "alasan").first { it !is Resource.Loading } is Resource.Error)
        assertTrue(
            paymentRepo.confirmPaymentAndIssueTicket(
                bookingAttempt,
                Payment(bookingId = bookingAttempt.id, userId = bannedUser.uid, amount = 150000.0)
            ).first { it !is Resource.Loading } is Resource.Error
        )
        assertTrue(
            reviewRepo.submitReview(
                CommunityReview(userId = bannedUser.uid, mountainId = "semeru", bookingId = "b1", storyText = "Bagus")
            ).first { it !is Resource.Loading } is Resource.Error
        )
        assertTrue(
            authRepo.updateUserProfile(bannedUser.uid, "Budi Baru", "0812", "", "").first { it !is Resource.Loading } is Resource.Error
        )

        // Unban by admin restores login & booking capability
        signInAsDemo(adminProfile)
        val unbanRes = adminRepo.unbanUser(bannedUser, "Verifikasi selesai").first { it !is Resource.Loading }
        assertTrue(unbanRes is Resource.Success)
        assertTrue((unbanRes as Resource.Success).data.isAccountActive)

        AuthRepository().logout()
        val loginAfterUnban = authRepo.login(regularUser.email, "secret123").first { it !is Resource.Loading }
        assertTrue(loginAfterUnban is Resource.Success)

        val bookingAfterUnban = bookingRepo.createBookingTransaction(bookingAttempt.copy(id = "bkg_restored"))
            .first { it !is Resource.Loading }
        assertTrue(bookingAfterUnban is Resource.Success)

        signInAsDemo(adminProfile)
        val logs = (adminRepo.getAdminAuditLogs().first { it is Resource.Success } as Resource.Success).data
        assertTrue(logs.any { it.action == "BAN_USER" && it.targetId == regularUser.uid })
        assertTrue(logs.any { it.action == "UNBAN_USER" && it.targetId == regularUser.uid })
    }

    @Test
    fun safeDeleteUser_requiresActiveBookingConfirmation_rollsBackQuotas_preservesHistory_andPreventsSelfDelete() = runTest {
        seedUsers(adminProfile, regularUser)
        signInAsDemo(adminProfile)

        // Self-delete prevention
        val selfDel = adminRepo.deleteUserSafely(adminProfile, cancelActiveBookings = true, reason = "self")
            .first { it !is Resource.Loading }
        assertTrue(selfDel is Resource.Error)
        assertTrue((selfDel as Resource.Error).message.contains("sendiri", ignoreCase = true))

        val sched = Schedule(
            id = "sched_user_del",
            mountainId = "rinjani",
            startDate = "20 Desember 2027",
            capacity = 10,
            reservedCount = 1,
            confirmedCount = 2,
            status = "open"
        )
        AdminRepository.demoSchedules.add(sched)

        val activePending = Booking(
            id = "bkg_u_pend",
            userId = regularUser.uid,
            mountainId = "rinjani",
            scheduleId = sched.id,
            ticketQuantity = 1,
            bookingStatus = "pending_payment",
            paymentDeadline = System.currentTimeMillis() + 3_600_000L
        )
        val activeConfirmed = Booking(
            id = "bkg_u_conf",
            userId = regularUser.uid,
            mountainId = "rinjani",
            scheduleId = sched.id,
            ticketQuantity = 2,
            bookingStatus = "confirmed"
        )
        val completedHistory = Booking(
            id = "bkg_u_done",
            userId = regularUser.uid,
            mountainId = "rinjani",
            scheduleId = sched.id,
            ticketQuantity = 1,
            bookingStatus = "completed"
        )
        BookingRepository.demoBookings.addAll(listOf(activePending, activeConfirmed, completedHistory))
        PaymentRepository.demoTickets.add(
            Ticket(id = "tkt_${activeConfirmed.id}", bookingId = activeConfirmed.id, userId = regularUser.uid, ticketStatus = "valid")
        )

        val impact = (adminRepo.inspectUserDeletion(regularUser.uid) as Resource.Success).data
        assertEquals(3, impact.totalBookings)
        assertEquals(1, impact.activePendingCount)
        assertEquals(1, impact.activeConfirmedCount)
        assertEquals(1, impact.completedCount)
        assertEquals(3, impact.totalQuotaToRelease)

        // Must block if admin has not confirmed cancelling active bookings
        val withoutConfirm = adminRepo.deleteUserSafely(regularUser, cancelActiveBookings = false, reason = "Hapus")
            .first { it !is Resource.Loading }
        assertTrue(withoutConfirm is Resource.Error)

        // Proceeding with explicit confirmation succeeds safely
        val withConfirm = adminRepo.deleteUserSafely(regularUser, cancelActiveBookings = true, reason = "Permintaan penghapusan akun")
            .first { it !is Resource.Loading }
        assertTrue(withConfirm is Resource.Success)

        // Quotas rolled back cleanly
        val updatedSched = AdminRepository.demoSchedules.first { it.id == sched.id }
        assertEquals(0, updatedSched.reservedCount)
        assertEquals(0, updatedSched.confirmedCount)

        // Active bookings cancelled, historical completed booking preserved intact
        assertEquals("cancelled", BookingRepository.demoBookings.first { it.id == activePending.id }.bookingStatus)
        assertEquals("cancelled", BookingRepository.demoBookings.first { it.id == activeConfirmed.id }.bookingStatus)
        val preserved = BookingRepository.demoBookings.first { it.id == completedHistory.id }
        assertEquals("completed", preserved.bookingStatus)
        assertFalse(preserved.isDeleted)

        // Ticket invalidated
        assertEquals("cancelled", PaymentRepository.demoTickets.first { it.bookingId == activeConfirmed.id }.ticketStatus)

        // Account marked deleted & PII scrubbed, login blocked
        val tombstoned = AuthRepository.demoProfiles[regularUser.uid]
        assertNotNull(tombstoned)
        assertTrue(tombstoned!!.isAccountDeleted)
        assertEquals("", tombstoned.phoneNumber)

        AuthRepository().logout()
        val loginDeleted = authRepo.login(regularUser.email, "secret").first { it !is Resource.Loading }
        assertTrue(loginDeleted is Resource.Error)
        assertTrue((loginDeleted as Resource.Error).message.contains("dihapus", ignoreCase = true))

        // Audit log contains metadata summary
        signInAsDemo(adminProfile)
        val logs = (adminRepo.getAdminAuditLogs().first { it is Resource.Success } as Resource.Success).data
        val delLog = logs.firstOrNull { it.action == "DELETE_USER" && it.targetId == regularUser.uid }
        assertNotNull(delLog)
        assertEquals("2", delLog!!.metadata["cancelledActiveBookings"])
        assertEquals("1", delLog.metadata["preservedHistoryBookings"])
        assertEquals("3", delLog.metadata["releasedQuota"])
    }
}
