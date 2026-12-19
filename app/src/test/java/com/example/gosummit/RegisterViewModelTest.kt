package com.example.gosummit

import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.AuthRepository
import com.example.gosummit.feature.auth.viewmodel.RegisterViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        AuthRepository().logout()
        AuthRepository.demoProfiles.clear()
        Dispatchers.resetMain()
    }

    @Test
    fun register_withEmptyName_setsFullNameError() {
        val viewModel = RegisterViewModel()
        viewModel.onFullNameChanged("")
        viewModel.onEmailChanged("test@example.com")
        viewModel.onPasswordChanged("123456")
        viewModel.onConfirmPasswordChanged("123456")
        viewModel.onTermsAcceptedChanged(true)

        viewModel.register()

        val state = viewModel.uiState.value
        assertNotNull(state.fullNameError)
        assertEquals("Nama lengkap wajib diisi", state.fullNameError)
    }

    @Test
    fun register_withMismatchedPasswords_setsConfirmPasswordError() {
        val viewModel = RegisterViewModel()
        viewModel.onFullNameChanged("Pendaki Nusantara")
        viewModel.onEmailChanged("test@example.com")
        viewModel.onPasswordChanged("123456")
        viewModel.onConfirmPasswordChanged("654321")
        viewModel.onTermsAcceptedChanged(true)

        viewModel.register()

        val state = viewModel.uiState.value
        assertNotNull(state.confirmPasswordError)
        assertEquals("Konfirmasi kata sandi tidak cocok", state.confirmPasswordError)
    }

    @Test
    fun register_withoutAcceptingTerms_setsTermsError() {
        val viewModel = RegisterViewModel()
        viewModel.onFullNameChanged("Pendaki Nusantara")
        viewModel.onEmailChanged("test@example.com")
        viewModel.onPasswordChanged("123456")
        viewModel.onConfirmPasswordChanged("123456")
        viewModel.onTermsAcceptedChanged(false)

        viewModel.register()

        val state = viewModel.uiState.value
        assertNotNull(state.termsError)
        assertEquals("Anda harus menyetujui syarat & kebijakan privasi", state.termsError)
    }

    @Test
    fun register_withValidInput_clearsAllValidationErrors() {
        val viewModel = RegisterViewModel()
        viewModel.onFullNameChanged("Pendaki Nusantara")
        viewModel.onEmailChanged("test@example.com")
        viewModel.onPasswordChanged("123456")
        viewModel.onConfirmPasswordChanged("123456")
        viewModel.onTermsAcceptedChanged(true)

        viewModel.register()

        val state = viewModel.uiState.value
        assertNull(state.fullNameError)
        assertNull(state.emailError)
        assertNull(state.passwordError)
        assertNull(state.confirmPasswordError)
        assertNull(state.termsError)
    }

    @Test
    fun register_withValidInput_setsSuccessProfileAndStaysSignedOut() {
        val repo = AuthRepository()
        repo.logout()
        val viewModel = RegisterViewModel()
        viewModel.onFullNameChanged("Pendaki Baru")
        viewModel.onEmailChanged("baru@gosummit.id")
        viewModel.onPasswordChanged("puncak123")
        viewModel.onConfirmPasswordChanged("puncak123")
        viewModel.onTermsAcceptedChanged(true)

        viewModel.register()

        val state = viewModel.uiState.value
        assertTrue(state.registerResult is Resource.Success)
        assertNotNull(state.registeredSuccessProfile)
        assertEquals("Pendaki Baru", state.registeredSuccessProfile?.fullName)
        assertEquals("baru@gosummit.id", state.registeredSuccessProfile?.email)
        assertFalse("Newly registered user must not auto-login before Login screen", repo.isUserLoggedIn)
        assertNull(repo.currentUid)
    }

    @Test
    fun clearAfterRegistrationSuccess_resetsAllFieldsAndSuccessState() {
        val viewModel = RegisterViewModel()
        viewModel.onFullNameChanged("Pendaki Baru")
        viewModel.onEmailChanged("baru@gosummit.id")
        viewModel.onPasswordChanged("puncak123")
        viewModel.onConfirmPasswordChanged("puncak123")
        viewModel.onTermsAcceptedChanged(true)
        viewModel.register()

        viewModel.clearAfterRegistrationSuccess()

        val state = viewModel.uiState.value
        assertEquals("", state.fullName)
        assertEquals("", state.email)
        assertEquals("", state.password)
        assertEquals("", state.confirmPassword)
        assertFalse(state.isTermsAccepted)
        assertNull(state.registeredSuccessProfile)
        assertTrue(state.registerResult is Resource.Idle)
    }
}
