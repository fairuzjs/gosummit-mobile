package com.example.gosummit.feature.auth.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gosummit.core.common.LocalGoSummitNotifications
import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.core.common.Resource
import com.example.gosummit.core.common.pressScale
import com.example.gosummit.feature.auth.viewmodel.ForgotPasswordViewModel
import com.example.gosummit.ui.theme.LiquidGlassTier
import com.example.gosummit.ui.theme.LocalGoSummitHazeState
import com.example.gosummit.ui.theme.liquidGlass
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun ForgotPasswordScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ForgotPasswordViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = LocalGoSummitNotifications.current
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val isLoading = uiState.resetResult is Resource.Loading

    LaunchedEffect(uiState.resetResult) {
        when (val result = uiState.resetResult) {
            is Resource.Success -> {
                snackbarHostState.showSnackbar("Email pemulihan kata sandi telah dikirim. Silakan periksa inbox Anda.")
                viewModel.resetState()
            }
            is Resource.Error -> {
                snackbarHostState.showSnackbar(result.message, status = NotificationStatus.Error)
                viewModel.resetState()
            }
            else -> {}
        }
    }

    val submitReset = {
        if (!isLoading) {
            keyboard?.hide()
            focus.clearFocus()
            viewModel.sendResetPassword()
        }
    }

    AuthTheme {
        val hazeState = rememberHazeState()
        val backInteraction = remember { MutableInteractionSource() }
        val backPillShape = RoundedCornerShape(14.dp)

        Surface(modifier = modifier.fillMaxSize(), color = AuthNavy) {
            Box(Modifier.fillMaxSize()) {
                // Same symmetrical top-crown Luxury Kinetic Compass backdrop as Login/Register
                KineticCompassBackdrop(
                    modifier = Modifier
                        .fillMaxSize()
                        .hazeSource(state = hazeState)
                )

                CompositionLocalProvider(LocalGoSummitHazeState provides hazeState) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding()
                            .imePadding(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 480.dp)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 24.dp)
                                .padding(top = 18.dp, bottom = 28.dp)
                        ) {
                            // Frosted Top Bar: Pill Back Button + Instrument Tag
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    onClick = onNavigateBack,
                                    interactionSource = backInteraction,
                                    shape = backPillShape,
                                    color = Color.Transparent,
                                    contentColor = Color(0xFFF8FAFC),
                                    modifier = Modifier
                                        .pressScale(interactionSource = backInteraction)
                                        .liquidGlass(
                                            shape = backPillShape,
                                            tier = LiquidGlassTier.Pill,
                                            enableLiveBlur = true
                                        )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                            contentDescription = "Kembali",
                                            tint = Color(0xFFF8FAFC),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Kembali",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFF8FAFC)
                                        )
                                    }
                                }

                                AuthInstrumentTag(text = "PEMULIHAN AKUN")
                            }

                            Spacer(modifier = Modifier.height(28.dp))

                            AuthHeading(
                                title = "Lupa kata sandi?",
                                subtitle = "Masukkan email akun GoSummit Anda. Kami akan mengirimkan tautan aman untuk mengatur ulang kata sandi."
                            )

                            Spacer(modifier = Modifier.height(22.dp))

                            AuthFormCard {
                                AuthTextField(
                                    value = uiState.email,
                                    onValueChange = viewModel::onEmailChanged,
                                    label = "Alamat Email",
                                    placeholder = "contoh@email.com",
                                    icon = Icons.Outlined.Email,
                                    error = uiState.emailError,
                                    enabled = !isLoading,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Email,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = { submitReset() }
                                    )
                                )

                                AuthSubmitButton(
                                    text = "Kirim Email Pemulihan",
                                    loadingText = "Mengirim tautan…",
                                    loading = isLoading,
                                    onClick = submitReset
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
