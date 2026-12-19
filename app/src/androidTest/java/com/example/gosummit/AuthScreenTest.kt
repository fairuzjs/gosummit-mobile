package com.example.gosummit

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.AuthRepository
import com.example.gosummit.data.repository.BookingRepository
import com.example.gosummit.domain.model.UserProfile
import com.example.gosummit.feature.auth.ui.LoginScreen
import com.example.gosummit.feature.auth.viewmodel.LoginViewModel
import com.example.gosummit.feature.auth.viewmodel.RegisterViewModel
import com.example.gosummit.ui.theme.GoSummitTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Exercises mode continuity and inline legal links without a network or a real account. */
@RunWith(AndroidJUnit4::class)
class AuthScreenTest {
    @get:Rule val compose = createComposeRule()
    private val login = LoginViewModel()
    private val register = RegisterViewModel()

    @Before
    fun resetRepositories() {
        AuthRepository().logout()
        AuthRepository.demoProfiles.clear()
        BookingRepository.demoBookings.clear()
    }

    @After
    fun tearDownRepositories() {
        AuthRepository().logout()
        AuthRepository.demoProfiles.clear()
        BookingRepository.demoBookings.clear()
    }

    @Test fun switchModesRetainsInputAndBrandAndValidatesPasswords() {
        showScreen()
        compose.onNodeWithText("Masuk Akun").assertIsSelected()
        val brand = compose.onNodeWithTag("auth-brand").fetchSemanticsNode().boundsInRoot
        compose.onNodeWithContentDescription("Email").performTextInput("pendaki@example.com")
        hideKeyboard()
        screenshot("login")
        compose.onNodeWithText("Daftar Baru").performClick().assertIsSelected()
        assertEquals(brand, compose.onNodeWithTag("auth-brand").fetchSemanticsNode().boundsInRoot)
        compose.runOnIdle {
            register.onFullNameChanged("Danendra Fairuz")
            register.onEmailChanged("pendaki@example.com")
            register.onPasswordChanged("puncak123")
            register.onConfirmPasswordChanged("puncak12")
        }
        compose.onNodeWithText("✓ Min. 6 karakter").assertExists()
        compose.onNodeWithText("Belum cocok").assertExists()
        compose.runOnIdle { register.onConfirmPasswordChanged("puncak123") }
        compose.onNodeWithText("✓ Cocok").assertExists()
        compose.onNodeWithContentDescription("Tampilkan Kata sandi").performClick()
        compose.runOnIdle { assertTrue(register.uiState.value.isPasswordVisible) }
        compose.onNodeWithContentDescription("Sembunyikan Kata sandi").performClick()
        screenshot("register-top")
        scrollTo("Buat akun")
        screenshot("register-bottom")
        scrollTo("Daftar Baru")
        compose.onNodeWithText("Masuk Akun").performClick()
        compose.onNodeWithContentDescription("Email").assertTextContains("pendaki@example.com")
        compose.onNodeWithText("Daftar Baru").performClick()
        compose.onNodeWithContentDescription("Nama lengkap").assertTextContains("Danendra Fairuz")
    }

    @Test fun inlineLinksOpenDocumentsWithoutChangingConsentAndGuestWorks() {
        var guestEntered = false
        var forgotOpened = false
        showScreen(onSuccess = { guestEntered = true }, onForgot = { forgotOpened = true })
        compose.onNodeWithText("Lupa kata sandi?").performClick()
        compose.runOnIdle { assertTrue(forgotOpened) }
        compose.onNodeWithText("Daftar Baru").performClick()
        scrollTo("Buat akun")
        openLegalLink("Syarat Penggunaan")
        compose.onNodeWithText("Tutup").assertIsDisplayed()
        compose.runOnIdle { assertFalse(register.uiState.value.isTermsAccepted) }
        compose.onNodeWithText("Tutup").performClick()
        openLegalLink("Kebijakan Privasi")
        screenshot("privacy")
        compose.onNodeWithText("Tutup").performClick()
        compose.onNode(isToggleable()).performClick().assertIsOn()
        compose.runOnIdle { assertTrue(register.uiState.value.isTermsAccepted) }
        // Invalid submit stays local and exposes the existing field validation.
        compose.onNodeWithText("Buat akun").performClick()
        compose.runOnIdle {
            assertNotNull(register.uiState.value.fullNameError)
            assertNotNull(register.uiState.value.emailError)
        }
        scrollTo("Masuk Akun")
        compose.onNodeWithText("Masuk Akun").performClick()
        scrollTo("Jelajahi demo sebagai tamu")
        compose.onNodeWithText("Jelajahi demo sebagai tamu").performClick()
        compose.runOnIdle { assertTrue(guestEntered) }
    }

    @Test fun largeTextAndKeyboardKeepTheRegisterFormAccessible() {
        showScreen(fontScale = 1.4f)
        compose.onNodeWithText("Daftar Baru").performClick()
        compose.onNodeWithTag("auth-content").performScrollToNode(hasContentDescription("Konfirmasi kata sandi"))
        compose.onNodeWithContentDescription("Konfirmasi kata sandi").performTextInput("a")
        compose.onNodeWithTag("auth-content").performScrollToNode(hasText("Buat akun"))
        compose.onNodeWithText("Buat akun").assertIsDisplayed()
        screenshot("large-text-keyboard")
        hideKeyboard()
        scrollTo("Buat akun")
        screenshot("large-text")
        compose.onNodeWithText("Buat akun").performClick()
        compose.runOnIdle { assertNotNull(register.uiState.value.confirmPasswordError) }
    }

    @Test fun registerShowsSuccessOverlayRedirectsToLoginAndLoginShowsWelcomeOverlay() {
        var enteredHome = false
        val accounts = mutableMapOf<String, Pair<String, UserProfile>>()
        var signedInEmail: String? = null
        val offlineAuthRepo = object : AuthRepository() {
            override val isUserLoggedIn: Boolean
                get() = signedInEmail != null
            override val currentEmail: String?
                get() = signedInEmail

            override fun register(fullName: String, email: String, password: String): Flow<Resource<UserProfile>> = flow {
                emit(Resource.Loading)
                delay(40)
                val cleanEmail = email.trim()
                val profile = UserProfile(
                    uid = "offline_${cleanEmail.hashCode()}",
                    fullName = fullName.trim(),
                    email = cleanEmail,
                    role = "user"
                )
                accounts[cleanEmail] = password to profile
                signedInEmail = null // Remain signed out after registration
                emit(Resource.Success(profile))
            }

            override fun login(email: String, password: String): Flow<Resource<UserProfile>> = flow {
                emit(Resource.Loading)
                delay(40)
                val cleanEmail = email.trim()
                val stored = accounts[cleanEmail]
                if (stored == null || stored.first != password) {
                    emit(Resource.Error("Email atau kata sandi tidak valid."))
                } else {
                    signedInEmail = cleanEmail
                    emit(Resource.Success(stored.second))
                }
            }

            override fun logout() {
                signedInEmail = null
            }
        }
        val flowLoginVm = LoginViewModel(offlineAuthRepo)
        val flowRegisterVm = RegisterViewModel(offlineAuthRepo)

        showScreen(
            onSuccess = { enteredHome = true },
            loginVm = flowLoginVm,
            registerVm = flowRegisterVm
        )

        // 1. Switch to Daftar Baru and submit valid registration data
        compose.onNodeWithText("Daftar Baru").performClick().assertIsSelected()
        compose.onNodeWithContentDescription("Nama lengkap").performTextInput("Raka Pratama")
        compose.onNodeWithContentDescription("Email").performTextInput("raka@gosummit.id")
        compose.onNodeWithTag("auth-content").performScrollToNode(hasContentDescription("Kata sandi"))
        compose.onNodeWithContentDescription("Kata sandi").performTextInput("puncak123")
        compose.onNodeWithTag("auth-content").performScrollToNode(hasContentDescription("Konfirmasi kata sandi"))
        compose.onNodeWithContentDescription("Konfirmasi kata sandi").performTextInput("puncak123")
        hideKeyboard()

        scrollTo("Buat akun")
        compose.onNode(isToggleable()).performClick().assertIsOn()
        compose.onNodeWithText("Buat akun").performClick()

        // Must NOT enter Home directly and must remain signed out
        compose.runOnIdle {
            assertFalse(enteredHome)
            assertFalse(offlineAuthRepo.isUserLoggedIn)
        }

        // 2. Verify Register Opsi A overlay appears with Climber ID card & stamp enabled
        compose.waitUntil(timeoutMillis = 8_000) {
            compose.onAllNodes(hasText("Lanjut ke Halaman Masuk") and isEnabled())
                .fetchSemanticsNodes().isNotEmpty()
        }
        val registerOverlay = hasAnyAncestor(hasTestTag("alpine_register_success_overlay"))
        compose.onNode(registerOverlay and hasText("PASPOR PENDAKI • AKUN TERBIT")).assertIsDisplayed()
        compose.onNode(registerOverlay and hasText("TERDAFTAR")).assertIsDisplayed()
        compose.onNode(registerOverlay and hasText("AKUN AKTIF")).assertIsDisplayed()
        compose.onNode(registerOverlay and hasText("Raka Pratama")).assertIsDisplayed()
        compose.onNode(registerOverlay and hasText("raka@gosummit.id")).assertIsDisplayed()
        screenshot("register-success-overlay", settleMs = 200)

        // 3. Proceed to Login screen with prefilled email & success notice
        val continueLoginNodes = compose.onAllNodes(hasText("Lanjut ke Halaman Masuk") and isEnabled())
            .fetchSemanticsNodes()
        if (continueLoginNodes.isNotEmpty()) {
            compose.onNodeWithText("Lanjut ke Halaman Masuk").performClick()
        }
        compose.waitUntil(timeoutMillis = 8_000) {
            compose.onAllNodesWithText("Akun raka@gosummit.id berhasil terdaftar", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Masuk Akun").assertIsSelected()
        compose.onNodeWithContentDescription("Email").assertTextContains("raka@gosummit.id")
        compose.runOnIdle { assertFalse(enteredHome) }
        screenshot("login-after-register")

        // 4. Enter password and authenticate
        compose.onNodeWithTag("auth-content").performScrollToNode(hasContentDescription("Kata sandi"))
        compose.onNodeWithContentDescription("Kata sandi").performTextInput("puncak123")
        hideKeyboard()
        scrollTo("Masuk")
        compose.onNodeWithText("Masuk").performClick()

        // 5. Verify Login Opsi 1 overlay appears with personalized welcome greeting
        compose.waitUntil(timeoutMillis = 8_000) {
            compose.onAllNodes(hasText("Masuk Beranda Sekarang") and isEnabled())
                .fetchSemanticsNodes().isNotEmpty()
        }
        val loginOverlay = hasAnyAncestor(hasTestTag("alpine_login_success_overlay"))
        compose.onNode(loginOverlay and hasText("AUTENTIKASI BERHASIL • GERBANG TERBUKA")).assertIsDisplayed()
        compose.onNode(loginOverlay and hasText("Selamat Datang, Raka Pratama!")).assertIsDisplayed()
        screenshot("login-success-overlay", settleMs = 180)

        // 6. Confirm transition to Home triggers onLoginSuccess
        val enterHomeNodes = compose.onAllNodes(hasText("Masuk Beranda Sekarang") and isEnabled())
            .fetchSemanticsNodes()
        if (enterHomeNodes.isNotEmpty()) {
            compose.onNodeWithText("Masuk Beranda Sekarang").performClick()
        }
        compose.waitUntil(timeoutMillis = 8_000) { enteredHome }
        compose.runOnIdle {
            assertTrue(enteredHome)
            assertTrue(offlineAuthRepo.isUserLoggedIn)
        }
    }

    private fun showScreen(
        onSuccess: () -> Unit = {},
        onForgot: () -> Unit = {},
        fontScale: Float? = null,
        loginVm: LoginViewModel = login,
        registerVm: RegisterViewModel = register
    ) {
        compose.setContent {
            GoSummitTheme(darkTheme = false) {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale ?: density.fontScale)) {
                    LoginScreen(onLoginSuccess = onSuccess, onNavigateToForgotPassword = onForgot,
                        viewModel = loginVm, registerViewModel = registerVm)
                }
            }
        }
    }

    private fun scrollTo(text: String) {
        compose.onNodeWithTag("auth-content").performScrollToNode(hasText(text))
    }

    private fun hideKeyboard() {
        InstrumentationRegistry.getInstrumentation().uiAutomation.performGlobalAction(
            android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK)
        compose.waitForIdle()
    }

    private fun openLegalLink(label: String) {
        val node = compose.onNodeWithText("Saya menyetujui", substring = true)
        val results = mutableListOf<TextLayoutResult>()
        node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        val layout = results.single()
        val start = layout.layoutInput.text.text.indexOf(label)
        val bounds = layout.getBoundingBox(start + 2)
        node.performTouchInput { click(Offset(bounds.center.x, bounds.center.y)) }
    }

    private fun screenshot(name: String, settleMs: Long = 300) {
        compose.waitForIdle()
        android.os.SystemClock.sleep(settleMs)
        val app = ApplicationProvider.getApplicationContext<Application>()
        val bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        File(app.getExternalFilesDir(null), "auth-redesign-$name.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        bitmap.recycle()
    }
}
