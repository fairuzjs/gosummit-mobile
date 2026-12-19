package com.example.gosummit.feature.booking.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.AuthRepository
import com.example.gosummit.data.repository.BookingRepository
import com.example.gosummit.data.repository.MountainRepository
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.HikerMember
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.OriginPostCatalog
import com.example.gosummit.domain.model.OriginPostPreset
import com.example.gosummit.domain.model.Schedule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@Immutable
data class BookingUiState(
    val mountain: Mountain? = null,
    val schedule: Schedule? = null,
    // Ticket Quantity (1..5)
    val ticketQuantity: Int = 1,
    // Origin Basecamp (Posko Asal — Preset or Custom)
    val originPostCode: String = "",
    val originPostName: String = "",
    val originGate: String = "POSKO 01",
    val originPostPresets: List<OriginPostPreset> = emptyList(),
    val isCustomOriginPost: Boolean = false,
    val isOriginCodeManuallyEdited: Boolean = false,
    // Leader (Hiker 1)
    val hikerName: String = "",
    val hikerIdNumber: String = "",
    val hikerPhone: String = "",
    val hikerEmail: String = "",
    // Additional Members (Hikers 2..N)
    val members: List<HikerMember> = emptyList(),
    val memberErrors: Map<Int, Pair<String?, String?>> = emptyMap(), // index -> (nameError, idError)
    // Emergency Contact
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val isTermsAccepted: Boolean = false,
    // Leader Errors
    val hikerNameError: String? = null,
    val hikerIdNumberError: String? = null,
    val hikerPhoneError: String? = null,
    val hikerEmailError: String? = null,
    val emergencyContactNameError: String? = null,
    val emergencyContactPhoneError: String? = null,
    val termsError: String? = null,
    // Quick Fill from Profile
    val savedHikers: List<HikerMember> = emptyList(),
    val showQuickFillDialog: Boolean = false,
    val bookingResult: Resource<String> = Resource.Idle
)

class BookingViewModel(
    private val bookingRepository: BookingRepository? = null,
    private val mountainRepository: MountainRepository? = null,
    private val authRepository: AuthRepository? = null
) : ViewModel() {

    private val bookingRepo by lazy { bookingRepository ?: BookingRepository() }
    private val mountainRepo by lazy { mountainRepository ?: MountainRepository() }
    private val authRepo by lazy { authRepository ?: AuthRepository() }

    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$")

    private val _uiState = MutableStateFlow(BookingUiState())
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    fun loadBookingContext(mountainId: String, scheduleId: String) {
        val currentUid = authRepo.currentUid
        if (!currentUid.isNullOrEmpty()) {
            viewModelScope.launch {
                authRepo.getUserProfile(currentUid).collect { res ->
                    if (res is Resource.Success) {
                        val profile = res.data
                        val saved = profile.savedHikers
                        val leaderFromSaved = saved.firstOrNull { it.isLeader }
                        _uiState.value = _uiState.value.copy(
                            hikerName = leaderFromSaved?.name?.ifBlank { profile.fullName } ?: profile.fullName,
                            hikerEmail = leaderFromSaved?.email?.ifBlank { profile.email } ?: profile.email,
                            hikerPhone = leaderFromSaved?.phone?.ifBlank { profile.phoneNumber } ?: profile.phoneNumber,
                            hikerIdNumber = leaderFromSaved?.idNumber ?: _uiState.value.hikerIdNumber,
                            savedHikers = saved
                        )
                    }
                }
            }
        }

        viewModelScope.launch {
            mountainRepo.getMountainById(mountainId).collect { res ->
                if (res is Resource.Success) {
                    val m = res.data
                    val presets = OriginPostCatalog.getOriginPresetsForMountain(m.name, m.location)
                    val current = _uiState.value
                    val defaultPost = OriginPostCatalog.resolveDefaultOriginPost(m.name, m.location)
                    _uiState.value = current.copy(
                        mountain = m,
                        originPostPresets = presets,
                        originPostCode = current.originPostCode.ifBlank { defaultPost.code },
                        originPostName = current.originPostName.ifBlank { defaultPost.name },
                        originGate = current.originGate.ifBlank { defaultPost.gate }
                    )
                }
            }
        }

        viewModelScope.launch {
            mountainRepo.getSchedulesForMountain(mountainId).collect { res ->
                if (res is Resource.Success) {
                    val matchingSchedule = res.data.find { it.id == scheduleId }
                    _uiState.value = _uiState.value.copy(schedule = matchingSchedule)
                }
            }
        }
    }

    fun onTicketQuantityChanged(newQty: Int) {
        val available = _uiState.value.schedule?.availableQuota ?: 5
        val maxAllowed = 5.coerceAtMost(if (available > 0) available else 5)
        val clamped = newQty.coerceIn(1, maxAllowed)
        val neededAdditionalMembers = clamped - 1

        val currentMembers = _uiState.value.members.toMutableList()
        while (currentMembers.size < neededAdditionalMembers) {
            val nextIndex = currentMembers.size + 2
            currentMembers.add(
                HikerMember(
                    id = "member_$nextIndex",
                    name = "",
                    idNumber = "",
                    phone = "",
                    email = "",
                    isLeader = false
                )
            )
        }
        val trimmedMembers = currentMembers.take(neededAdditionalMembers)

        _uiState.value = _uiState.value.copy(
            ticketQuantity = clamped,
            members = trimmedMembers
        )
    }

    fun selectOriginPostPreset(preset: OriginPostPreset) {
        _uiState.value = _uiState.value.copy(
            originPostCode = preset.code,
            originPostName = preset.name,
            originGate = preset.gate,
            isCustomOriginPost = false,
            isOriginCodeManuallyEdited = false
        )
    }

    fun enableCustomOriginPost() {
        _uiState.value = _uiState.value.copy(isCustomOriginPost = true)
    }

    fun onCustomOriginPostNameChanged(name: String) {
        val current = _uiState.value
        val suggestedCode = if (!current.isOriginCodeManuallyEdited || name.isBlank()) {
            OriginPostCatalog.suggestThreeLetterCode(name)
        } else {
            current.originPostCode
        }
        _uiState.value = current.copy(
            originPostName = name,
            originPostCode = suggestedCode,
            isCustomOriginPost = true,
            isOriginCodeManuallyEdited = if (name.isBlank()) false else current.isOriginCodeManuallyEdited
        )
    }

    fun onCustomOriginPostCodeChanged(code: String) {
        val sanitized = OriginPostCatalog.sanitizeThreeLetterCode(code)
        val current = _uiState.value
        _uiState.value = current.copy(
            originPostCode = sanitized,
            isOriginCodeManuallyEdited = sanitized.isNotBlank()
        )
    }

    fun onCustomOriginGateChanged(gate: String) {
        _uiState.value = _uiState.value.copy(
            originGate = gate.uppercase().take(12)
        )
    }

    fun onHikerNameChanged(name: String) {
        _uiState.value = _uiState.value.copy(hikerName = name, hikerNameError = null)
    }

    fun onHikerIdNumberChanged(idNum: String) {
        _uiState.value = _uiState.value.copy(hikerIdNumber = idNum.filter { it.isDigit() }, hikerIdNumberError = null)
    }

    fun onHikerPhoneChanged(phone: String) {
        _uiState.value = _uiState.value.copy(hikerPhone = phone, hikerPhoneError = null)
    }

    fun onHikerEmailChanged(email: String) {
        _uiState.value = _uiState.value.copy(hikerEmail = email, hikerEmailError = null)
    }

    fun onMemberNameChanged(index: Int, name: String) {
        val list = _uiState.value.members.toMutableList()
        if (index in list.indices) {
            list[index] = list[index].copy(name = name)
            val errs = _uiState.value.memberErrors.toMutableMap()
            errs.remove(index)
            _uiState.value = _uiState.value.copy(members = list, memberErrors = errs)
        }
    }

    fun onMemberIdNumberChanged(index: Int, idNum: String) {
        val list = _uiState.value.members.toMutableList()
        if (index in list.indices) {
            list[index] = list[index].copy(idNumber = idNum.filter { it.isDigit() })
            val errs = _uiState.value.memberErrors.toMutableMap()
            errs.remove(index)
            _uiState.value = _uiState.value.copy(members = list, memberErrors = errs)
        }
    }

    fun onMemberPhoneChanged(index: Int, phone: String) {
        val list = _uiState.value.members.toMutableList()
        if (index in list.indices) {
            list[index] = list[index].copy(phone = phone)
            _uiState.value = _uiState.value.copy(members = list)
        }
    }

    fun onEmergencyContactNameChanged(name: String) {
        _uiState.value = _uiState.value.copy(emergencyContactName = name, emergencyContactNameError = null)
    }

    fun onEmergencyContactPhoneChanged(phone: String) {
        _uiState.value = _uiState.value.copy(emergencyContactPhone = phone, emergencyContactPhoneError = null)
    }

    fun onTermsAcceptedChanged(accepted: Boolean) {
        _uiState.value = _uiState.value.copy(isTermsAccepted = accepted, termsError = null)
    }

    fun openQuickFillDialog() {
        _uiState.value = _uiState.value.copy(showQuickFillDialog = true)
    }

    fun closeQuickFillDialog() {
        _uiState.value = _uiState.value.copy(showQuickFillDialog = false)
    }

    fun applyQuickFill(selectedHikers: List<HikerMember>) {
        if (selectedHikers.isEmpty()) return

        // 1. Fill Leader (First selected or one marked as leader)
        val leader = selectedHikers.firstOrNull { it.isLeader } ?: selectedHikers.first()
        val remaining = selectedHikers.filter { it != leader }

        // 2. Fill Additional Members
        val neededAdditional = _uiState.value.ticketQuantity - 1
        val newMembersList = mutableListOf<HikerMember>()
        for (i in 0 until neededAdditional) {
            val fromSaved = remaining.getOrNull(i)
            if (fromSaved != null) {
                newMembersList.add(fromSaved.copy(isLeader = false))
            } else {
                val existing = _uiState.value.members.getOrNull(i)
                newMembersList.add(
                    existing ?: HikerMember(id = "member_${i + 2}", isLeader = false)
                )
            }
        }

        _uiState.value = _uiState.value.copy(
            hikerName = leader.name,
            hikerIdNumber = leader.idNumber,
            hikerPhone = leader.phone,
            hikerEmail = leader.email,
            hikerNameError = null,
            hikerIdNumberError = null,
            hikerPhoneError = null,
            hikerEmailError = null,
            members = newMembersList,
            memberErrors = emptyMap(),
            showQuickFillDialog = false
        )
    }

    fun submitBooking() {
        val state = _uiState.value
        val name = state.hikerName.trim()
        val idNum = state.hikerIdNumber.trim()
        val phone = state.hikerPhone.trim()
        val email = state.hikerEmail.trim()
        val emergName = state.emergencyContactName.trim()
        val emergPhone = state.emergencyContactPhone.trim()

        var isValid = true
        var nameErr: String? = null
        var idErr: String? = null
        var phoneErr: String? = null
        var emailErr: String? = null
        var emergNameErr: String? = null
        var emergPhoneErr: String? = null
        var termsErr: String? = null
        val memberErrs = mutableMapOf<Int, Pair<String?, String?>>()

        // Validate Leader / Primary Hiker
        if (name.isEmpty()) {
            nameErr = if (state.ticketQuantity > 1) "Nama ketua pendaki wajib diisi" else "Nama pendaki wajib diisi"
            isValid = false
        }

        if (idNum.isEmpty()) {
            idErr = if (state.ticketQuantity > 1) "NIK ketua rombongan wajib diisi" else "NIK wajib diisi"
            isValid = false
        } else if (idNum.length != 16) {
            idErr = "NIK harus terdiri dari 16 digit angka"
            isValid = false
        }

        if (phone.isEmpty()) {
            phoneErr = if (state.ticketQuantity > 1) "Nomor WhatsApp ketua wajib diisi" else "Nomor WhatsApp wajib diisi"
            isValid = false
        }

        if (email.isEmpty()) {
            emailErr = if (state.ticketQuantity > 1) "Email aktif ketua wajib diisi" else "Email aktif wajib diisi"
            isValid = false
        } else if (!emailRegex.matches(email)) {
            emailErr = "Format email tidak valid"
            isValid = false
        }

        // Validate Members if quantity > 1
        val additionalCount = state.ticketQuantity - 1
        for (i in 0 until additionalCount) {
            val member = state.members.getOrNull(i)
            val memberName = member?.name?.trim() ?: ""
            val memberNik = member?.idNumber?.trim() ?: ""

            var mNameErr: String? = null
            var mNikErr: String? = null

            if (memberName.isEmpty()) {
                mNameErr = "Nama anggota ${i + 1} wajib diisi"
                isValid = false
            }
            if (memberNik.isEmpty()) {
                mNikErr = "NIK anggota ${i + 1} wajib diisi"
                isValid = false
            } else if (memberNik.length != 16) {
                mNikErr = "NIK harus 16 digit angka"
                isValid = false
            }

            if (mNameErr != null || mNikErr != null) {
                memberErrs[i] = Pair(mNameErr, mNikErr)
            }
        }

        // Validate Emergency Contact
        if (emergName.isEmpty()) {
            emergNameErr = "Nama kontak darurat wajib diisi"
            isValid = false
        }

        if (emergPhone.isEmpty()) {
            emergPhoneErr = "Nomor HP kontak darurat wajib diisi"
            isValid = false
        }

        if (!state.isTermsAccepted) {
            termsErr = "Anda harus menyetujui aturan dan persyaratan pendakian"
            isValid = false
        }

        if (!isValid) {
            _uiState.value = state.copy(
                hikerNameError = nameErr,
                hikerIdNumberError = idErr,
                hikerPhoneError = phoneErr,
                hikerEmailError = emailErr,
                emergencyContactNameError = emergNameErr,
                emergencyContactPhoneError = emergPhoneErr,
                termsError = termsErr,
                memberErrors = memberErrs
            )
            return
        }

        val mountain = state.mountain ?: return
        val schedule = state.schedule ?: return

        if (!mountain.status.equals("active", ignoreCase = true)) {
            _uiState.value = _uiState.value.copy(
                bookingResult = Resource.Error("Jalur pendakian Gunung ${mountain.name} sedang ditutup. Tidak dapat melakukan pemesanan tiket.")
            )
            return
        }

        if (schedule.isPast()) {
            _uiState.value = _uiState.value.copy(
                bookingResult = Resource.Error("Jadwal pendakian ini telah terlewat dan tidak dapat dipesan lagi.")
            )
            return
        }

        val leaderMember = HikerMember(
            name = name,
            idNumber = idNum,
            phone = phone,
            email = email,
            isLeader = true
        )
        val allMembers = listOf(leaderMember) + state.members.take(additionalCount)
        val calculatedTotal = schedule.price * state.ticketQuantity
        val resolvedOrigin = OriginPostCatalog.resolveOriginPost(
            mountainName = mountain.name,
            storedCode = state.originPostCode,
            storedName = state.originPostName,
            storedGate = state.originGate,
            mountainLocation = mountain.location
        )

        val bookingRequest = Booking(
            userId = authRepo.currentUid
                ?: try { com.example.gosummit.FirebaseManager.auth.currentUser?.uid } catch (_: Throwable) { null }
                ?: "guest_user",
            mountainId = mountain.id,
            scheduleId = schedule.id,
            mountainName = mountain.name,
            climbingDate = if (schedule.startDate == schedule.endDate || schedule.endDate.isBlank()) schedule.startDate else "${schedule.startDate} - ${schedule.endDate}",
            hikerName = name,
            hikerIdNumber = idNum,
            hikerPhone = phone,
            hikerEmail = email,
            members = allMembers,
            emergencyContactName = emergName,
            emergencyContactPhone = emergPhone,
            priceSnapshot = schedule.price,
            ticketQuantity = state.ticketQuantity,
            originPostCode = resolvedOrigin.code,
            originPostName = resolvedOrigin.name,
            originGate = resolvedOrigin.gate,
            totalAmount = calculatedTotal
        )

        viewModelScope.launch {
            bookingRepo.createBookingTransaction(bookingRequest).collect { res ->
                _uiState.value = _uiState.value.copy(bookingResult = res)
            }
        }
    }

    fun resetBookingResultState() {
        _uiState.value = _uiState.value.copy(bookingResult = Resource.Idle)
    }
}
