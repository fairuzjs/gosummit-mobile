package com.example.gosummit

import com.example.gosummit.feature.booking.viewmodel.BookingViewModel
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
class BookingViewModelTest {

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
    fun submitBooking_withEmptyHikerName_setsNameError() {
        val viewModel = BookingViewModel()
        viewModel.onHikerNameChanged("")
        viewModel.onHikerIdNumberChanged("3301123456789012")
        viewModel.onHikerPhoneChanged("081234567890")
        viewModel.onHikerEmailChanged("test@example.com")
        viewModel.onEmergencyContactNameChanged("Budi")
        viewModel.onEmergencyContactPhoneChanged("081299998888")
        viewModel.onTermsAcceptedChanged(true)

        viewModel.submitBooking()

        val state = viewModel.uiState.value
        assertNotNull(state.hikerNameError)
        assertEquals("Nama pendaki wajib diisi", state.hikerNameError)
    }

    @Test
    fun submitBooking_withInvalidNIKLength_setsIdNumberError() {
        val viewModel = BookingViewModel()
        viewModel.onHikerNameChanged("Pendaki Nusantara")
        viewModel.onHikerIdNumberChanged("12345") // Only 5 digits
        viewModel.onHikerPhoneChanged("081234567890")
        viewModel.onHikerEmailChanged("test@example.com")
        viewModel.onEmergencyContactNameChanged("Budi")
        viewModel.onEmergencyContactPhoneChanged("081299998888")
        viewModel.onTermsAcceptedChanged(true)

        viewModel.submitBooking()

        val state = viewModel.uiState.value
        assertNotNull(state.hikerIdNumberError)
        assertEquals("NIK harus terdiri dari 16 digit angka", state.hikerIdNumberError)
    }

    @Test
    fun submitBooking_withEmptyEmergencyContact_setsEmergencyError() {
        val viewModel = BookingViewModel()
        viewModel.onHikerNameChanged("Pendaki Nusantara")
        viewModel.onHikerIdNumberChanged("3301123456789012")
        viewModel.onHikerPhoneChanged("081234567890")
        viewModel.onHikerEmailChanged("test@example.com")
        viewModel.onEmergencyContactNameChanged("")
        viewModel.onEmergencyContactPhoneChanged("081299998888")
        viewModel.onTermsAcceptedChanged(true)

        viewModel.submitBooking()

        val state = viewModel.uiState.value
        assertNotNull(state.emergencyContactNameError)
        assertEquals("Nama kontak darurat wajib diisi", state.emergencyContactNameError)
    }

    @Test
    fun submitBooking_withoutTermsAccepted_setsTermsError() {
        val viewModel = BookingViewModel()
        viewModel.onHikerNameChanged("Pendaki Nusantara")
        viewModel.onHikerIdNumberChanged("3301123456789012")
        viewModel.onHikerPhoneChanged("081234567890")
        viewModel.onHikerEmailChanged("test@example.com")
        viewModel.onEmergencyContactNameChanged("Budi")
        viewModel.onEmergencyContactPhoneChanged("081299998888")
        viewModel.onTermsAcceptedChanged(false)

        viewModel.submitBooking()

        val state = viewModel.uiState.value
        assertNotNull(state.termsError)
        assertEquals("Anda harus menyetujui aturan dan persyaratan pendakian", state.termsError)
    }

    @Test
    fun submitBooking_withValidInput_clearsValidationErrors() {
        val viewModel = BookingViewModel()
        viewModel.onHikerNameChanged("Pendaki Nusantara")
        viewModel.onHikerIdNumberChanged("3301123456789012")
        viewModel.onHikerPhoneChanged("081234567890")
        viewModel.onHikerEmailChanged("test@example.com")
        viewModel.onEmergencyContactNameChanged("Budi")
        viewModel.onEmergencyContactPhoneChanged("081299998888")
        viewModel.onTermsAcceptedChanged(true)

        viewModel.submitBooking()

        val state = viewModel.uiState.value
        assertNull(state.hikerNameError)
        assertNull(state.hikerIdNumberError)
        assertNull(state.hikerPhoneError)
        assertNull(state.hikerEmailError)
        assertNull(state.emergencyContactNameError)
        assertNull(state.emergencyContactPhoneError)
        assertNull(state.termsError)
    }
}
