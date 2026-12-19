package com.example.gosummit

import com.example.gosummit.feature.auth.viewmodel.ForgotPasswordViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ForgotPasswordViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun sendResetPassword_withEmptyEmail_setsEmailError() {
        val viewModel = ForgotPasswordViewModel()
        viewModel.onEmailChanged("")

        viewModel.sendResetPassword()

        val state = viewModel.uiState.value
        assertNotNull(state.emailError)
        assertEquals("Email wajib diisi", state.emailError)
    }

    @Test
    fun sendResetPassword_withInvalidEmailFormat_setsEmailError() {
        val viewModel = ForgotPasswordViewModel()
        viewModel.onEmailChanged("invalid-email-format")

        viewModel.sendResetPassword()

        val state = viewModel.uiState.value
        assertNotNull(state.emailError)
        assertEquals("Format email tidak valid", state.emailError)
    }

    @Test
    fun sendResetPassword_withValidEmail_clearsEmailError() {
        val viewModel = ForgotPasswordViewModel()
        viewModel.onEmailChanged("valid@example.com")

        viewModel.sendResetPassword()

        val state = viewModel.uiState.value
        assertNull(state.emailError)
    }
}
