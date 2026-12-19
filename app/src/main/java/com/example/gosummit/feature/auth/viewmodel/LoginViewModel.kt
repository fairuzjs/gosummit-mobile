package com.example.gosummit.feature.auth.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.AuthRepository
import com.example.gosummit.domain.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@Immutable
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val loginResult: Resource<UserProfile> = Resource.Idle,
    val authenticatedSuccessProfile: UserProfile? = null,
    val registrationSuccessNoticeEmail: String? = null
)

class LoginViewModel(
    private val authRepository: AuthRepository? = null
) : ViewModel() {

    private val repository: AuthRepository by lazy {
        authRepository ?: AuthRepository()
    }

    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$")

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChanged(email: String) {
        val currentNotice = _uiState.value.registrationSuccessNoticeEmail
        val keepNotice = currentNotice != null && email.trim().equals(currentNotice, ignoreCase = true)
        _uiState.value = _uiState.value.copy(
            email = email,
            emailError = null,
            registrationSuccessNoticeEmail = if (keepNotice) currentNotice else null
        )
    }

    fun onPasswordChanged(password: String) {
        _uiState.value = _uiState.value.copy(
            password = password,
            passwordError = null
        )
    }

    fun togglePasswordVisibility() {
        _uiState.value = _uiState.value.copy(
            isPasswordVisible = !_uiState.value.isPasswordVisible
        )
    }

    fun login() {
        val currentState = _uiState.value
        if (currentState.loginResult is Resource.Loading) return
        val email = currentState.email.trim()
        val password = currentState.password

        var isValid = true
        var emailErr: String? = null
        var passwordErr: String? = null

        if (email.isEmpty()) {
            emailErr = "Email tidak boleh kosong"
            isValid = false
        } else if (!emailRegex.matches(email)) {
            emailErr = "Format email tidak valid"
            isValid = false
        }

        if (password.isEmpty()) {
            passwordErr = "Kata sandi tidak boleh kosong"
            isValid = false
        }

        if (!isValid) {
            _uiState.value = currentState.copy(
                emailError = emailErr,
                passwordError = passwordErr
            )
            return
        }

        _uiState.value = currentState.copy(
            loginResult = Resource.Loading,
            authenticatedSuccessProfile = null
        )
        viewModelScope.launch {
            repository.login(email, password).collect { resource ->
                _uiState.value = _uiState.value.copy(
                    loginResult = resource,
                    authenticatedSuccessProfile = (resource as? Resource.Success)?.data
                        ?: _uiState.value.authenticatedSuccessProfile,
                    registrationSuccessNoticeEmail = if (resource is Resource.Success) {
                        null
                    } else {
                        _uiState.value.registrationSuccessNoticeEmail
                    }
                )
            }
        }
    }

    fun prepareForRegisteredEmail(email: String) {
        val cleanEmail = email.trim()
        _uiState.value = LoginUiState(
            email = cleanEmail,
            registrationSuccessNoticeEmail = cleanEmail.ifBlank { null }
        )
    }

    fun clearAuthenticatedSuccess() {
        _uiState.value = _uiState.value.copy(
            authenticatedSuccessProfile = null,
            loginResult = Resource.Idle
        )
    }

    fun resetLoginResultState() {
        _uiState.value = _uiState.value.copy(
            loginResult = Resource.Idle,
            registrationSuccessNoticeEmail = null
        )
    }
}
