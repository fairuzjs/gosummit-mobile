package com.example.gosummit.feature.admin.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.AdminRepository
import com.example.gosummit.data.repository.AuthRepository
import com.example.gosummit.domain.model.AdminAuditLog
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.UserDeleteImpact
import com.example.gosummit.domain.model.UserProfile
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class AdminUserListUiState(
    val users: List<UserProfile> = emptyList(),
    val filteredUsers: List<UserProfile> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: String = "all",
    val currentAdminUid: String = "",
    val isLoading: Boolean = false,
    val auditLogs: List<AdminAuditLog> = emptyList(),
    val isAuditSheetOpen: Boolean = false,
    val isLoadingAudit: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val totalCount: Int get() = users.size
    val activeCount: Int get() = users.count { it.isAccountActive }
    val bannedCount: Int get() = users.count { it.isAccountBanned && !it.isAccountDeleted }
    val deletedCount: Int get() = users.count { it.isAccountDeleted }
    val basecampCount: Int get() = users.count { it.isBasecampManager && !it.isAccountDeleted }
    val adminCount: Int get() = users.count { it.isAdmin && !it.isAccountDeleted }
}

@Immutable
data class AdminUserDetailUiState(
    val user: UserProfile? = null,
    val userBookings: List<Booking> = emptyList(),
    val availableMountains: List<Mountain> = emptyList(),
    val selectedBookingDetail: Booking? = null,
    val currentAdminUid: String = "",
    val isLoadingUser: Boolean = false,
    val isLoadingBookings: Boolean = false,
    val isActionLoading: Boolean = false,
    val isInspectingDelete: Boolean = false,
    val showRoleAssignSheet: Boolean = false,
    val userToBan: UserProfile? = null,
    val userToUnban: UserProfile? = null,
    val userToDelete: UserProfile? = null,
    val userDeleteImpact: UserDeleteImpact? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val isSelfAccount: Boolean get() = user != null && currentAdminUid.isNotBlank() && user.uid == currentAdminUid
    val totalBookings: Int get() = userBookings.size
    val activeBookingsCount: Int
        get() {
            val now = System.currentTimeMillis()
            return userBookings.count {
                val eff = it.resolveEffectiveStatus(now)
                eff == "pending_payment" || eff == "confirmed"
            }
        }
    val completedBookingsCount: Int
        get() {
            val now = System.currentTimeMillis()
            return userBookings.count { it.resolveEffectiveStatus(now) == "completed" }
        }
    val totalSpent: Double
        get() {
            val now = System.currentTimeMillis()
            return userBookings.filter {
                val eff = it.resolveEffectiveStatus(now)
                eff == "confirmed" || eff == "completed"
            }.sumOf { it.totalAmount }
        }
}

class AdminUserViewModel(
    private val adminRepository: AdminRepository = AdminRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _listState = MutableStateFlow(
        AdminUserListUiState(currentAdminUid = authRepository.currentUid.orEmpty())
    )
    val listState: StateFlow<AdminUserListUiState> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow(
        AdminUserDetailUiState(currentAdminUid = authRepository.currentUid.orEmpty())
    )
    val detailState: StateFlow<AdminUserDetailUiState> = _detailState.asStateFlow()

    private var usersJob: Job? = null
    private var detailUserJob: Job? = null
    private var detailBookingsJob: Job? = null
    private var detailMountainsJob: Job? = null
    private var auditJob: Job? = null

    init {
        loadUsers()
    }

    fun loadUsers() {
        usersJob?.cancel()
        val adminUid = authRepository.currentUid.orEmpty()
        _listState.update { it.copy(currentAdminUid = adminUid) }
        usersJob = viewModelScope.launch {
            adminRepository.getAllUsersAdmin().collect { resource ->
                when (resource) {
                    is Resource.Loading -> _listState.update { it.copy(isLoading = true, errorMessage = null) }
                    is Resource.Success -> {
                        val list = resource.data
                        _listState.update { state ->
                            state.copy(
                                users = list,
                                filteredUsers = applyUserFilters(list, state.searchQuery, state.selectedFilter),
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                    }
                    is Resource.Error -> _listState.update {
                        it.copy(isLoading = false, errorMessage = resource.message)
                    }
                    else -> Unit
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _listState.update { state ->
            state.copy(
                searchQuery = query,
                filteredUsers = applyUserFilters(state.users, query, state.selectedFilter)
            )
        }
    }

    fun onFilterChanged(filter: String) {
        _listState.update { state ->
            state.copy(
                selectedFilter = filter,
                filteredUsers = applyUserFilters(state.users, state.searchQuery, filter)
            )
        }
    }

    fun openAuditSheet() {
        _listState.update { it.copy(isAuditSheetOpen = true) }
        auditJob?.cancel()
        auditJob = viewModelScope.launch {
            adminRepository.getAdminAuditLogs(100).collect { resource ->
                when (resource) {
                    is Resource.Loading -> _listState.update { it.copy(isLoadingAudit = true) }
                    is Resource.Success -> _listState.update {
                        it.copy(auditLogs = resource.data, isLoadingAudit = false)
                    }
                    is Resource.Error -> _listState.update {
                        it.copy(isLoadingAudit = false, errorMessage = resource.message)
                    }
                    else -> Unit
                }
            }
        }
    }

    fun closeAuditSheet() {
        _listState.update { it.copy(isAuditSheetOpen = false) }
    }

    fun clearListFeedback() {
        _listState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun loadUserDetail(userId: String) {
        detailUserJob?.cancel()
        detailBookingsJob?.cancel()
        detailMountainsJob?.cancel()
        val adminUid = authRepository.currentUid.orEmpty()
        _detailState.update {
            it.copy(
                currentAdminUid = adminUid,
                isLoadingUser = true,
                isLoadingBookings = true,
                selectedBookingDetail = null,
                showRoleAssignSheet = false,
                userToBan = null,
                userToUnban = null,
                userToDelete = null,
                userDeleteImpact = null,
                errorMessage = null
            )
        }

        detailMountainsJob = viewModelScope.launch {
            adminRepository.getAllMountains().collect { resource ->
                if (resource is Resource.Success) {
                    _detailState.update { it.copy(availableMountains = resource.data) }
                }
            }
        }

        detailUserJob = viewModelScope.launch {
            adminRepository.getUserByIdAdmin(userId).collect { resource ->
                when (resource) {
                    is Resource.Loading -> _detailState.update { it.copy(isLoadingUser = true) }
                    is Resource.Success -> _detailState.update {
                        it.copy(user = resource.data, isLoadingUser = false)
                    }
                    is Resource.Error -> _detailState.update {
                        it.copy(isLoadingUser = false, errorMessage = resource.message)
                    }
                    else -> Unit
                }
            }
        }

        detailBookingsJob = viewModelScope.launch {
            adminRepository.getBookingsForUserAdmin(userId).collect { resource ->
                when (resource) {
                    is Resource.Loading -> _detailState.update { it.copy(isLoadingBookings = true) }
                    is Resource.Success -> _detailState.update { state ->
                        val updatedDetail = state.selectedBookingDetail?.let { curr ->
                            resource.data.find { it.id == curr.id }
                        }
                        state.copy(
                            userBookings = resource.data,
                            selectedBookingDetail = updatedDetail,
                            isLoadingBookings = false
                        )
                    }
                    is Resource.Error -> _detailState.update {
                        it.copy(isLoadingBookings = false, errorMessage = resource.message)
                    }
                    else -> Unit
                }
            }
        }
    }

    fun selectBookingDetail(booking: Booking) {
        _detailState.update { it.copy(selectedBookingDetail = booking) }
    }

    fun dismissBookingDetail() {
        _detailState.update { it.copy(selectedBookingDetail = null) }
    }

    fun promptBanUser(user: UserProfile) {
        if (user.uid == _detailState.value.currentAdminUid) {
            _detailState.update { it.copy(errorMessage = "Anda tidak dapat membanned akun Anda sendiri.") }
            return
        }
        if (user.isAccountDeleted) {
            _detailState.update { it.copy(errorMessage = "Akun yang sudah dihapus tidak dapat dibanned.") }
            return
        }
        _detailState.update { it.copy(userToBan = user) }
    }

    fun dismissBanDialog() {
        _detailState.update { it.copy(userToBan = null) }
    }

    fun executeBanUser(reason: String) {
        val target = _detailState.value.userToBan ?: return
        viewModelScope.launch {
            adminRepository.banUser(target, reason).collect { resource ->
                when (resource) {
                    is Resource.Loading -> _detailState.update { it.copy(isActionLoading = true) }
                    is Resource.Success -> _detailState.update {
                        it.copy(
                            user = resource.data,
                            isActionLoading = false,
                            userToBan = null,
                            successMessage = "Akun ${target.fullName.ifBlank { target.email }} berhasil dibanned."
                        )
                    }
                    is Resource.Error -> _detailState.update {
                        it.copy(isActionLoading = false, errorMessage = resource.message)
                    }
                    else -> Unit
                }
            }
        }
    }

    fun promptUnbanUser(user: UserProfile) {
        if (user.isAccountDeleted) {
            _detailState.update { it.copy(errorMessage = "Akun yang sudah dihapus tidak dapat dibuka kembali.") }
            return
        }
        _detailState.update { it.copy(userToUnban = user) }
    }

    fun dismissUnbanDialog() {
        _detailState.update { it.copy(userToUnban = null) }
    }

    fun executeUnbanUser(reason: String = "Ban dicabut oleh administrator") {
        val target = _detailState.value.userToUnban ?: return
        viewModelScope.launch {
            adminRepository.unbanUser(target, reason).collect { resource ->
                when (resource) {
                    is Resource.Loading -> _detailState.update { it.copy(isActionLoading = true) }
                    is Resource.Success -> _detailState.update {
                        it.copy(
                            user = resource.data,
                            isActionLoading = false,
                            userToUnban = null,
                            successMessage = "Ban akun ${target.fullName.ifBlank { target.email }} berhasil dicabut."
                        )
                    }
                    is Resource.Error -> _detailState.update {
                        it.copy(isActionLoading = false, errorMessage = resource.message)
                    }
                    else -> Unit
                }
            }
        }
    }

    fun promptDeleteUser(user: UserProfile) {
        if (user.uid == _detailState.value.currentAdminUid) {
            _detailState.update { it.copy(errorMessage = "Anda tidak dapat menghapus akun Anda sendiri.") }
            return
        }
        if (user.isAccountDeleted) {
            _detailState.update { it.copy(errorMessage = "Akun ini sudah dihapus sebelumnya.") }
            return
        }
        _detailState.update {
            it.copy(
                userToDelete = user,
                userDeleteImpact = null,
                isInspectingDelete = true
            )
        }
        viewModelScope.launch {
            when (val impact = adminRepository.inspectUserDeletion(user.uid)) {
                is Resource.Success -> _detailState.update {
                    it.copy(userDeleteImpact = impact.data, isInspectingDelete = false)
                }
                is Resource.Error -> _detailState.update {
                    it.copy(isInspectingDelete = false, errorMessage = impact.message)
                }
                else -> Unit
            }
        }
    }

    fun dismissDeleteDialog() {
        _detailState.update {
            it.copy(
                userToDelete = null,
                userDeleteImpact = null,
                isInspectingDelete = false
            )
        }
    }

    fun executeDeleteUser(cancelActiveBookings: Boolean, reason: String) {
        val target = _detailState.value.userToDelete ?: return
        viewModelScope.launch {
            adminRepository.deleteUserSafely(target, cancelActiveBookings, reason).collect { resource ->
                when (resource) {
                    is Resource.Loading -> _detailState.update { it.copy(isActionLoading = true) }
                    is Resource.Success -> _detailState.update {
                        it.copy(
                            isActionLoading = false,
                            userToDelete = null,
                            userDeleteImpact = null,
                            successMessage = "Akun ${target.fullName.ifBlank { target.email }} berhasil dihapus dengan aman."
                        )
                    }
                    is Resource.Error -> _detailState.update {
                        it.copy(isActionLoading = false, errorMessage = resource.message)
                    }
                    else -> Unit
                }
            }
        }
    }

    fun openRoleAssignSheet() {
        val target = _detailState.value.user ?: return
        if (target.uid == _detailState.value.currentAdminUid) {
            _detailState.update { it.copy(errorMessage = "Anda tidak dapat mengubah peran akun Anda sendiri.") }
            return
        }
        if (target.isAdmin) {
            _detailState.update { it.copy(errorMessage = "Peran administrator pusat tidak dapat diubah dari panel ini.") }
            return
        }
        if (!target.isAccountActive) {
            _detailState.update { it.copy(errorMessage = "Akun harus aktif sebelum ditugaskan sebagai Pengelola Basecamp.") }
            return
        }
        _detailState.update { it.copy(showRoleAssignSheet = true) }
    }

    fun dismissRoleAssignSheet() {
        _detailState.update { it.copy(showRoleAssignSheet = false) }
    }

    fun executeAssignRole(
        newRole: String,
        managedMountainIds: List<String>,
        reason: String = ""
    ) {
        val target = _detailState.value.user ?: return
        viewModelScope.launch {
            adminRepository.assignUserRoleAndBasecamp(
                targetUser = target,
                newRole = newRole,
                managedMountainIds = managedMountainIds,
                reason = reason
            ).collect { resource ->
                when (resource) {
                    is Resource.Loading -> _detailState.update { it.copy(isActionLoading = true) }
                    is Resource.Success -> {
                        val updated = resource.data
                        val label = if (updated.isBasecampManager) {
                            "${target.fullName.ifBlank { target.email }} kini bertugas sebagai Pengelola Basecamp (${updated.managedMountainIds.size} gunung)."
                        } else {
                            "Peran ${target.fullName.ifBlank { target.email }} dikembalikan menjadi Pendaki."
                        }
                        _detailState.update {
                            it.copy(
                                user = updated,
                                isActionLoading = false,
                                showRoleAssignSheet = false,
                                successMessage = label
                            )
                        }
                    }
                    is Resource.Error -> _detailState.update {
                        it.copy(isActionLoading = false, errorMessage = resource.message)
                    }
                    else -> Unit
                }
            }
        }
    }

    fun clearDetailFeedback() {
        _detailState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    private fun applyUserFilters(
        list: List<UserProfile>,
        query: String,
        filter: String
    ): List<UserProfile> {
        var result = list
        when (filter) {
            "active" -> result = result.filter { it.isAccountActive }
            "banned" -> result = result.filter { it.isAccountBanned && !it.isAccountDeleted }
            "deleted" -> result = result.filter { it.isAccountDeleted }
            "basecamp_manager" -> result = result.filter { it.isBasecampManager && !it.isAccountDeleted }
            "admin" -> result = result.filter { it.isAdmin && !it.isAccountDeleted }
        }
        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            result = result.filter { u ->
                u.fullName.lowercase().contains(q) ||
                    u.email.lowercase().contains(q) ||
                    u.phoneNumber.lowercase().contains(q) ||
                    u.uid.lowercase().contains(q)
            }
        }
        return result
    }
}

