package com.example.gosummit.feature.auth.ui

import com.example.gosummit.core.common.GoSummitModalItem
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gosummit.core.common.AlpineLoginSuccessOverlay
import com.example.gosummit.core.common.AlpineRegisterSuccessOverlay
import com.example.gosummit.core.common.Resource
import com.example.gosummit.domain.model.UserProfile
import com.example.gosummit.feature.auth.viewmodel.LoginUiState
import com.example.gosummit.feature.auth.viewmodel.LoginViewModel
import com.example.gosummit.feature.auth.viewmodel.RegisterViewModel
import kotlinx.coroutines.delay

/** Both modes share one destination, header and ViewModel lifetime. */
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    modifier: Modifier = Modifier,
    initialRegister: Boolean = false,
    viewModel: LoginViewModel = viewModel(),
    registerViewModel: RegisterViewModel = viewModel()
) {
    val loginState by viewModel.uiState.collectAsState()
    val registerState by registerViewModel.uiState.collectAsState()
    val loading = loginState.loginResult is Resource.Loading || registerState.registerResult is Resource.Loading
    var register by rememberSaveable { mutableStateOf(initialRegister) }
    var lastAuthenticatedProfile by remember { mutableStateOf<UserProfile?>(null) }
    var isNavigatingToHome by remember { mutableStateOf(false) }

    val registeredProfile = registerState.registeredSuccessProfile
    val authenticatedProfile = loginState.authenticatedSuccessProfile
    LaunchedEffect(authenticatedProfile) {
        if (authenticatedProfile != null) {
            lastAuthenticatedProfile = authenticatedProfile
        }
    }

    val showRegisterOverlay = registeredProfile != null
    val showLoginOverlay = authenticatedProfile != null || isNavigatingToHome
    val busy = loading || showRegisterOverlay || showLoginOverlay

    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var legalDocument by rememberSaveable { mutableStateOf<String?>(null) }
    val selectMode: (Boolean) -> Unit = { next ->
        if (!busy && next != register) {
            keyboard?.hide()
            focus.clearFocus()
            viewModel.resetLoginResultState()
            registerViewModel.resetRegisterResultState()
            register = next
        }
    }
    BackHandler(enabled = register || busy) {
        if (!busy) selectMode(false)
    }

    // Hold Login overlay briefly after triggering Home navigation so exit crossfade never flashes the form
    LaunchedEffect(isNavigatingToHome) {
        if (isNavigatingToHome) {
            delay(400)
            viewModel.clearAuthenticatedSuccess()
            isNavigatingToHome = false
            lastAuthenticatedProfile = null
        }
    }
    DisposableEffect(viewModel) {
        onDispose {
            if (isNavigatingToHome || viewModel.uiState.value.authenticatedSuccessProfile != null) {
                viewModel.clearAuthenticatedSuccess()
            }
        }
    }

    AuthTheme {
        Box(modifier = modifier.fillMaxSize()) {
            AuthLayout(register, selectMode, !busy, Modifier.fillMaxSize()) {
                AnimatedContent(targetState = register, transitionSpec = {
                    val direction = if (targetState) 1 else -1
                    ((slideInHorizontally(tween(360, easing = AuthEasing)) { it / 9 * direction } +
                        fadeIn(tween(240, 70))) togetherWith
                        (slideOutHorizontally(tween(240, easing = AuthEasing)) { -it / 9 * direction } +
                            fadeOut(tween(150))))
                        .using(SizeTransform(clip = false, sizeAnimationSpec = { _, _ -> tween(360, easing = AuthEasing) }))
                }, label = "auth-form-slide-fade") { isRegister ->
                    if (isRegister) {
                        RegisterForm(registerState, registerViewModel, busy,
                            onSubmit = {
                                if (!busy) {
                                    keyboard?.hide(); focus.clearFocus(); registerViewModel.register()
                                }
                            }, onOpenLegal = { keyboard?.hide(); legalDocument = it })
                    } else {
                        Column {
                            LoginForm(loginState, viewModel, busy,
                                onSubmit = {
                                    if (!busy) {
                                        keyboard?.hide(); focus.clearFocus(); viewModel.login()
                                    }
                                }, onForgotPassword = onNavigateToForgotPassword)
                            AuthGuestAccess(!busy, onLoginSuccess)
                        }
                    }
                }
            }

            GoSummitModalItem(legalDocument) { document ->
                AuthLegalDialog(document) { legalDocument = null }
            }

            AlpineRegisterSuccessOverlay(
                visible = showRegisterOverlay,
                fullName = registeredProfile?.fullName ?: registerState.fullName,
                email = registeredProfile?.email ?: registerState.email,
                onOverlayFinished = {
                    val registeredEmail = registeredProfile?.email ?: registerState.email.trim()
                    keyboard?.hide()
                    focus.clearFocus()
                    viewModel.prepareForRegisteredEmail(registeredEmail)
                    registerViewModel.clearAfterRegistrationSuccess()
                    register = false
                }
            )

            val loginOverlayProfile = authenticatedProfile ?: lastAuthenticatedProfile
            AlpineLoginSuccessOverlay(
                visible = showLoginOverlay && loginOverlayProfile != null,
                fullName = loginOverlayProfile?.fullName.orEmpty(),
                email = loginOverlayProfile?.email ?: loginState.email,
                onOverlayFinished = {
                    keyboard?.hide()
                    focus.clearFocus()
                    isNavigatingToHome = true
                    onLoginSuccess()
                }
            )
        }
    }
}

@Composable
private fun LoginForm(
    state: LoginUiState,
    viewModel: LoginViewModel,
    loading: Boolean,
    onSubmit: () -> Unit,
    onForgotPassword: () -> Unit
) {
    val focus = LocalFocusManager.current
    val registrationNotice = state.registrationSuccessNoticeEmail?.let { registeredEmail ->
        "Akun $registeredEmail berhasil terdaftar. Masukkan kata sandi untuk masuk."
    }
    AuthFormCard {
        AuthSuccessBanner(registrationNotice)
        AuthTextField(state.email, viewModel::onEmailChanged, "Email", "nama@email.com", Icons.Outlined.Email,
            error = state.emailError, enabled = !loading,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }))
        AuthTextField(state.password, viewModel::onPasswordChanged, "Kata sandi", "Masukkan kata sandi", Icons.Outlined.Lock,
            error = state.passwordError, enabled = !loading,
            passwordVisible = state.isPasswordVisible, onTogglePassword = viewModel::togglePasswordVisibility,
            labelAccessory = {
                Text("Lupa kata sandi?", style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold, color = AuthSky,
                    modifier = Modifier.clickable(enabled = !loading, onClickLabel = "Pulihkan kata sandi",
                        onClick = onForgotPassword).padding(vertical = 3.dp))
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onSubmit() }))
        AuthError((state.loginResult as? Resource.Error)?.message)
        AuthSubmitButton("Masuk", "Sedang masuk…", loading, onSubmit)
    }
}

@Preview(name = "Masuk Akun", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun LoginPreview() {
    AuthTheme {
        AuthLayout(false, {}, true) {
            LoginForm(LoginUiState(), remember { LoginViewModel() }, false, {}, {})
            AuthGuestAccess(true, {})
        }
    }
}
