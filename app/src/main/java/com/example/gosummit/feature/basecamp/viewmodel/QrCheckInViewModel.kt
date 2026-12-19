package com.example.gosummit.feature.basecamp.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.AdminRepository
import com.example.gosummit.domain.model.TicketVerificationLookup
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class QrCheckInUiState(
    val manualCodeInput: String = "",
    val isLookingUp: Boolean = false,
    val isProcessingAction: Boolean = false,
    val isScannerPaused: Boolean = false,
    val lookupResult: TicketVerificationLookup? = null,
    val verifiedPaxCount: Int = 1,
    val lastScannedCode: String = "",
    val successMessage: String? = null,
    val errorMessage: String? = null
)

class QrCheckInViewModel(
    private val adminRepository: AdminRepository = AdminRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(QrCheckInUiState())
    val uiState: StateFlow<QrCheckInUiState> = _uiState.asStateFlow()

    fun onManualCodeChange(value: String) {
        _uiState.update { it.copy(manualCodeInput = value, errorMessage = null) }
    }

    fun onQrCodeDetected(rawPayload: String) {
        val trimmed = rawPayload.trim()
        if (trimmed.isBlank()) return
        val current = _uiState.value
        if (current.isLookingUp || current.isProcessingAction || current.isScannerPaused) return
        if (current.lookupResult != null) return
        lookupTicket(trimmed)
    }

    fun lookupManualCode() {
        val code = _uiState.value.manualCodeInput.trim()
        if (code.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Masukkan kode SIMAKSI atau token QR terlebih dahulu.") }
            return
        }
        lookupTicket(code)
    }

    fun lookupTicket(rawPayload: String) {
        val payload = rawPayload.trim()
        if (payload.isBlank()) return

        viewModelScope.launch {
            adminRepository.lookupTicketByQrPayload(payload).collect { result ->
                when (result) {
                    is Resource.Loading -> _uiState.update {
                        it.copy(
                            isLookingUp = true,
                            isScannerPaused = true,
                            lastScannedCode = payload,
                            errorMessage = null
                        )
                    }
                    is Resource.Success -> _uiState.update {
                        val pax = result.data.ticket.ticketQuantity.coerceAtLeast(1)
                        it.copy(
                            isLookingUp = false,
                            isScannerPaused = true,
                            lookupResult = result.data,
                            verifiedPaxCount = pax,
                            manualCodeInput = ""
                        )
                    }
                    is Resource.Error -> _uiState.update {
                        it.copy(
                            isLookingUp = false,
                            isScannerPaused = false,
                            errorMessage = result.message
                        )
                    }
                    else -> Unit
                }
            }
        }
    }

    fun incrementVerifiedPax() {
        val maxPax = _uiState.value.lookupResult?.ticket?.ticketQuantity?.coerceAtLeast(1) ?: 1
        _uiState.update { state ->
            state.copy(verifiedPaxCount = (state.verifiedPaxCount + 1).coerceAtMost(maxPax))
        }
    }

    fun decrementVerifiedPax() {
        _uiState.update { state ->
            state.copy(verifiedPaxCount = (state.verifiedPaxCount - 1).coerceAtLeast(1))
        }
    }

    fun confirmCheckIn() {
        val lookup = _uiState.value.lookupResult ?: return
        if (!lookup.isAllowedInScope) {
            _uiState.update { it.copy(errorMessage = "Tiket ini berada di luar wilayah kelola gunung Anda.") }
            return
        }
        val pax = _uiState.value.verifiedPaxCount
        viewModelScope.launch {
            adminRepository.checkInTicket(lookup.ticket, pax).collect { result ->
                when (result) {
                    is Resource.Loading -> _uiState.update { it.copy(isProcessingAction = true, errorMessage = null) }
                    is Resource.Success -> _uiState.update { state ->
                        state.copy(
                            isProcessingAction = false,
                            lookupResult = state.lookupResult?.copy(ticket = result.data),
                            successMessage = "Check-in berhasil untuk ${result.data.hikerName} ($pax pendaki). Tersinkron ke Admin!"
                        )
                    }
                    is Resource.Error -> _uiState.update {
                        it.copy(isProcessingAction = false, errorMessage = result.message)
                    }
                    else -> Unit
                }
            }
        }
    }

    fun confirmCheckOut() {
        val lookup = _uiState.value.lookupResult ?: return
        if (!lookup.isAllowedInScope) {
            _uiState.update { it.copy(errorMessage = "Tiket ini berada di luar wilayah kelola gunung Anda.") }
            return
        }
        viewModelScope.launch {
            adminRepository.checkOutTicket(lookup.ticket).collect { result ->
                when (result) {
                    is Resource.Loading -> _uiState.update { it.copy(isProcessingAction = true, errorMessage = null) }
                    is Resource.Success -> _uiState.update { state ->
                        state.copy(
                            isProcessingAction = false,
                            lookupResult = state.lookupResult?.copy(ticket = result.data),
                            successMessage = "Check-out selesai untuk ${result.data.hikerName}. Status pendakian kini Selesai!"
                        )
                    }
                    is Resource.Error -> _uiState.update {
                        it.copy(isProcessingAction = false, errorMessage = result.message)
                    }
                    else -> Unit
                }
            }
        }
    }

    fun dismissLookupResult() {
        _uiState.update {
            it.copy(
                lookupResult = null,
                isScannerPaused = false,
                isProcessingAction = false,
                lastScannedCode = ""
            )
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(successMessage = null, errorMessage = null) }
    }
}
