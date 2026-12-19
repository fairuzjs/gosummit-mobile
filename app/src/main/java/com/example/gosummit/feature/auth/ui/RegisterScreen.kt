package com.example.gosummit.feature.auth.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gosummit.core.common.Resource
import com.example.gosummit.feature.auth.viewmodel.RegisterUiState
import com.example.gosummit.feature.auth.viewmodel.RegisterViewModel
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily

@Composable
internal fun RegisterForm(
    state: RegisterUiState,
    viewModel: RegisterViewModel,
    loading: Boolean,
    onSubmit: () -> Unit,
    onOpenLegal: (String) -> Unit
) {
    val focus = LocalFocusManager.current
    val next = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) })
    val passwordValid = state.password.length >= 6
    val confirmMatches = state.confirmPassword.isNotEmpty() && state.password == state.confirmPassword

    val segment1Color by animateColorAsState(
        targetValue = if (passwordValid) AuthEmerald else AuthMuted.copy(alpha = 0.22f),
        animationSpec = tween(260),
        label = "pwd-segment-1"
    )
    val segment2Color by animateColorAsState(
        targetValue = if (confirmMatches) AuthEmerald else AuthMuted.copy(alpha = 0.22f),
        animationSpec = tween(260),
        label = "pwd-segment-2"
    )
    val termsBorderColor by animateColorAsState(
        targetValue = if (state.isTermsAccepted) AuthEmerald.copy(alpha = 0.44f) else Color.White.copy(alpha = 0.10f),
        animationSpec = tween(220),
        label = "terms-border"
    )

    AuthFormCard {
        AuthTextField(
            value = state.fullName,
            onValueChange = viewModel::onFullNameChanged,
            label = "Nama lengkap",
            placeholder = "Nama sesuai identitas",
            icon = Icons.Outlined.PersonOutline,
            error = state.fullNameError,
            enabled = !loading,
            labelAccessory = {
                Text(
                    text = "SESUAI IDENTITAS",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.4.sp,
                    color = AuthSky
                )
            },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            keyboardActions = next
        )
        AuthTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChanged,
            label = "Email",
            placeholder = "nama@email.com",
            icon = Icons.Outlined.Email,
            error = state.emailError,
            enabled = !loading,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            keyboardActions = next
        )
        AuthTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChanged,
            label = "Kata sandi",
            placeholder = "Minimal 6 karakter",
            icon = Icons.Outlined.Lock,
            error = state.passwordError,
            enabled = !loading,
            passwordVisible = state.isPasswordVisible,
            onTogglePassword = viewModel::togglePasswordVisibility,
            labelAccessory = {
                AuthBadge(
                    text = if (passwordValid) "✓ Min. 6 karakter" else "Min. 6 karakter",
                    valid = passwordValid,
                    useEmerald = true
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
            keyboardActions = next
        )
        AuthTextField(
            value = state.confirmPassword,
            onValueChange = viewModel::onConfirmPasswordChanged,
            label = "Konfirmasi kata sandi",
            placeholder = "Ulangi kata sandi",
            icon = Icons.Outlined.VerifiedUser,
            error = state.confirmPasswordError,
            enabled = !loading,
            passwordVisible = state.isConfirmPasswordVisible,
            onTogglePassword = viewModel::toggleConfirmPasswordVisibility,
            labelAccessory = {
                if (state.confirmPassword.isNotEmpty()) {
                    AuthBadge(
                        text = if (confirmMatches) "✓ Cocok" else "Belum cocok",
                        valid = confirmMatches,
                        useEmerald = true
                    )
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onSubmit() })
        )

        // Subtle 2-segment Emerald Readiness Hairline Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(segment1Color)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(segment2Color)
            )
        }

        // Tactile Terms & Privacy Glass Container
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = AuthNavy.copy(alpha = 0.46f),
            border = BorderStroke(1.dp, termsBorderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 2.dp, end = 12.dp, top = 4.dp, bottom = 6.dp),
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(
                    checked = state.isTermsAccepted,
                    onCheckedChange = viewModel::onTermsAcceptedChanged,
                    enabled = !loading,
                    modifier = Modifier.size(44.dp),
                    colors = CheckboxDefaults.colors(
                        checkedColor = AuthEmerald,
                        checkmarkColor = Color.White,
                        uncheckedColor = AuthMuted
                    )
                )
                val linkStyle = TextLinkStyles(style = SpanStyle(color = AuthSky, fontWeight = FontWeight.SemiBold))
                Text(
                    text = buildAnnotatedString {
                        append("Saya menyetujui ")
                        withLink(LinkAnnotation.Clickable("terms", linkStyle) { if (!loading) onOpenLegal("terms") }) {
                            append("Syarat Penggunaan")
                        }
                        append(" dan ")
                        withLink(LinkAnnotation.Clickable("privacy", linkStyle) { if (!loading) onOpenLegal("privacy") }) {
                            append("Kebijakan Privasi")
                        }
                        append(" GoSummit.")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = AuthMuted,
                    lineHeight = 18.sp,
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 8.dp, bottom = 4.dp)
                )
            }
        }

        AuthError(state.termsError)
        AuthError((state.registerResult as? Resource.Error)?.message)
        AuthSubmitButton("Buat akun", "Membuat akun…", loading, onSubmit, Icons.Outlined.Check)
    }
}

@Preview(name = "Daftar Baru", showBackground = true, widthDp = 393, heightDp = 960)
@Composable
private fun RegisterPreview() {
    AuthTheme {
        AuthLayout(true, {}, true) {
            RegisterForm(RegisterUiState(), remember { RegisterViewModel() }, false, {}, {})
        }
    }
}
