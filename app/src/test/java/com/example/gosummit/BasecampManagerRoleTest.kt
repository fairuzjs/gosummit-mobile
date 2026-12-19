package com.example.gosummit

import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.AdminRepository
import com.example.gosummit.data.repository.AuthRepository
import com.example.gosummit.data.repository.BookingRepository
import com.example.gosummit.data.repository.PaymentRepository
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.HikerMember
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.Schedule
import com.example.gosummit.domain.model.Ticket
import com.example.gosummit.domain.model.UserProfile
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BasecampManagerRoleTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private val adminProfile = UserProfile(
        uid = "admin_pusat_1",
        fullName = "Admin Pusat",
        email = "admin@gosummit.id",
        role = "admin",
        accountStatus = "active"
    )

    private val basecampSumbing = UserProfile(
        uid = "bc_sumbing_1",
        fullName = "Petugas Basecamp Garung",
        email = "garung@gosummit.id",
        role = "basecamp_manager",
        managedMountainIds = listOf("sumbing"),
        accountStatus = "active"
    )

    private val regularUser = UserProfile(
        uid = "hiker_1",
        fullName = "Andi Pendaki",
        email = "andi@gosummit.id",
        role = "user",
        accountStatus = "active"
    )

    private lateinit var authRepo: AuthRepository
    private lateinit var adminRepo: AdminRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        resetStores()
        authRepo = AuthRepository()
        adminRepo = AdminRepository(authRepository = authRepo, forceOfflineMode = true)
    }

    @After
    fun tearDown() {
        resetStores()
        Dispatchers.resetMain()
    }

    private fun resetStores() {
        AuthRepository().logout()
        synchronized(AuthRepository.demoProfiles) { AuthRepository.demoProfiles.clear() }
        AuthRepository.notifyDemoProfileChanged()
        synchronized(BookingRepository.demoBookings) { BookingRepository.demoBookings.clear() }
        synchronized(PaymentRepository.demoTickets) { PaymentRepository.demoTickets.clear() }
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
    fun adminCanAssignAndRevokeBasecampRole_withValidationAndAuditLog() = runTest {
        seedUsers(adminProfile, regularUser)
        signInAsDemo(adminProfile)

        // Assigning basecamp_manager without mountains must fail
        val emptyAssign = adminRepo.assignUserRoleAndBasecamp(
            targetUser = regularUser,
            newRole = "basecamp_manager",
            managedMountainIds = emptyList()
        ).first { it !is Resource.Loading }
        assertTrue(emptyAssign is Resource.Error)

        // Assigning basecamp_manager with sumbing succeeds
        val assigned = adminRepo.assignUserRoleAndBasecamp(
            targetUser = regularUser,
            newRole = "basecamp_manager",
            managedMountainIds = listOf("sumbing", "sindoro"),
            reason = "Koordinator basecamp Jateng"
        ).first { it !is Resource.Loading }
        assertTrue(assigned is Resource.Success)
        val updatedUser = (assigned as Resource.Success).data
        assertTrue(updatedUser.isBasecampManager)
        assertEquals(listOf("sumbing", "sindoro"), updatedUser.managedMountainIds)
        assertTrue(updatedUser.canManageMountain("sumbing"))
        assertFalse(updatedUser.canManageMountain("rinjani"))

        // Audit log recorded
        val logs = (adminRepo.getAdminAuditLogs().first { it !is Resource.Loading } as Resource.Success).data
        assertTrue(logs.any { it.action == "ASSIGN_BASECAMP_ROLE" && it.targetId == regularUser.uid })

        // Revoking back to regular user clears managedMountainIds
        val revoked = adminRepo.assignUserRoleAndBasecamp(
            targetUser = updatedUser,
            newRole = "user",
            managedMountainIds = listOf("sumbing")
        ).first { it !is Resource.Loading }
        assertTrue(revoked is Resource.Success)
        val plainUser = (revoked as Resource.Success).data
        assertFalse(plainUser.isBasecampManager)
        assertTrue(plainUser.managedMountainIds.isEmpty())
    }

    @Test
    fun basecampManager_scopedToManagedMountains_cannotDeleteOrAccessAdminOnlyFeatures() = runTest {
        seedUsers(adminProfile, basecampSumbing, regularUser)
        val sumbing = Mountain(id = "sumbing", name = "Gunung Sumbing", status = "active")
        val rinjani = Mountain(id = "rinjani", name = "Gunung Rinjani", status = "active")
        val schedSumbing = Schedule(id = "sched_smb", mountainId = "sumbing", startDate = "20 Desember 2027", capacity = 40, price = 150000.0)
        val schedRinjani = Schedule(id = "sched_rnj", mountainId = "rinjani", startDate = "20 Desember 2027", capacity = 30, price = 350000.0)
        val bkgSumbing = Booking(
            id = "bkg_smb",
            userId = regularUser.uid,
            mountainId = "sumbing",
            scheduleId = schedSumbing.id,
            mountainName = "Gunung Sumbing",
            climbingDate = "20 Desember 2027",
            hikerName = "Andi Pendaki",
            ticketQuantity = 2,
            totalAmount = 300000.0,
            bookingStatus = "pending_payment",
            paymentDeadline = System.currentTimeMillis() + 3600_000L
        )
        val bkgRinjani = Booking(
            id = "bkg_rnj",
            userId = regularUser.uid,
            mountainId = "rinjani",
            scheduleId = schedRinjani.id,
            mountainName = "Gunung Rinjani",
            climbingDate = "20 Desember 2027",
            hikerName = "Andi Pendaki",
            ticketQuantity = 1,
            totalAmount = 350000.0,
            bookingStatus = "pending_payment",
            paymentDeadline = System.currentTimeMillis() + 3600_000L
        )
        AdminRepository.demoMountains.addAll(listOf(sumbing, rinjani))
        AdminRepository.demoSchedules.addAll(listOf(schedSumbing, schedRinjani))
        BookingRepository.demoBookings.addAll(listOf(bkgSumbing, bkgRinjani))

        // Sign in as Basecamp Sumbing
        signInAsDemo(basecampSumbing)

        // 1. Booking list is scoped to Sumbing only
        val bookingsRes = adminRepo.getAllBookingsAdmin().first { it !is Resource.Loading }
        assertTrue(bookingsRes is Resource.Success)
        val visibleBookings = (bookingsRes as Resource.Success).data
        assertEquals(1, visibleBookings.size)
        assertEquals("bkg_smb", visibleBookings.first().id)

        // 2. Can update schedule quota & price for Sumbing, but NOT Rinjani
        val updateSmb = adminRepo.saveSchedule(schedSumbing.copy(capacity = 55, price = 175000.0))
            .first { it !is Resource.Loading }
        assertTrue(updateSmb is Resource.Success)

        val updateRnj = adminRepo.saveSchedule(schedRinjani.copy(capacity = 100))
            .first { it !is Resource.Loading }
        assertTrue(updateRnj is Resource.Error)

        // 3. Can confirm Sumbing booking (generates ticket with qrTokenHash), but NOT Rinjani
        val confirmSmb = adminRepo.confirmBookingByAdmin(bkgSumbing).first { it !is Resource.Loading }
        assertTrue(confirmSmb is Resource.Success)
        val confirmRnj = adminRepo.confirmBookingByAdmin(bkgRinjani).first { it !is Resource.Loading }
        assertTrue(confirmRnj is Resource.Error)

        // 4. Cannot soft-delete schedules or bookings (Admin-only policy)
        assertTrue(adminRepo.deleteSchedule(schedSumbing.id, "coba hapus").first { it !is Resource.Loading } is Resource.Error)
        assertTrue(adminRepo.deleteBookingsSelective(listOf(bkgSumbing), "coba hapus").first { it !is Resource.Loading } is Resource.Error)

        // 5. Cannot manage mountains, users, or assign roles
        assertTrue(adminRepo.saveMountain(sumbing.copy(name = "Diubah")).first { it !is Resource.Loading } is Resource.Error)
        assertTrue(adminRepo.getAllUsersAdmin().first { it !is Resource.Loading } is Resource.Error)
        assertTrue(adminRepo.banUser(regularUser, "coba").first { it !is Resource.Loading } is Resource.Error)
        assertTrue(adminRepo.assignUserRoleAndBasecamp(regularUser, "basecamp_manager", listOf("sumbing")).first { it !is Resource.Loading } is Resource.Error)

        // 6. Real-time sync check: Admin immediately sees updated quota, price, confirmed booking & basecamp audit logs
        signInAsDemo(adminProfile)
        val adminSchedules = (adminRepo.getAllSchedules().first { it !is Resource.Loading } as Resource.Success).data
        val syncedSched = adminSchedules.first { it.id == schedSumbing.id }
        assertEquals(55, syncedSched.capacity)
        assertEquals(175000.0, syncedSched.price, 0.01)

        val adminBookings = (adminRepo.getAllBookingsAdmin().first { it !is Resource.Loading } as Resource.Success).data
        assertEquals(2, adminBookings.size)
        assertEquals("confirmed", adminBookings.first { it.id == bkgSumbing.id }.bookingStatus)

        val logs = (adminRepo.getAdminAuditLogs().first { it !is Resource.Loading } as Resource.Success).data
        assertTrue(logs.any { it.action == "UPDATE_SCHEDULE" && it.actorRole == "basecamp_manager" && it.mountainId == "sumbing" })
        assertTrue(logs.any { it.action == "CONFIRM_BOOKING" && it.actorRole == "basecamp_manager" && it.mountainId == "sumbing" })
    }

    @Test
    fun qrVerificationFlow_checkInAndCheckOut_preventsDuplicatesAndSyncsWithAdmin() = runTest {
        seedUsers(adminProfile, basecampSumbing, regularUser)
        val bkg = Booking(
            id = "bkg_qr_1",
            userId = regularUser.uid,
            mountainId = "sumbing",
            scheduleId = "sched_smb",
            mountainName = "Gunung Sumbing",
            climbingDate = "20 Desember 2027",
            hikerName = "Andi Pendaki",
            hikerIdNumber = "3307123456780001",
            members = listOf(
                HikerMember(id = "m1", name = "Andi Pendaki", idNumber = "3307123456780001", isLeader = true),
                HikerMember(id = "m2", name = "Bima Kawan", idNumber = "3307123456780002", isLeader = false)
            ),
            ticketQuantity = 2,
            bookingStatus = "confirmed"
        )
        val ticket = Ticket(
            id = "tkt_bkg_qr_1",
            bookingId = bkg.id,
            userId = regularUser.uid,
            mountainId = "sumbing",
            scheduleId = "sched_smb",
            mountainName = "Gunung Sumbing",
            climbingDate = "20 Desember 2027",
            hikerName = "Andi Pendaki",
            hikerIdNumber = "3307123456780001",
            ticketQuantity = 2,
            members = bkg.members,
            ticketCode = "GOSUMMIT-2026-QR0001",
            qrTokenHash = "QR-TOKEN-UNIQUE-SUMBING-001",
            ticketStatus = "valid"
        )
        val otherMountainTicket = ticket.copy(
            id = "tkt_rnj_1",
            bookingId = "bkg_rnj_1",
            mountainId = "rinjani",
            mountainName = "Gunung Rinjani",
            ticketCode = "GOSUMMIT-2026-RNJ001",
            qrTokenHash = "QR-TOKEN-RINJANI-001"
        )
        BookingRepository.demoBookings.add(bkg)
        PaymentRepository.demoTickets.addAll(listOf(ticket, otherMountainTicket))

        signInAsDemo(basecampSumbing)

        // 1. Lookup other mountain ticket flags isAllowedInScope = false and rejects check-in
        val rnjLookup = adminRepo.lookupTicketByQrPayload("QR-TOKEN-RINJANI-001").first { it !is Resource.Loading }
        assertTrue(rnjLookup is Resource.Success)
        assertFalse((rnjLookup as Resource.Success).data.isAllowedInScope)
        assertTrue(adminRepo.checkInTicket(otherMountainTicket, 2).first { it !is Resource.Loading } is Resource.Error)

        // 2. Check-out before check-in must fail
        assertTrue(adminRepo.checkOutTicket(ticket).first { it !is Resource.Loading } is Resource.Error)

        // 3. Lookup valid Sumbing ticket by qrTokenHash and check-in
        val smbLookup = adminRepo.lookupTicketByQrPayload("QR-TOKEN-UNIQUE-SUMBING-001").first { it !is Resource.Loading }
        assertTrue(smbLookup is Resource.Success)
        assertTrue((smbLookup as Resource.Success).data.isAllowedInScope)

        val checkInRes = adminRepo.checkInTicket(ticket, verifiedPaxCount = 2).first { it !is Resource.Loading }
        assertTrue(checkInRes is Resource.Success)
        val checkedInTicket = (checkInRes as Resource.Success).data
        assertEquals("used", checkedInTicket.ticketStatus)
        assertEquals(2, checkedInTicket.verifiedPaxCount)
        assertEquals(basecampSumbing.uid, checkedInTicket.checkedInBy)

        // 4. Double check-in must fail
        val doubleCheckIn = adminRepo.checkInTicket(checkedInTicket, verifiedPaxCount = 2).first { it !is Resource.Loading }
        assertTrue(doubleCheckIn is Resource.Error)

        // 5. Verify synced booking status visible to Admin while hiking
        signInAsDemo(adminProfile)
        val midBookings = (adminRepo.getAllBookingsAdmin().first { it !is Resource.Loading } as Resource.Success).data
        val syncedBkgIn = midBookings.first { it.id == bkg.id }
        assertEquals("checked_in", syncedBkgIn.checkInStatus)
        assertEquals("confirmed", syncedBkgIn.bookingStatus)

        // 6. Check-out via Basecamp Manager transitions ticket & booking to completed
        signInAsDemo(basecampSumbing)
        val checkOutRes = adminRepo.checkOutTicket(checkedInTicket).first { it !is Resource.Loading }
        assertTrue(checkOutRes is Resource.Success)
        val completedTicket = (checkOutRes as Resource.Success).data
        assertEquals("completed", completedTicket.ticketStatus)

        // 7. Double check-out must fail
        assertTrue(adminRepo.checkOutTicket(completedTicket).first { it !is Resource.Loading } is Resource.Error)

        // 8. Admin sees completed booking, checked_out status, and both audit logs
        signInAsDemo(adminProfile)
        val finalBookings = (adminRepo.getAllBookingsAdmin().first { it !is Resource.Loading } as Resource.Success).data
        val syncedBkgOut = finalBookings.first { it.id == bkg.id }
        assertEquals("completed", syncedBkgOut.bookingStatus)
        assertEquals("checked_out", syncedBkgOut.checkInStatus)

        val logs = (adminRepo.getAdminAuditLogs().first { it !is Resource.Loading } as Resource.Success).data
        assertTrue(logs.any { it.action == "CHECKIN_TICKET" && it.actorRole == "basecamp_manager" })
        assertTrue(logs.any { it.action == "CHECKOUT_TICKET" && it.actorRole == "basecamp_manager" })
    }
}
