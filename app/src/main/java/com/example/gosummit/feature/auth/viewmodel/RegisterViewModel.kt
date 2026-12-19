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
data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isTermsAccepted: Boolean = false,
    val fullNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val termsError: String? = null,
    val registerResult: Resource<UserProfile> = Resource.Idle,
    val registeredSuccessProfile: UserProfile? = null
)

class RegisterViewModel(
    private val authRepository: AuthRepository? = null
) : ViewModel() {

    private val repository: AuthRepository by lazy {
        authRepository ?: AuthRepository()
    }

    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$")

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onFullNameChanged(fullName: String) {
        _uiState.value = _uiState.value.copy(fullName = fullName, fullNameError = null)
    }

    fun onEmailChanged(email: String) {
        _uiState.value = _uiState.value.copy(email = email, emailError = null)
    }

    fun onPasswordChanged(password: String) {
        _uiState.value = _uiState.value.copy(password = password, passwordError = null)
    }

    fun onConfirmPasswordChanged(confirmPassword: String) {
        _uiState.value = _uiState.value.copy(confirmPassword = confirmPassword, confirmPasswordError = null)
    }

    fun togglePasswordVisibility() {
        _uiState.value = _uiState.value.copy(isPasswordVisible = !_uiState.value.isPasswordVisible)
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.value = _uiState.value.copy(isConfirmPasswordVisible = !_uiState.value.isConfirmPasswordVisible)
    }

    fun onTermsAcceptedChanged(accepted: Boolean) {
        _uiState.value = _uiState.value.copy(isTermsAccepted = accepted, termsError = null)
    }

    fun register() {
        val state = _uiState.value
        if (state.registerResult is Resource.Loading) return
        val fullName = state.fullName.trim()
        val email = state.email.trim()
        val password = state.password
        val confirmPassword = state.confirmPassword

        var isValid = true
        var nameErr: String? = null
        var emailErr: String? = null
        var passErr: String? = null
        var confirmPassErr: String? = null
        var termsErr: String? = null

        if (fullName.isEmpty()) {
            nameErr = "Nama lengkap wajib diisi"
            isValid = false
        }

        if (email.isEmpty()) {
            emailErr = "Email wajib diisi"
            isValid = false
        } else if (!emailRegex.matches(email)) {
            emailErr = "Format email tidak valid"
            isValid = false
        }

        if (password.isEmpty()) {
            passErr = "Kata sandi wajib diisi"
            isValid = false
        } else if (password.length < 6) {
            passErr = "Kata sandi minimal 6 karakter"
            isValid = false
        }

        if (confirmPassword.isEmpty()) {
            confirmPassErr = "Konfirmasi kata sandi wajib diisi"
            isValid = false
        } else if (confirmPassword != password) {
            confirmPassErr = "Konfirmasi kata sandi tidak cocok"
            isValid = false
        }

        if (!state.isTermsAccepted) {
            termsErr = "Anda harus menyetujui syarat & kebijakan privasi"
            isValid = false
        }

        if (!isValid) {
            _uiState.value = state.copy(
                fullNameError = nameErr,
                emailError = emailErr,
                passwordError = passErr,
                confirmPasswordError = confirmPassErr,
                termsError = termsErr
            )
            return
        }

        _uiState.value = state.copy(registerResult = Resource.Loading, registeredSuccessProfile = null)
        viewModelScope.launch {
            repository.register(fullName, email, password).collect { resource ->
                _uiState.value = _uiState.value.copy(
                    registerResult = resource,
                    registeredSuccessProfile = (resource as? Resource.Success)?.data
                        ?: _uiState.value.registeredSuccessProfile
                )
            }
        }
    }

    fun resetRegisterResultState() {
        _uiState.value = _uiState.value.copy(registerResult = Resource.Idle)
    }

    fun clearAfterRegistrationSuccess() {
        _uiState.value = RegisterUiState()
    }
}
