package com.example.gosummit.feature.auth.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@Immutable
data class ForgotPasswordUiState(
    val email: String = "",
    val emailError: String? = null,
    val resetResult: Resource<Unit> = Resource.Idle
)

class ForgotPasswordViewModel(
    private val authRepository: AuthRepository? = null
) : ViewModel() {

    private val repository: AuthRepository by lazy {
        authRepository ?: AuthRepository()
    }

    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$")

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    fun onEmailChanged(email: String) {
        _uiState.value = _uiState.value.copy(email = email, emailError = null)
    }

    fun sendResetPassword() {
        val email = _uiState.value.email.trim()

        if (email.isEmpty()) {
            _uiState.value = _uiState.value.copy(emailError = "Email wajib diisi")
            return
        }

        if (!emailRegex.matches(email)) {
            _uiState.value = _uiState.value.copy(emailError = "Format email tidak valid")
            return
        }

        viewModelScope.launch {
            repository.sendPasswordResetEmail(email).collect { resource ->
                _uiState.value = _uiState.value.copy(resetResult = resource)
            }
        }
    }

    fun resetState() {
        _uiState.value = _uiState.value.copy(resetResult = Resource.Idle)
    }
}
