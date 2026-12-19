package com.example.gosummit

import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.AuthRepository
import com.example.gosummit.feature.auth.viewmodel.LoginViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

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
    fun login_withEmptyEmail_setsEmailError() {
        val viewModel = LoginViewModel()
        viewModel.onEmailChanged("")
        viewModel.onPasswordChanged("123456")

        viewModel.login()

        val state = viewModel.uiState.value
        assertNotNull(state.emailError)
        assertEquals("Email tidak boleh kosong", state.emailError)
    }

    @Test
    fun login_withEmptyPassword_setsPasswordError() {
        val viewModel = LoginViewModel()
        viewModel.onEmailChanged("user@example.com")
        viewModel.onPasswordChanged("")

        viewModel.login()

        val state = viewModel.uiState.value
        assertNotNull(state.passwordError)
        assertEquals("Kata sandi tidak boleh kosong", state.passwordError)
    }

    @Test
    fun login_withValidInput_clearsInputErrors() {
        val viewModel = LoginViewModel()
        viewModel.onEmailChanged("user@example.com")
        viewModel.onPasswordChanged("password123")

        viewModel.login()

        val state = viewModel.uiState.value
        assertNull(state.emailError)
        assertNull(state.passwordError)
    }

    @Test
    fun prepareForRegisteredEmail_prefillsEmailClearsPasswordAndSetsNotice() {
        val viewModel = LoginViewModel()
        viewModel.onEmailChanged("lama@example.com")
        viewModel.onPasswordChanged("oldpass")

        viewModel.prepareForRegisteredEmail("  baru@gosummit.id  ")

        val state = viewModel.uiState.value
        assertEquals("baru@gosummit.id", state.email)
        assertEquals("", state.password)
        assertEquals("baru@gosummit.id", state.registrationSuccessNoticeEmail)
        assertNull(state.authenticatedSuccessProfile)
        assertTrue(state.loginResult is Resource.Idle)
    }

    @Test
    fun login_withValidInput_setsAuthenticatedProfileAndClearsNotice() {
        val viewModel = LoginViewModel()
        viewModel.prepareForRegisteredEmail("baru@gosummit.id")
        viewModel.onPasswordChanged("password123")

        viewModel.login()

        val state = viewModel.uiState.value
        assertTrue(state.loginResult is Resource.Success)
        assertNotNull(state.authenticatedSuccessProfile)
        assertEquals("baru@gosummit.id", state.authenticatedSuccessProfile?.email)
        assertNull(state.registrationSuccessNoticeEmail)
        assertTrue(AuthRepository().isUserLoggedIn)

        viewModel.clearAuthenticatedSuccess()
        val cleared = viewModel.uiState.value
        assertNull(cleared.authenticatedSuccessProfile)
        assertTrue(cleared.loginResult is Resource.Idle)
    }
}
