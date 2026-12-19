package com.example.gosummit.feature.tickets.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.BookingRepository
import com.example.gosummit.data.repository.MountainRepository
import com.example.gosummit.data.repository.PaymentRepository
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.OriginPostCatalog
import com.example.gosummit.domain.model.ResolvedOriginPost
import com.example.gosummit.domain.model.Ticket
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@Immutable
data class TicketDetailUiState(
    val ticketResult: Resource<Ticket> = Resource.Loading,
    val mountain: Mountain? = null,
    val customOriginOverride: ResolvedOriginPost? = null,
    val isUpdatingOriginPost: Boolean = false
)

class TicketDetailViewModel(
    private val paymentRepository: PaymentRepository? = null,
    private val mountainRepository: MountainRepository? = null,
    private val bookingRepository: BookingRepository? = null
) : ViewModel() {

    private val paymentRepo by lazy { paymentRepository ?: PaymentRepository() }
    private val mountainRepo by lazy { mountainRepository ?: MountainRepository() }
    private val bookingRepo by lazy { bookingRepository ?: BookingRepository() }

    private val _uiState = MutableStateFlow(TicketDetailUiState())
    val uiState: StateFlow<TicketDetailUiState> = _uiState.asStateFlow()

    private var loadedMountainKey: String? = null
    private var loadTicketJob: Job? = null

    fun loadTicket(ticketOrBookingId: String) {
        loadTicketJob?.cancel()
        loadTicketJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(ticketResult = Resource.Loading)
            paymentRepo.getTicketById(ticketOrBookingId).collect { res ->
                handleTicketEmission(res)
            }
        }
    }

    fun loadTicketByBookingId(bookingId: String) {
        loadTicketJob?.cancel()
        loadTicketJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(ticketResult = Resource.Loading)
            paymentRepo.getTicketByBookingId(bookingId).collect { res ->
                handleTicketEmission(res)
            }
        }
    }

    private fun handleTicketEmission(res: Resource<Ticket>) {
        if (res is Resource.Success) {
            val incoming = res.data
            val override = _uiState.value.customOriginOverride
            val merged = if (incoming.originPostName.isBlank() && override != null) {
                incoming.copy(
                    originPostCode = override.code,
                    originPostName = override.name,
                    originGate = override.gate
                )
            } else {
                incoming
            }
            _uiState.value = _uiState.value.copy(ticketResult = Resource.Success(merged))
            fetchMountainContextIfNeeded(merged.mountainId, merged.mountainName)
        } else {
            _uiState.value = _uiState.value.copy(ticketResult = res)
        }
    }

    private fun fetchMountainContextIfNeeded(mountainId: String, mountainName: String) {
        val key = mountainId.ifBlank { mountainName }
        if (key.isBlank() || loadedMountainKey == key) return
        loadedMountainKey = key

        val staticMatch = try {
            mountainRepo.getStaticMountainsFallback().firstOrNull { m ->
                (mountainId.isNotBlank() && m.id == mountainId) ||
                    (mountainName.isNotBlank() && m.name.equals(mountainName, ignoreCase = true))
            }
        } catch (_: Throwable) {
            null
        }
        if (staticMatch != null) {
            _uiState.value = _uiState.value.copy(mountain = staticMatch)
        }

        if (mountainId.isNotBlank()) {
            viewModelScope.launch {
                try {
                    mountainRepo.getMountainById(mountainId).collect { mRes ->
                        if (mRes is Resource.Success) {
                            _uiState.value = _uiState.value.copy(mountain = mRes.data)
                        }
                    }
                } catch (_: Throwable) {
                    // Static fallback already applied if available
                }
            }
        }
    }

    fun applyCachedOriginPost(cachedPost: ResolvedOriginPost) {
        val currentState = _uiState.value
        val currentTicket = (currentState.ticketResult as? Resource.Success)?.data
        val updatedTicket = if (currentTicket != null && currentTicket.originPostName.isBlank()) {
            currentTicket.copy(
                originPostCode = cachedPost.code,
                originPostName = cachedPost.name,
                originGate = cachedPost.gate
            )
        } else {
            currentTicket
        }
        _uiState.value = currentState.copy(
            customOriginOverride = cachedPost,
            ticketResult = if (updatedTicket != null) Resource.Success(updatedTicket) else currentState.ticketResult
        )
    }

    fun updateOriginPost(
        rawCode: String,
        rawName: String,
        rawGate: String,
        onCompleted: (ResolvedOriginPost) -> Unit = {}
    ) {
        val currentTicket = (_uiState.value.ticketResult as? Resource.Success)?.data ?: return
        val mountain = _uiState.value.mountain
        val resolved = OriginPostCatalog.resolveOriginPost(
            mountainName = currentTicket.mountainName,
            storedCode = rawCode.trim().ifBlank { OriginPostCatalog.suggestThreeLetterCode(rawName) },
            storedName = rawName.trim(),
            storedGate = rawGate.trim().ifBlank { "POSKO 01" },
            mountainLocation = mountain?.location.orEmpty()
        )

        val updatedTicket = currentTicket.copy(
            originPostCode = resolved.code,
            originPostName = resolved.name,
            originGate = resolved.gate,
            updatedAt = System.currentTimeMillis()
        )

        _uiState.value = _uiState.value.copy(
            ticketResult = Resource.Success(updatedTicket),
            customOriginOverride = resolved,
            isUpdatingOriginPost = true
        )

        viewModelScope.launch {
            try {
                paymentRepo.updateTicketOriginPost(
                    ticketId = updatedTicket.id,
                    bookingId = updatedTicket.bookingId,
                    code = resolved.code,
                    name = resolved.name,
                    gate = resolved.gate
                )
                bookingRepo.updateOriginPost(
                    bookingId = updatedTicket.bookingId,
                    code = resolved.code,
                    name = resolved.name,
                    gate = resolved.gate
                )
            } catch (_: Throwable) {
                // Local override & UI state still remain applied cleanly
            } finally {
                _uiState.value = _uiState.value.copy(isUpdatingOriginPost = false)
                onCompleted(resolved)
            }
        }
    }
}
