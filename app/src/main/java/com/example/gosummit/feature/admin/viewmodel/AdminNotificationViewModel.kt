package com.example.gosummit.feature.admin.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.NotificationRepository
import com.example.gosummit.domain.model.AppNotification
import com.example.gosummit.domain.model.NotificationSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class AdminNotificationUiState(
    val title: String = "",
    val message: String = "",
    val category: String = "promo", // "promo", "announcement", "weather", "mountain"
    val settings: NotificationSettings = NotificationSettings(),
    val notifications: List<AppNotification> = emptyList(),
    val isLoading: Boolean = false,
    val isSending: Boolean = false,
    val isSavingSettings: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

class AdminNotificationViewModel(
    private val notificationRepository: NotificationRepository = NotificationRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminNotificationUiState())
    val uiState: StateFlow<AdminNotificationUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            launch {
                notificationRepository.getNotifications().collect { res ->
                    when (res) {
                        is Resource.Success -> {
                            _uiState.update { it.copy(notifications = res.data, isLoading = false) }
                        }
                        is Resource.Error -> {
                            _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                        }
                        is Resource.Loading -> Unit
                        else -> Unit
                    }
                }
            }
            launch {
                notificationRepository.getNotificationSettings().collect { res ->
                    if (res is Resource.Success) {
                        _uiState.update { it.copy(settings = res.data) }
                    }
                }
            }
        }
    }

    fun onTitleChange(newTitle: String) {
        _uiState.update { it.copy(title = newTitle, errorMessage = null) }
    }

    fun onMessageChange(newMessage: String) {
        _uiState.update { it.copy(message = newMessage, errorMessage = null) }
    }

    fun onCategoryChange(newCategory: String) {
        _uiState.update { it.copy(category = newCategory) }
    }

    fun sendBroadcast() {
        val state = _uiState.value
        val titleTrimmed = state.title.trim()
        val messageTrimmed = state.message.trim()

        if (titleTrimmed.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Judul notifikasi siaran tidak boleh kosong.") }
            return
        }
        if (messageTrimmed.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Isi pesan notifikasi tidak boleh kosong.") }
            return
        }

        val notification = AppNotification(
            title = titleTrimmed,
            message = messageTrimmed,
            type = state.category,
            targetType = "all",
            createdAt = System.currentTimeMillis()
        )

        viewModelScope.launch {
            notificationRepository.sendNotification(notification).collect { res ->
                when (res) {
                    is Resource.Loading -> _uiState.update { it.copy(isSending = true) }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isSending = false,
                                title = "",
                                message = "",
                                successMessage = "Notifikasi siaran berhasil dikirim ke seluruh pendaki!"
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update { it.copy(isSending = false, errorMessage = res.message) }
                    }
                    else -> Unit
                }
            }
        }
    }

    fun updateSetting(
        autoNotifyNewMountain: Boolean = _uiState.value.settings.autoNotifyNewMountain,
        autoNotifyNewSchedule: Boolean = _uiState.value.settings.autoNotifyNewSchedule,
        autoNotifyPriceChange: Boolean = _uiState.value.settings.autoNotifyPriceChange,
        autoNotifyTicketConfirmed: Boolean = _uiState.value.settings.autoNotifyTicketConfirmed
    ) {
        val newSettings = _uiState.value.settings.copy(
            autoNotifyNewMountain = autoNotifyNewMountain,
            autoNotifyNewSchedule = autoNotifyNewSchedule,
            autoNotifyPriceChange = autoNotifyPriceChange,
            autoNotifyTicketConfirmed = autoNotifyTicketConfirmed,
            updatedAt = System.currentTimeMillis()
        )
        _uiState.update { it.copy(settings = newSettings) }

        viewModelScope.launch {
            notificationRepository.saveNotificationSettings(newSettings).collect { res ->
                when (res) {
                    is Resource.Loading -> _uiState.update { it.copy(isSavingSettings = true) }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isSavingSettings = false,
                                successMessage = "Pengaturan otomatisasi notifikasi berhasil disimpan."
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update { it.copy(isSavingSettings = false, errorMessage = res.message) }
                    }
                    else -> Unit
                }
            }
        }
    }

    fun deleteNotification(id: String) {
        viewModelScope.launch {
            notificationRepository.deleteNotificationByAdmin(id).collect { res ->
                when (res) {
                    is Resource.Loading -> _uiState.update { it.copy(isLoading = true) }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                successMessage = "Notifikasi berhasil dihapus dari sistem."
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                    }
                    else -> Unit
                }
            }
        }
    }

    fun dismissMessages() {
        _uiState.update { it.copy(successMessage = null, errorMessage = null) }
    }
}
