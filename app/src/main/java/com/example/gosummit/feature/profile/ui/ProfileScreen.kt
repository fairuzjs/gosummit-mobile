package com.example.gosummit.feature.profile.ui

import com.example.gosummit.core.common.AppInfoDialog
import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.core.common.GoSummitDialogIconBadge
import com.example.gosummit.core.common.GoSummitModalVisibility
import com.example.gosummit.core.common.GoSummitDialog
import com.example.gosummit.core.common.GoSummitDismissButton
import com.example.gosummit.core.common.GoSummitConfirmButton
import com.example.gosummit.core.common.GoSummitConfirmationDialog
import com.example.gosummit.core.common.LocalGoSummitNotifications
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.gosummit.R
import com.example.gosummit.core.common.CountUpIntText
import com.example.gosummit.core.common.ErrorStateView
import com.example.gosummit.core.common.GoSummitBrandMark
import com.example.gosummit.core.common.ProfileShimmer
import com.example.gosummit.core.common.pressScale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.gosummit.core.widget.SummitTicketWidgetProvider
import com.example.gosummit.domain.model.HikerMember
import com.example.gosummit.domain.model.UserProfile
import com.example.gosummit.feature.profile.viewmodel.ClimbingTimelineItem
import com.example.gosummit.feature.profile.viewmodel.HikingStats
import com.example.gosummit.feature.profile.viewmodel.ProfileViewModel
import com.example.gosummit.feature.profile.viewmodel.SocialUrlValidator
import com.example.gosummit.feature.profile.viewmodel.formatElevationMetersLabel
import com.example.gosummit.ui.theme.AlpineBlueAccent
import com.example.gosummit.ui.theme.AlpineLightBg
import com.example.gosummit.ui.theme.AlpineNavyBg
import com.example.gosummit.ui.theme.GoSummitColors
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.LiquidGlassTier
import com.example.gosummit.ui.theme.LocalThemeModeController
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily
import com.example.gosummit.ui.theme.ThemeManager
import com.example.gosummit.ui.theme.ThemeMode
import com.example.gosummit.ui.theme.ambientAlpineBackdrop
import com.example.gosummit.ui.theme.liquidGlass

// =========================================================================
// Helpers
// =========================================================================
private data class SolidProfileModalPalette(
    val container: Color,
    val card: Color,
    val input: Color,
    val selectedCard: Color,
    val closeBg: Color,
    val border: Color,
    val divider: Color
)

private fun solidProfileModalPalette(colors: GoSummitColors): SolidProfileModalPalette {
    return if (colors.isDark) {
        SolidProfileModalPalette(
            container = Color(0xFF0E1729),
            card = Color(0xFF152238),
            input = Color(0xFF0B1322),
            selectedCard = Color(0xFF1B2E52),
            closeBg = Color(0xFF1B2B46),
            border = Color(0xFF263858),
            divider = Color(0xFF1E2E4A)
        )
    } else {
        SolidProfileModalPalette(
            container = Color(0xFFFFFFFF),
            card = Color(0xFFF3F6FC),
            input = Color(0xFFFFFFFF),
            selectedCard = Color(0xFFE7F0FF),
            closeBg = Color(0xFFEEF3FA),
            border = Color(0xFFD5DFEE),
            divider = Color(0xFFE3EBF6)
        )
    }
}

object SocialIntentHelper {
    fun openInstagram(context: Context, url: String) {
        val normalized = SocialUrlValidator.normalizeUrl(url)
        if (normalized.isBlank()) return
        val uri = Uri.parse(normalized)

        val appIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.instagram.android")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(appIntent)
            return
        } catch (_: Exception) {}

        val browserIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(browserIntent)
        } catch (_: Exception) {}
    }

    fun openTikTok(context: Context, url: String) {
        val normalized = SocialUrlValidator.normalizeUrl(url)
        if (normalized.isBlank()) return
        val uri = Uri.parse(normalized)

        val appPackages = listOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill")
        for (pkg in appPackages) {
            val appIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                setPackage(pkg)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(appIntent)
                return
            } catch (_: Exception) {}
        }

        val browserIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(browserIntent)
        } catch (_: Exception) {}
    }
}

private fun getInitials(name: String): String {
    val clean = name.trim()
    if (clean.isBlank()) return "GS"
    val parts = clean.split(" ").filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts[0].first().uppercase()}${parts[1].first().uppercase()}"
        parts.size == 1 && parts[0].length >= 2 -> parts[0].take(2).uppercase()
        parts.size == 1 -> parts[0].uppercase()
        else -> "GS"
    }
}

private fun formatPhoneDisplay(phone: String): String {
    val clean = phone.trim()
    if (clean.isBlank()) return "Belum diisi"
    val digitsOnly = clean.filter { it.isDigit() }
    if (digitsOnly.isBlank()) return "Belum diisi"
    val localDigits = when {
        digitsOnly.startsWith("62") -> "0" + digitsOnly.substring(2)
        digitsOnly.startsWith("0") -> digitsOnly
        else -> "0$digitsOnly"
    }
    return if (localDigits.length >= 10) {
        val p1 = localDigits.substring(0, 4)
        val p2 = localDigits.substring(4, minOf(8, localDigits.length))
        val p3 = if (localDigits.length > 8) localDigits.substring(8) else ""
        if (p3.isNotEmpty()) "$p1-$p2-$p3" else "$p1-$p2"
    } else {
        clean
    }
}

private fun extractCleanSocial(urlOrHandle: String, defaultHandle: String): String {
    val clean = urlOrHandle.trim()
    if (clean.isBlank()) return defaultHandle
    val stripped = clean
        .removePrefix("https://")
        .removePrefix("http://")
        .removePrefix("www.")
        .removePrefix("instagram.com/")
        .removePrefix("tiktok.com/@")
        .removePrefix("tiktok.com/")
        .removePrefix("@")
        .removeSuffix("/")
    return if (stripped.isBlank()) defaultHandle else stripped
}

// =========================================================================
// LAYAR 1: PROFIL SAYA (PASPOR PENDAKI)
// =========================================================================
@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    onNavigateToAdmin: () -> Unit = {},
    onNavigateToBasecamp: () -> Unit = {},
    onNavigateToEditProfile: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = LocalGoSummitNotifications.current
    val context = LocalContext.current
    val colors = GoSummitThemeColors.current

    val themeController = LocalThemeModeController.current
    val fallbackThemeMode by ThemeManager.themeModeFlow.collectAsState()
    val currentThemeMode = themeController?.currentMode ?: fallbackThemeMode
    val onSelectThemeMode: (ThemeMode) -> Unit = { selected ->
        if (themeController != null) {
            themeController.onSelectMode(selected)
        } else {
            ThemeManager.setThemeMode(context, selected)
            SummitTicketWidgetProvider.updateAllWidgetsAsync(context)
        }
    }

    var showTermsDialog by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showAppInfoDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        val msg = uiState.successMessage ?: uiState.errorMessage
        if (msg != null && !uiState.isEditing) {
            snackbarHostState.showSnackbar(msg, status = if (uiState.successMessage != null) NotificationStatus.Success else NotificationStatus.Error)
            viewModel.clearFeedback()
        }
    }

    val openEditProfile: () -> Unit = {
        viewModel.startEditing()
        onNavigateToEditProfile()
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .ambientAlpineBackdrop(preserveTopBaseColor = true),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = Color.Transparent
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            val profileStateKey = when {
                uiState.isLoading && uiState.userProfile == null -> "loading"
                uiState.userProfile == null && uiState.errorMessage != null -> "error"
                else -> "ready"
            }

            AnimatedContent(
                targetState = profileStateKey,
                transitionSpec = {
                    fadeIn(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)) togetherWith
                        fadeOut(animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing))
                },
                label = "profile_content_state",
                modifier = Modifier.fillMaxSize()
            ) { stateKey ->
                when (stateKey) {
                    "loading" -> {
                        ProfileShimmer()
                    }
                    "error" -> {
                        ErrorStateView(
                            message = uiState.errorMessage ?: "Gagal memuat profil pendaki.",
                            onRetryClick = { viewModel.loadProfile(forceRefresh = true) }
                        )
                    }
                    else -> {
                        val profile = uiState.userProfile ?: UserProfile(
                            fullName = "Pendaki GoSummit",
                            email = ""
                        )

                        val listState = rememberLazyListState()
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(bottom = 112.dp)
                        ) {
                            // 1. Header Atmosferik + 2. Identitas Editorial Frameless (Avatar Kompas 48s di cakrawala)
                            item(key = "profile_hero_identity", contentType = "hero_identity") {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    AtmosphericMountainHeader(
                                        bannerUrl = profile.bannerUrl,
                                        colors = colors,
                                        scrollOffsetProvider = {
                                            if (listState.firstVisibleItemIndex == 0) {
                                                listState.firstVisibleItemScrollOffset.toFloat()
                                            } else {
                                                236f
                                            }
                                        },
                                        onQrClick = { showQrDialog = true },
                                        onAppInfoClick = { showAppInfoDialog = true }
                                    )

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 122.dp, start = 20.dp, end = 20.dp)
                                    ) {
                                        EditorialIdentityHero(
                                            profile = profile,
                                            colors = colors,
                                            onEditClick = openEditProfile,
                                            onInstagramClick = {
                                                if (profile.instagramUrl.isNotBlank()) {
                                                    SocialIntentHelper.openInstagram(context, profile.instagramUrl)
                                                } else {
                                                    openEditProfile()
                                                }
                                            },
                                            onTikTokClick = {
                                                if (profile.tiktokUrl.isNotBlank()) {
                                                    SocialIntentHelper.openTikTok(context, profile.tiktokUrl)
                                                } else {
                                                    openEditProfile()
                                                }
                                            }
                                        )
                                    }
                                }
                            }

                            // 3. Pita Telemetri Editorial (Rekor Elevasi + 3 Statistik Terkalibrasi)
                            item(key = "profile_stats", contentType = "hiking_stats") {
                                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                                    HikingStatisticsSection(
                                        stats = uiState.hikingStats,
                                        colors = colors,
                                        onPeakBadgeClick = { viewModel.openClimbingTimeline() }
                                    )
                                }
                            }

                            // 4. Kontak Pendaki + Data Rombongan Tersimpan (Surface-Tinted Atelier)
                            item(key = "profile_roster", contentType = "saved_roster") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    EditorialContactCard(
                                        profile = profile,
                                        colors = colors
                                    )
                                    SavedRosterCard(
                                        colors = colors,
                                        savedHikers = profile.savedHikers,
                                        leaderFallbackName = profile.fullName.ifBlank { "Pendaki" },
                                        onClick = { viewModel.openRosterManagement() }
                                    )
                                }
                            }

                            // 5. Menu Pengaturan Monokrom & Logout
                            item(key = "profile_menu_logout", contentType = "menu_logout") {
                                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                                    ProfileMenuAndLogoutSection(
                                        colors = colors,
                                        currentThemeMode = currentThemeMode,
                                        isAdmin = profile.isAdmin || profile.role.equals("admin", ignoreCase = true),
                                        isBasecampManager = profile.isBasecampManager,
                                        managedMountainCount = profile.managedMountainIds.size,
                                        onThemeClick = { showThemeDialog = true },
                                        onSecurityClick = { viewModel.openSecurityDialog() },
                                        onTermsClick = { showTermsDialog = true },
                                        onAdminClick = onNavigateToAdmin,
                                        onBasecampClick = onNavigateToBasecamp,
                                        onLogoutClick = { viewModel.requestLogout() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Pilihan Tema (3 Opsi: Gelap, Terang, Ikuti Sistem)
    GoSummitModalVisibility(showThemeDialog) {
        ThemeModeSelectorDialog(
            currentMode = currentThemeMode,
            colors = colors,
            onSelectMode = onSelectThemeMode,
            onDismiss = { showThemeDialog = false }
        )
    }

    // Modal ID QR
    GoSummitModalVisibility(showQrDialog) {
        val currentProfile = uiState.userProfile ?: UserProfile(
            fullName = "Pendaki GoSummit",
            email = ""
        )
        HikerIdQrDialog(
            profile = currentProfile,
            colors = colors,
            onDismiss = { showQrDialog = false }
        )
    }

    if (uiState.isEditing && onNavigateToEditProfile == {}) {
        EditProfileScreen(
            viewModel = viewModel,
            onNavigateBack = { viewModel.cancelEditing() }
        )
    }

    // Dialog Konfirmasi Logout
    GoSummitModalVisibility(uiState.showLogoutConfirmation) {
        val modalPalette = remember(colors.isDark) { solidProfileModalPalette(colors) }
        GoSummitConfirmationDialog(
            onDismissRequest = { viewModel.dismissLogoutConfirmation() },
            containerColor = modalPalette.container,
            icon = {
                GoSummitDialogIconBadge(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    tint = colors.dangerText,
                    containerColor = colors.dangerBg,
                    borderColor = colors.dangerBorder
                )
            },
            title = {
                Text(
                    text = "Keluar dari Akun?",
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin keluar dari akun GoSummit Anda?",
                    color = colors.textSecondary,
                    fontSize = 13.5.sp
                )
            },
            confirmButton = {
                GoSummitConfirmButton(
                    onClick = {
                        viewModel.dismissLogoutConfirmation()
                        onLogout()
                    },
                    destructive = true
                ) {
                    Text("Ya, Keluar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                GoSummitDismissButton(onClick = { viewModel.dismissLogoutConfirmation() }) {
                    Text("Batal")
                }
            }
        )
    }

    // Dialog Keamanan & Kata Sandi
    GoSummitModalVisibility(uiState.showSecurityDialog) {
        ChangePasswordSecurityDialog(
            colors = colors,
            userEmail = uiState.userProfile?.email?.ifBlank { "Belum ada email" } ?: "Belum ada email",
            currentPassword = uiState.currentPassword,
            newPassword = uiState.newPassword,
            confirmNewPassword = uiState.confirmNewPassword,
            isCurrentPasswordVisible = uiState.isCurrentPasswordVisible,
            isNewPasswordVisible = uiState.isNewPasswordVisible,
            isConfirmPasswordVisible = uiState.isConfirmPasswordVisible,
            currentPasswordError = uiState.currentPasswordError,
            newPasswordError = uiState.newPasswordError,
            confirmPasswordError = uiState.confirmPasswordError,
            isChangingPassword = uiState.isChangingPassword,
            isSendingResetEmail = uiState.isSendingResetEmail,
            onCurrentPasswordChange = { viewModel.onCurrentPasswordChange(it) },
            onNewPasswordChange = { viewModel.onNewPasswordChange(it) },
            onConfirmNewPasswordChange = { viewModel.onConfirmNewPasswordChange(it) },
            onToggleCurrentPasswordVisibility = { viewModel.toggleCurrentPasswordVisibility() },
            onToggleNewPasswordVisibility = { viewModel.toggleNewPasswordVisibility() },
            onToggleConfirmPasswordVisibility = { viewModel.toggleConfirmPasswordVisibility() },
            onForgotPasswordClick = { viewModel.sendForgotPasswordEmail() },
            onDismiss = { viewModel.closeSecurityDialog() },
            onSubmit = { viewModel.changePassword() }
        )
    }

    // Dialog Email Reset Terkirim
    GoSummitModalVisibility(uiState.showForgotPasswordSentDialog) {
        ForgotPasswordSentDialog(
            colors = colors,
            email = uiState.forgotPasswordSentEmail ?: "",
            onDismiss = { viewModel.dismissForgotPasswordSentDialog() }
        )
    }

    // Dialog Syarat & Aturan Pendakian
    GoSummitModalVisibility(showTermsDialog) {
        val amberColor = if (colors.isDark) Color(0xFFF59E0B) else Color(0xFFD97706)
        val modalPalette = remember(colors.isDark) { solidProfileModalPalette(colors) }
        GoSummitConfirmationDialog(
            onDismissRequest = { showTermsDialog = false },
            containerColor = modalPalette.container,
            icon = {
                GoSummitDialogIconBadge(
                    imageVector = Icons.Default.Description,
                    tint = amberColor,
                    containerColor = colors.warningBg,
                    borderColor = colors.warningBorder
                )
            },
            title = {
                Text(
                    text = "Syarat & Aturan Pendakian",
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "1. Setiap pendaki wajib mematuhi kuota dan jadwal resmi yang tertera pada tiket SIMAKSI.\n" +
                            "2. Dilarang meninggalkan sampah di area gunung — bawa kembali seluruh sampah Anda ke basecamp.\n" +
                            "3. Dilarang membawa senjata tajam, minuman beralkohol, dan zat terlarang.\n" +
                            "4. Pembatalan tiket tunduk pada regulasi pengelola balai taman nasional setempat.",
                    color = colors.textSecondary,
                    lineHeight = 20.sp,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                GoSummitConfirmButton(onClick = { showTermsDialog = false }) {
                    Text("Tutup", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Dialog Kelola Data Rombongan
    GoSummitModalVisibility(uiState.showRosterSheet) {
        SavedHikersDialog(
            colors = colors,
            hikers = uiState.rosterHikers,
            isSaving = uiState.isSavingRoster,
            onDismiss = { viewModel.closeRosterManagement() },
            onMemberUpdate = { idx, member -> viewModel.updateRosterMember(idx, member) },
            onCopyProfileToLeader = { viewModel.copyMyProfileToLeader() },
            onSave = { viewModel.saveRoster() }
        )
    }

    // Dialog Informasi Aplikasi (Tentang GoSummit, API, Fitur Matematis & Tim Pengembang)
    GoSummitModalVisibility(showAppInfoDialog) {
        AppInfoDialog(
            colors = colors,
            onDismiss = { showAppInfoDialog = false }
        )
    }

    // Dialog Timeline Pendakian (Jejak Puncak)
    GoSummitModalVisibility(uiState.showTimelineDialog) {
        ClimbingTimelineDialog(
            colors = colors,
            stats = uiState.hikingStats,
            timelineItems = uiState.climbingTimeline,
            onDismiss = { viewModel.closeClimbingTimeline() }
        )
    }
}

/**
 * 1. Header Atmosferik (Custom / Default Banner dengan transisi menyatu, super bersih)
 */
@Composable
private fun AtmosphericMountainHeader(
    bannerUrl: String,
    colors: GoSummitColors,
    scrollOffsetProvider: () -> Float = { 0f },
    onQrClick: () -> Unit,
    onAppInfoClick: () -> Unit = {}
) {
    ProfileAtmosphericBanner(
        bannerModel = bannerUrl,
        colors = colors,
        contentDescription = "Banner Profil Pendaki",
        scrollOffsetProvider = scrollOffsetProvider,
        modifier = Modifier
            .fillMaxWidth()
            .height(236.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GoSummitBrandMark(
                        onDarkSurface = colors.isDark,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "PASPOR PENDAKI",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (colors.isDark) Color(0xFF93C5FD) else colors.skyAccent,
                        letterSpacing = 1.5.sp
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Profil Saya",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    letterSpacing = (-0.4).sp
                )
            }

            val infoIconInteraction = remember { MutableInteractionSource() }
            val qrChipInteraction = remember { MutableInteractionSource() }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Transparent,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .size(34.dp)
                        .pressScale(interactionSource = infoIconInteraction)
                        .liquidGlass(
                            shape = CircleShape,
                            tier = LiquidGlassTier.Pill,
                            borderOverride = colors.border
                        )
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = infoIconInteraction,
                            indication = LocalIndication.current,
                            onClick = onAppInfoClick
                        )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Informasi Aplikasi",
                            tint = colors.primary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color.Transparent,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .pressScale(interactionSource = qrChipInteraction)
                        .liquidGlass(
                            shape = CircleShape,
                            tier = LiquidGlassTier.Pill,
                            borderOverride = colors.border
                        )
                        .clickable(
                            interactionSource = qrChipInteraction,
                            indication = LocalIndication.current,
                            onClick = onQrClick
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCode,
                            contentDescription = "ID QR",
                            tint = colors.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ID QR",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}

/**
 * 2. Identitas Editorial Frameless (Alpine Editorial Atelier)
 * Avatar potret bulat ber-Compass Halo 48 detik melayang di batas cakrawala banner.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditorialIdentityHero(
    profile: UserProfile,
    colors: GoSummitColors,
    onEditClick: () -> Unit,
    onInstagramClick: () -> Unit,
    onTikTokClick: () -> Unit
) {
    val displayName = profile.fullName.ifBlank { "Pendaki GoSummit" }
    val passportId = remember(profile.uid) { formatHikerPassportId(profile.uid) }
    val displayBio = profile.bio.trim()
    val displayIg = extractCleanSocial(profile.instagramUrl, "")
    val displayTiktok = extractCleanSocial(profile.tiktokUrl, "")
    val hasInstagram = displayIg.isNotBlank()
    val hasTikTok = displayTiktok.isNotBlank()
    val hairlineColor = colors.border.copy(alpha = if (colors.isDark) 0.55f else 0.72f)
    val chipSurface = if (colors.isDark) colors.surfaceSubtle.copy(alpha = 0.78f) else colors.surfaceSubtle

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AtelierCompassHaloAvatar(
            photoModel = profile.photoUrl,
            initials = getInitials(displayName),
            contentDescription = displayName,
            colors = colors,
            outerSize = 90.dp,
            avatarSize = 70.dp,
            initialsFontSize = 21.sp,
            animateHalo = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Text(
                text = displayName,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 21.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                letterSpacing = (-0.4).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Terverifikasi",
                tint = colors.emeraldText,
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        val editInteraction = remember { MutableInteractionSource() }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = passportId,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textMuted,
                letterSpacing = 0.6.sp
            )
            Text(
                text = "  •  ",
                fontSize = 11.sp,
                color = colors.textMuted.copy(alpha = 0.7f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .pressScale(interactionSource = editInteraction)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(
                        interactionSource = editInteraction,
                        indication = LocalIndication.current,
                        onClick = onEditClick
                    )
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Profil & Banner",
                    tint = colors.primary,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Edit Profil & Banner",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primary
                )
            }
        }

        if (displayBio.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = displayBio,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 14.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val igChipInteraction = remember { MutableInteractionSource() }
            Surface(
                shape = CircleShape,
                color = chipSurface,
                border = BorderStroke(0.75.dp, hairlineColor),
                modifier = Modifier
                    .pressScale(interactionSource = igChipInteraction)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = igChipInteraction,
                        indication = LocalIndication.current,
                        onClick = { if (hasInstagram) onInstagramClick() else onEditClick() }
                    )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_instagram),
                        contentDescription = "Instagram",
                        tint = if (hasInstagram) colors.textSecondary else colors.textMuted,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (hasInstagram) "@$displayIg" else "Tambah IG",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.sp,
                        fontWeight = if (hasInstagram) FontWeight.Medium else FontWeight.Normal,
                        color = if (hasInstagram) colors.textPrimary else colors.textMuted
                    )
                }
            }

            val tiktokChipInteraction = remember { MutableInteractionSource() }
            Surface(
                shape = CircleShape,
                color = chipSurface,
                border = BorderStroke(0.75.dp, hairlineColor),
                modifier = Modifier
                    .pressScale(interactionSource = tiktokChipInteraction)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = tiktokChipInteraction,
                        indication = LocalIndication.current,
                        onClick = { if (hasTikTok) onTikTokClick() else onEditClick() }
                    )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_tiktok),
                        contentDescription = "TikTok",
                        tint = if (hasTikTok) colors.textSecondary else colors.textMuted,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (hasTikTok) "@$displayTiktok" else "Tambah TikTok",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.sp,
                        fontWeight = if (hasTikTok) FontWeight.Medium else FontWeight.Normal,
                        color = if (hasTikTok) colors.textPrimary else colors.textMuted
                    )
                }
            }
        }
    }
}

/**
 * 3. Pita Telemetri Editorial (Rekor Elevasi + 3 Metrik Terbuka dengan Hairline Divider)
 */
@Composable
private fun HikingStatisticsSection(
    stats: HikingStats,
    colors: GoSummitColors,
    onPeakBadgeClick: () -> Unit
) {
    val hairlineColor = colors.border.copy(alpha = if (colors.isDark) 0.50f else 0.72f)
    val peakRecordText = remember(stats.highestElevationMeters, stats.highestMountainName) {
        if (stats.highestElevationMeters > 0) {
            val elev = formatElevationMetersLabel(stats.highestElevationMeters)
            if (stats.highestMountainName.isNotBlank()) {
                "${stats.highestMountainName} • $elev"
            } else {
                "Puncak $elev"
            }
        } else {
            "Belum ada puncak"
        }
    }

    val hikeCompletionBadge = when {
        stats.totalHikes <= 0 -> "0%"
        stats.completedHikesCount > 0 -> {
            val pct = (stats.completedHikesCount * 100) / stats.totalHikes
            "$pct%"
        }
        else -> "Terjadwal"
    }
    val ticketBadge = if (stats.totalTickets > 0) "Aktif" else "Kosong"
    val mountainBadge = if (stats.totalMountains > 0) {
        stats.primaryProvinceBadge.ifBlank { "Tercatat" }
    } else {
        "Belum"
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(color = hairlineColor, thickness = 0.75.dp)

        Spacer(modifier = Modifier.height(10.dp))

        val peakInteraction = remember { MutableInteractionSource() }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .pressScale(interactionSource = peakInteraction)
                .clip(RoundedCornerShape(8.dp))
                .clickable(
                    interactionSource = peakInteraction,
                    indication = LocalIndication.current,
                    onClick = onPeakBadgeClick
                )
                .padding(horizontal = 2.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "REKOR ELEVASI",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textMuted,
                letterSpacing = 1.4.sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Text(
                    text = peakRecordText,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (stats.highestElevationMeters > 0) colors.primary else colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Lihat timeline pendakian",
                    tint = if (stats.highestElevationMeters > 0) colors.primary else colors.textMuted,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EditorialMetricColumn(
                countValue = stats.totalHikes,
                countDurationMillis = 660,
                label = "Pendakian",
                subLabel = hikeCompletionBadge,
                subLabelColor = if (stats.totalHikes > 0) colors.emeraldText else colors.textMuted,
                colors = colors,
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier
                    .width(0.75.dp)
                    .fillMaxHeight(0.74f)
                    .background(hairlineColor)
            )

            EditorialMetricColumn(
                countValue = stats.totalTickets,
                countDurationMillis = 780,
                label = "Tiket Booking",
                subLabel = ticketBadge,
                subLabelColor = if (stats.totalTickets > 0) colors.primary else colors.textMuted,
                colors = colors,
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier
                    .width(0.75.dp)
                    .fillMaxHeight(0.74f)
                    .background(hairlineColor)
            )

            EditorialMetricColumn(
                countValue = stats.totalMountains,
                countDurationMillis = 900,
                label = "Gunung",
                subLabel = mountainBadge,
                subLabelColor = if (stats.totalMountains > 0) colors.textSecondary else colors.textMuted,
                colors = colors,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        HorizontalDivider(color = hairlineColor, thickness = 0.75.dp)
    }
}

@Composable
private fun EditorialMetricColumn(
    countValue: Int,
    countDurationMillis: Int,
    label: String,
    subLabel: String,
    subLabelColor: Color,
    colors: GoSummitColors,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CountUpIntText(
            count = countValue,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            durationMillis = countDurationMillis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subLabel,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Medium,
            color = subLabelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * 3b. Blok Kontak Lapang (Full-width Email & WhatsApp tanpa terpotong)
 */
@Composable
private fun EditorialContactCard(
    profile: UserProfile,
    colors: GoSummitColors
) {
    val hasEmail = profile.email.isNotBlank()
    val displayEmail = profile.email.ifBlank { "Belum diatur" }
    val hasPhone = profile.phoneNumber.isNotBlank()
    val displayPhone = formatPhoneDisplay(profile.phoneNumber)
    val hairlineColor = colors.border.copy(alpha = if (colors.isDark) 0.45f else 0.65f)
    val surfaceColor = if (colors.isDark) colors.surfaceSubtle.copy(alpha = 0.72f) else colors.surfaceSubtle

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = surfaceColor,
        border = BorderStroke(0.75.dp, hairlineColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 11.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Email",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textMuted
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = displayEmail,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.sp,
                    fontWeight = if (hasEmail) FontWeight.Medium else FontWeight.Normal,
                    color = if (hasEmail) colors.textPrimary else colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(
                color = hairlineColor,
                thickness = 0.75.dp,
                modifier = Modifier.padding(horizontal = 15.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 11.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "WhatsApp",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textMuted
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = displayPhone,
                    fontFamily = if (hasPhone) JetBrainsMonoFontFamily else PlusJakartaSansFontFamily,
                    fontSize = 12.sp,
                    fontWeight = if (hasPhone) FontWeight.Medium else FontWeight.Normal,
                    color = if (hasPhone) colors.textPrimary else colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * 4. Kartu "Data Rombongan Tersimpan" (Surface-Tinted Atelier)
 */
@Composable
private fun SavedRosterCard(
    colors: GoSummitColors,
    savedHikers: List<HikerMember>,
    leaderFallbackName: String,
    onClick: () -> Unit
) {
    val filledMembers = remember(savedHikers) { savedHikers.filter { it.name.isNotBlank() } }
    val rosterSummaryText = remember(filledMembers) {
        when {
            filledMembers.size >= 2 -> "Ketua & ${filledMembers.size - 1} Anggota Siap"
            filledMembers.size == 1 -> "Ketua Siap • 4 Slot Tersedia"
            else -> "Belum ada rombongan • Ketuk atur"
        }
    }
    val hairlineColor = colors.border.copy(alpha = if (colors.isDark) 0.45f else 0.65f)
    val surfaceColor = if (colors.isDark) colors.surfaceSubtle.copy(alpha = 0.72f) else colors.surfaceSubtle
    val rosterInteraction = remember { MutableInteractionSource() }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = surfaceColor,
        border = BorderStroke(0.75.dp, hairlineColor),
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource = rosterInteraction)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = rosterInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Data Rombongan Tersimpan",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.5.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = rosterSummaryText,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    fontWeight = if (filledMembers.isNotEmpty()) FontWeight.Medium else FontWeight.Normal,
                    color = if (filledMembers.isNotEmpty()) colors.textSecondary else colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = filledMembers.size.toString(),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (filledMembers.isNotEmpty()) colors.primary else colors.textMuted
            )

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

/**
 * 5. Menu Pengaturan Monokrom Atelier & Logout
 */
@Composable
private fun ProfileMenuAndLogoutSection(
    colors: GoSummitColors,
    currentThemeMode: ThemeMode,
    isAdmin: Boolean,
    isBasecampManager: Boolean = false,
    managedMountainCount: Int = 0,
    onThemeClick: () -> Unit,
    onSecurityClick: () -> Unit,
    onTermsClick: () -> Unit,
    onAdminClick: () -> Unit,
    onBasecampClick: () -> Unit = {},
    onLogoutClick: () -> Unit
) {
    val themeBadge = when (currentThemeMode) {
        ThemeMode.DARK -> "Gelap"
        ThemeMode.LIGHT -> "Terang"
        ThemeMode.SYSTEM -> "Sistem"
    }
    val themeSubtitle = when (currentThemeMode) {
        ThemeMode.DARK -> "Alpine Dark"
        ThemeMode.LIGHT -> "Alpine Daylight"
        ThemeMode.SYSTEM -> "Ikuti tema perangkat"
    }
    val themeIcon = when (currentThemeMode) {
        ThemeMode.DARK -> Icons.Default.DarkMode
        ThemeMode.LIGHT -> Icons.Default.LightMode
        ThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
    }
    val hairlineColor = colors.border.copy(alpha = if (colors.isDark) 0.50f else 0.72f)

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "PENGATURAN AKUN",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textMuted,
            letterSpacing = 1.4.sp,
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 6.dp)
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = hairlineColor, thickness = 0.75.dp)

            ProfileNavRow(
                colors = colors,
                icon = themeIcon,
                title = "Tampilan Aplikasi",
                subtitle = themeSubtitle,
                rightValue = themeBadge,
                onClick = onThemeClick
            )

            HorizontalDivider(color = hairlineColor, thickness = 0.75.dp)

            ProfileNavRow(
                colors = colors,
                icon = Icons.Default.Lock,
                title = "Keamanan & Kata Sandi",
                subtitle = "Kata sandi & pemulihan akun",
                rightValue = "Aman",
                onClick = onSecurityClick
            )

            HorizontalDivider(color = hairlineColor, thickness = 0.75.dp)

            ProfileNavRow(
                colors = colors,
                icon = Icons.Default.Description,
                title = "Syarat & Aturan Pendakian",
                subtitle = "Ketentuan jalur & SIMAKSI",
                onClick = onTermsClick
            )

            if (isAdmin) {
                HorizontalDivider(color = hairlineColor, thickness = 0.75.dp)
                ProfileNavRow(
                    colors = colors,
                    icon = Icons.Default.AdminPanelSettings,
                    title = "Panel Kelola Admin",
                    subtitle = "Kuota & manajemen gunung",
                    rightValue = "Admin",
                    onClick = onAdminClick
                )
            } else if (isBasecampManager) {
                HorizontalDivider(color = hairlineColor, thickness = 0.75.dp)
                ProfileNavRow(
                    colors = colors,
                    icon = Icons.Default.Terrain,
                    title = "Panel Pengelola Basecamp",
                    subtitle = if (managedMountainCount > 0) {
                        "Booking, kuota, harga & Scan QR ($managedMountainCount gunung)"
                    } else {
                        "Booking, kuota, harga & Scan QR"
                    },
                    rightValue = "Basecamp",
                    onClick = onBasecampClick
                )
            }

            HorizontalDivider(color = hairlineColor, thickness = 0.75.dp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        val logoutInteraction = remember { MutableInteractionSource() }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, colors.dangerBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .pressScale(interactionSource = logoutInteraction)
                .clip(RoundedCornerShape(14.dp))
                .clickable(
                    interactionSource = logoutInteraction,
                    indication = LocalIndication.current,
                    onClick = onLogoutClick
                )
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Keluar",
                    tint = colors.dangerText,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Keluar dari Akun",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.dangerText
                )
            }
        }
    }
}

@Composable
private fun ProfileNavRow(
    colors: GoSummitColors,
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    rightValue: String? = null,
    onClick: () -> Unit
) {
    val hairlineColor = colors.border.copy(alpha = if (colors.isDark) 0.45f else 0.65f)
    val iconContainer = if (colors.isDark) colors.surfaceSubtle.copy(alpha = 0.72f) else colors.surfaceSubtle

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = iconContainer,
            border = BorderStroke(0.75.dp, hairlineColor),
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.sp,
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (rightValue != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = rightValue,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textSecondary
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = colors.textMuted.copy(alpha = 0.78f),
            modifier = Modifier.size(16.dp)
        )
    }
}

/**
 * Dialog Pemilih Tema 3 Opsi (Ringkas, tanpa deskripsi, permukaan solid 100% tidak transparan).
 */
@Composable
private fun ThemeModeSelectorDialog(
    currentMode: ThemeMode,
    colors: GoSummitColors,
    onSelectMode: (ThemeMode) -> Unit,
    onDismiss: () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val modalPalette = remember(colors.isDark) { solidProfileModalPalette(colors) }

    GoSummitDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = modalPalette.container,
            border = BorderStroke(1.dp, modalPalette.border),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tampilan Aplikasi",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(30.dp)
                            .background(modalPalette.closeBg, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        val isSelected = currentMode == mode
                        val optionIcon = when (mode) {
                            ThemeMode.DARK -> Icons.Default.DarkMode
                            ThemeMode.LIGHT -> Icons.Default.LightMode
                            ThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
                        }
                        val compactLabel = when (mode) {
                            ThemeMode.DARK -> "Gelap"
                            ThemeMode.LIGHT -> "Terang"
                            ThemeMode.SYSTEM -> "Ikuti Sistem"
                        }
                        val swatchBg = when (mode) {
                            ThemeMode.DARK -> AlpineNavyBg
                            ThemeMode.LIGHT -> AlpineLightBg
                            ThemeMode.SYSTEM -> if (systemDark) AlpineNavyBg else AlpineLightBg
                        }
                        val swatchAccent = when (mode) {
                            ThemeMode.DARK -> Color(0xFF60A5FA)
                            ThemeMode.LIGHT -> AlpineBlueAccent
                            ThemeMode.SYSTEM -> AlpineBlueAccent
                        }

                        val rowBg by animateColorAsState(
                            targetValue = if (isSelected) modalPalette.selectedCard else modalPalette.card,
                            animationSpec = tween(durationMillis = 180),
                            label = "theme_row_bg_${mode.name}"
                        )
                        val rowBorderColor by animateColorAsState(
                            targetValue = if (isSelected) colors.primary else modalPalette.border,
                            animationSpec = tween(durationMillis = 180),
                            label = "theme_row_border_${mode.name}"
                        )
                        val rowBorderWidth by animateDpAsState(
                            targetValue = if (isSelected) 1.5.dp else 1.dp,
                            animationSpec = tween(durationMillis = 160),
                            label = "theme_row_border_width_${mode.name}"
                        )
                        val rowTitleColor by animateColorAsState(
                            targetValue = if (isSelected) colors.primary else colors.textPrimary,
                            animationSpec = tween(durationMillis = 180),
                            label = "theme_row_title_${mode.name}"
                        )
                        val rowInteraction = remember { MutableInteractionSource() }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = rowBg,
                            border = BorderStroke(
                                width = rowBorderWidth,
                                color = rowBorderColor
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .pressScale(interactionSource = rowInteraction)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(
                                    interactionSource = rowInteraction,
                                    indication = LocalIndication.current
                                ) { onSelectMode(mode) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(swatchBg)
                                        .border(1.dp, modalPalette.border, RoundedCornerShape(9.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = optionIcon,
                                        contentDescription = null,
                                        tint = swatchAccent,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Text(
                                    text = compactLabel,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = rowTitleColor,
                                    modifier = Modifier.weight(1f)
                                )

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Terpilih",
                                        tint = colors.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .border(1.5.dp, colors.textMuted.copy(alpha = 0.55f), CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AlpineBlueAccent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                ) {
                    Text(
                        text = "Selesai",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * ID QR Modal Dialog (Paspor Pendaki — solid opaque surface)
 */
@Composable
private fun HikerIdQrDialog(
    profile: UserProfile,
    colors: GoSummitColors,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val notifications = LocalGoSummitNotifications.current
    val clipboardManager = LocalClipboardManager.current
    val modalPalette = remember(colors.isDark) { solidProfileModalPalette(colors) }
    val profileUrl = "https://gosummit.app/profile?uid=${profile.uid.ifBlank { "gosummit-hiker" }}"
    val qrBitmap = remember(profileUrl) {
        QrCodeHelper.generateQrBitmap(
            content = profileUrl,
            sizePx = 600,
            darkColor = android.graphics.Color.parseColor("#0B1118"),
            lightColor = android.graphics.Color.WHITE
        )
    }

    GoSummitDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = modalPalette.container,
            border = BorderStroke(1.dp, modalPalette.border),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(vertical = 10.dp)
        ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                GoSummitBrandMark(
                                    onDarkSurface = colors.isDark,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "PASPOR DIGITAL",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.skyAccent,
                                    letterSpacing = 1.4.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "ID QR Profil Saya",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(34.dp)
                                .background(colors.surfaceElevated, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Tutup",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // QR Card always stays pure white container for reliable physical scanning
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, colors.border),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .size(236.dp)
                            .padding(6.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize().padding(14.dp)
                        ) {
                            if (qrBitmap != null) {
                                Image(
                                    bitmap = qrBitmap.asImageBitmap(),
                                    contentDescription = "QR Code ID Pendaki",
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                CircularProgressIndicator(color = AlpineBlueAccent)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.surfaceInset, RoundedCornerShape(14.dp))
                            .border(0.75.dp, colors.border, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.surface,
                            border = BorderStroke(1.5.dp, colors.primary),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (profile.photoUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = profile.photoUrl,
                                        contentDescription = profile.fullName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(
                                        text = getInitials(profile.fullName.ifBlank { "Pendaki GoSummit" }),
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.skyAccent,
                                        fontSize = 13.5.sp
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = profile.fullName.ifBlank { "Pendaki GoSummit" },
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = colors.emeraldText,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = "Hiker ID: ${formatHikerPassportId(profile.uid)}",
                                fontSize = 10.5.sp,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = colors.textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Arahkan kamera smartphone ke kode QR untuk membuka profil pendaki secara langsung.",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.sp,
                        color = colors.textMuted,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(profileUrl))
                                notifications.show("Tautan profil berhasil disalin!")
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            Text(
                                text = "Salin Link",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                        }

                        Button(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TITLE, "Paspor Pendaki GoSummit")
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Lihat profil pendaki saya di GoSummit: $profileUrl"
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Bagikan Paspor Pendaki"))
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AlpineBlueAccent),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            Text(
                                text = "Bagikan ID",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
    }
}

// =========================================================================
// SUPPORTING DIALOGS: Saved Hikers, Security / Password, Forgot Password
// =========================================================================

@Composable
private fun AdaptiveHikerTextField(
    colors: GoSummitColors,
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    containerColor: Color? = null,
    borderColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val resolvedContainer = containerColor ?: solidProfileModalPalette(colors).input
    val resolvedBorder = borderColor ?: solidProfileModalPalette(colors).border

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                text = label,
                fontFamily = PlusJakartaSansFontFamily,
                color = colors.textSecondary,
                fontSize = 11.5.sp
            )
        },
        placeholder = {
            if (placeholder.isNotEmpty()) {
                Text(
                    text = placeholder,
                    fontFamily = PlusJakartaSansFontFamily,
                    color = colors.textMuted,
                    fontSize = 12.sp
                )
            }
        },
        leadingIcon = leadingIcon?.let {
            { Icon(imageVector = it, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(16.dp)) }
        },
        keyboardOptions = keyboardOptions,
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = colors.textPrimary,
            unfocusedTextColor = colors.textPrimary,
            focusedContainerColor = resolvedContainer,
            unfocusedContainerColor = resolvedContainer,
            focusedBorderColor = colors.primary,
            unfocusedBorderColor = resolvedBorder,
            focusedLabelColor = colors.primary,
            unfocusedLabelColor = colors.textSecondary,
            focusedLeadingIconColor = colors.primary,
            unfocusedLeadingIconColor = colors.textMuted,
            cursorColor = colors.primary
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun SavedHikersDialog(
    colors: GoSummitColors,
    hikers: List<HikerMember>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onMemberUpdate: (Int, HikerMember) -> Unit,
    onCopyProfileToLeader: () -> Unit,
    onSave: () -> Unit
) {
    val modalPalette = remember(colors.isDark) { solidProfileModalPalette(colors) }
    val filledCount = remember(hikers) { hikers.count { it.name.isNotBlank() } }
    // Semua slot ringkas (collapsed) saat dialog dibuka; ketuk 1 slot untuk membuka form-nya saja
    var expandedIndex by remember { mutableStateOf<Int?>(null) }

    GoSummitDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 580.dp)
                .padding(vertical = 12.dp),
            shape = RoundedCornerShape(22.dp),
            color = modalPalette.container,
            border = BorderStroke(1.dp, modalPalette.border),
            shadowElevation = 16.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header ringkas
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Data Rombongan",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (filledCount > 0) modalPalette.selectedCard else modalPalette.card,
                            border = BorderStroke(0.75.dp, modalPalette.border)
                        ) {
                            Text(
                                text = "$filledCount/${hikers.size.coerceAtLeast(5)}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (filledCount > 0) colors.primary else colors.textMuted,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        enabled = !isSaving,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(modalPalette.closeBg)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                HorizontalDivider(color = modalPalette.divider, thickness = 0.75.dp)

                // Daftar 5 slot akordeon ringkas
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    hikers.forEachIndexed { index, hiker ->
                        val isLeader = index == 0
                        val isFilled = hiker.name.isNotBlank()
                        val isExpanded = expandedIndex == index
                        val chevronAngle by animateFloatAsState(
                            targetValue = if (isExpanded) 180f else 0f,
                            animationSpec = tween(durationMillis = 200),
                            label = "roster_chevron_$index"
                        )
                        val cardBg by animateColorAsState(
                            targetValue = if (isExpanded) modalPalette.selectedCard else modalPalette.card,
                            animationSpec = tween(durationMillis = 180),
                            label = "roster_card_bg_$index"
                        )
                        val cardBorder by animateColorAsState(
                            targetValue = if (isExpanded) colors.primary else modalPalette.border,
                            animationSpec = tween(durationMillis = 180),
                            label = "roster_card_border_$index"
                        )
                        val roleTitle = if (isLeader) "Ketua Rombongan" else "Anggota $index"
                        val summaryLine = when {
                            isFilled && hiker.idNumber.length >= 4 -> "${hiker.name} • NIK ····${hiker.idNumber.takeLast(4)}"
                            isFilled -> hiker.name
                            else -> "Kosong • Ketuk untuk isi"
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = cardBg,
                            border = BorderStroke(if (isExpanded) 1.25.dp else 0.75.dp, cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !isSaving) {
                                            expandedIndex = if (isExpanded) null else index
                                        }
                                        .padding(horizontal = 12.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isFilled -> colors.emeraldBg
                                                    isLeader -> modalPalette.selectedCard
                                                    else -> modalPalette.input
                                                }
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = when {
                                                    isFilled -> colors.emeraldBorder
                                                    isLeader -> colors.primary.copy(alpha = 0.6f)
                                                    else -> modalPalette.border
                                                },
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isFilled) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = colors.emeraldText,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        } else {
                                            Text(
                                                text = "${index + 1}",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isLeader) colors.primary else colors.textSecondary,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = roleTitle,
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.textPrimary,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = summaryLine,
                                            fontFamily = PlusJakartaSansFontFamily,
                                            color = if (isFilled) colors.textSecondary else colors.textMuted,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(6.dp))

                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = if (isExpanded) "Tutup form" else "Buka form",
                                        tint = if (isExpanded) colors.primary else colors.textMuted,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .rotate(chevronAngle)
                                    )
                                }

                                AnimatedVisibility(
                                    visible = isExpanded,
                                    enter = expandVertically(animationSpec = tween(220)) + fadeIn(animationSpec = tween(180)),
                                    exit = shrinkVertically(animationSpec = tween(200)) + fadeOut(animationSpec = tween(140))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        HorizontalDivider(color = modalPalette.divider, thickness = 0.75.dp)

                                        if (isLeader || isFilled) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (isLeader) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = modalPalette.input,
                                                        border = BorderStroke(0.75.dp, colors.primary.copy(alpha = 0.55f)),
                                                        modifier = Modifier
                                                            .clip(CircleShape)
                                                            .clickable(enabled = !isSaving, onClick = onCopyProfileToLeader)
                                                    ) {
                                                        Text(
                                                            text = "Pakai Profil Saya",
                                                            fontFamily = PlusJakartaSansFontFamily,
                                                            color = colors.primary,
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 11.sp,
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                } else {
                                                    Spacer(modifier = Modifier.width(1.dp))
                                                }

                                                if (isFilled) {
                                                    Text(
                                                        text = "Kosongkan",
                                                        fontFamily = PlusJakartaSansFontFamily,
                                                        color = colors.dangerText,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 11.sp,
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .clickable(enabled = !isSaving) {
                                                                onMemberUpdate(
                                                                    index,
                                                                    HikerMember(isLeader = isLeader)
                                                                )
                                                            }
                                                            .padding(horizontal = 6.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }

                                        AdaptiveHikerTextField(
                                            colors = colors,
                                            value = hiker.name,
                                            onValueChange = { onMemberUpdate(index, hiker.copy(name = it, isLeader = isLeader)) },
                                            label = "Nama Lengkap",
                                            placeholder = "Sesuai KTP / Paspor",
                                            leadingIcon = Icons.Default.Person,
                                            containerColor = modalPalette.input,
                                            borderColor = modalPalette.border
                                        )

                                        AdaptiveHikerTextField(
                                            colors = colors,
                                            value = hiker.idNumber,
                                            onValueChange = { onMemberUpdate(index, hiker.copy(idNumber = it.filter { c -> c.isDigit() }, isLeader = isLeader)) },
                                            label = "NIK KTP",
                                            placeholder = "16 digit NIK resmi",
                                            leadingIcon = Icons.Default.Badge,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            containerColor = modalPalette.input,
                                            borderColor = modalPalette.border
                                        )

                                        AdaptiveHikerTextField(
                                            colors = colors,
                                            value = hiker.phone,
                                            onValueChange = { onMemberUpdate(index, hiker.copy(phone = it, isLeader = isLeader)) },
                                            label = "WhatsApp",
                                            placeholder = "081234567890",
                                            leadingIcon = Icons.Default.Phone,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                            containerColor = modalPalette.input,
                                            borderColor = modalPalette.border
                                        )

                                        if (isLeader) {
                                            AdaptiveHikerTextField(
                                                colors = colors,
                                                value = hiker.email,
                                                onValueChange = { onMemberUpdate(index, hiker.copy(email = it, isLeader = isLeader)) },
                                                label = "Email",
                                                placeholder = "ketua@email.com",
                                                leadingIcon = Icons.Default.Email,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                                containerColor = modalPalette.input,
                                                borderColor = modalPalette.border
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = modalPalette.divider, thickness = 0.75.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val cancelInteraction = remember { MutableInteractionSource() }
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isSaving,
                        interactionSource = cancelInteraction,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .pressScale(cancelInteraction, enabled = !isSaving),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, modalPalette.border)
                    ) {
                        Text(
                            text = "Batal",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textSecondary
                        )
                    }

                    val saveInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = onSave,
                        enabled = !isSaving,
                        interactionSource = saveInteraction,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AlpineBlueAccent
                        ),
                        modifier = Modifier
                            .weight(1.5f)
                            .height(44.dp)
                            .pressScale(saveInteraction, enabled = !isSaving)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = "Simpan Rombongan",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChangePasswordSecurityDialog(
    colors: GoSummitColors,
    userEmail: String,
    currentPassword: String,
    newPassword: String,
    confirmNewPassword: String,
    isCurrentPasswordVisible: Boolean,
    isNewPasswordVisible: Boolean,
    isConfirmPasswordVisible: Boolean,
    currentPasswordError: String?,
    newPasswordError: String?,
    confirmPasswordError: String?,
    isChangingPassword: Boolean,
    isSendingResetEmail: Boolean,
    onCurrentPasswordChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onConfirmNewPasswordChange: (String) -> Unit,
    onToggleCurrentPasswordVisibility: () -> Unit,
    onToggleNewPasswordVisibility: () -> Unit,
    onToggleConfirmPasswordVisibility: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: () -> Unit
) {
    val modalPalette = remember(colors.isDark) { solidProfileModalPalette(colors) }
    GoSummitDialog(
        onDismissRequest = {
            if (!isChangingPassword && !isSendingResetEmail) onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 24.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = modalPalette.container),
            border = BorderStroke(1.dp, modalPalette.border)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.infoBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Keamanan Akun",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Perbarui kata sandi akun Anda",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        enabled = !isChangingPassword && !isSendingResetEmail
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = colors.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surfaceInset),
                    border = BorderStroke(1.dp, colors.border)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null,
                            tint = colors.skyAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Akun Terdaftar",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted,
                                fontSize = 10.sp
                            )
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceInset,
                    unfocusedContainerColor = colors.surfaceInset,
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.border,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedLabelColor = colors.primary,
                    unfocusedLabelColor = colors.textSecondary
                )

                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = onCurrentPasswordChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Kata Sandi Saat Ini") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.VpnKey, contentDescription = null, tint = colors.textMuted)
                    },
                    trailingIcon = {
                        IconButton(onClick = onToggleCurrentPasswordVisibility) {
                            Icon(
                                imageVector = if (isCurrentPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null,
                                tint = colors.textMuted
                            )
                        }
                    },
                    visualTransformation = if (isCurrentPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    isError = currentPasswordError != null,
                    supportingText = currentPasswordError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onForgotPasswordClick,
                        enabled = !isChangingPassword && !isSendingResetEmail,
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        if (isSendingResetEmail) {
                            CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 2.dp, color = colors.primary)
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = "Lupa Kata Sandi?",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.infoText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedTextField(
                    value = newPassword,
                    onValueChange = onNewPasswordChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Kata Sandi Baru (Min. 6 Karakter)") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = colors.textMuted)
                    },
                    trailingIcon = {
                        IconButton(onClick = onToggleNewPasswordVisibility) {
                            Icon(
                                imageVector = if (isNewPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null,
                                tint = colors.textMuted
                            )
                        }
                    },
                    visualTransformation = if (isNewPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    isError = newPasswordError != null,
                    supportingText = newPasswordError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = confirmNewPassword,
                    onValueChange = onConfirmNewPasswordChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Ulangi Kata Sandi Baru") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = colors.textMuted)
                    },
                    trailingIcon = {
                        IconButton(onClick = onToggleConfirmPasswordVisibility) {
                            Icon(
                                imageVector = if (isConfirmPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null,
                                tint = colors.textMuted
                            )
                        }
                    },
                    visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    isError = confirmPasswordError != null,
                    supportingText = confirmPasswordError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isChangingPassword && !isSendingResetEmail,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Text("Batal", color = colors.textSecondary)
                    }

                    Button(
                        onClick = onSubmit,
                        enabled = !isChangingPassword && !isSendingResetEmail,
                        modifier = Modifier
                            .weight(1.5f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AlpineBlueAccent)
                    ) {
                        if (isChangingPassword) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text("Simpan Sandi", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ForgotPasswordSentDialog(
    colors: GoSummitColors,
    email: String,
    onDismiss: () -> Unit
) {
    val modalPalette = remember(colors.isDark) { solidProfileModalPalette(colors) }
    GoSummitConfirmationDialog(
        onDismissRequest = onDismiss,
        containerColor = modalPalette.container,
        icon = {
            GoSummitDialogIconBadge(
                imageVector = Icons.Default.MarkEmailRead,
                tint = colors.primary,
                containerColor = colors.infoBg,
                borderColor = colors.infoBorder
            )
        },
        title = {
            Text(
                text = "Email Reset Terkirim",
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
        },
        text = {
            Text(
                text = "Tautan untuk mengatur ulang kata sandi telah dikirim ke:\n\n$email\n\nSilakan periksa kotak masuk atau folder spam Anda.",
                color = colors.textSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        },
        confirmButton = {
            GoSummitConfirmButton(
                onClick = onDismiss) {
                Text("Mengerti", fontWeight = FontWeight.Bold)
            }
        }
    )
}

/**
 * Modal Timeline Pendakian — menampilkan jejak pendakian selesai beserta rekor puncak tertinggi
 * (hanya dihitung dari gunung yang sudah selesai didaki).
 */
@Composable
private fun ClimbingTimelineDialog(
    colors: GoSummitColors,
    stats: HikingStats,
    timelineItems: List<ClimbingTimelineItem>,
    onDismiss: () -> Unit
) {
    val completedItems = remember(timelineItems) {
        timelineItems.filter { it.status.equals("completed", ignoreCase = true) }
    }
    val upcomingItems = remember(timelineItems) {
        timelineItems.filter { !it.status.equals("completed", ignoreCase = true) }
    }
    val amberAccent = if (colors.isDark) Color(0xFFFBBF24) else Color(0xFFD97706)

    val modalPalette = remember(colors.isDark) { solidProfileModalPalette(colors) }
    GoSummitDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = modalPalette.container,
            border = BorderStroke(1.dp, modalPalette.border),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 640.dp)
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.infoBg,
                            border = BorderStroke(1.dp, colors.infoBorder),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Timeline,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Timeline Pendakian",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 16.sp,
                                lineHeight = 20.sp,
                                letterSpacing = 0.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Jejak puncak tertinggi & riwayat muncak",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp,
                                letterSpacing = 0.sp,
                                color = colors.textSecondary
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .background(colors.surfaceElevated, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Summary Banner Puncak Tertinggi (Sudah Didaki)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.infoBg,
                    border = BorderStroke(1.dp, colors.infoBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "PUNCAK TERTINGGI SUDAH DIDAKI",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 9.5.sp,
                                lineHeight = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.skyAccent,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = if (stats.highestElevationMeters > 0) {
                                    stats.highestMountainName.ifBlank { "Puncak Tertinggi" }
                                } else {
                                    "Belum Ada Puncak Selesai"
                                },
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 15.sp,
                                lineHeight = 19.sp,
                                letterSpacing = 0.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (stats.completedHikesCount > 0) {
                                    "${stats.completedHikesCount} pendakian selesai tercatat"
                                } else {
                                    "Pendakian selesai akan otomatis masuk rekor puncak"
                                },
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                letterSpacing = 0.sp,
                                color = colors.textSecondary
                            )
                        }

                        if (stats.highestElevationMeters > 0) {
                            Spacer(modifier = Modifier.width(10.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.emeraldBg,
                                border = BorderStroke(1.dp, colors.emeraldBorder)
                            ) {
                                Text(
                                    text = formatElevationMetersLabel(stats.highestElevationMeters),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    lineHeight = 15.sp,
                                    letterSpacing = 0.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.emeraldText,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Scrollable Timeline List
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "JEJAK PENDAKIAN SELESAI (${completedItems.size})",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 10.5.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textSecondary,
                        letterSpacing = 0.5.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (completedItems.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.surfaceInset,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Terrain,
                                    contentDescription = null,
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = "Belum ada riwayat pendakian selesai",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 13.sp,
                                    lineHeight = 17.sp,
                                    letterSpacing = 0.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Tiket yang masih aktif atau menunggu pembayaran belum dihitung ke puncak tertinggi.",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp,
                                    letterSpacing = 0.sp,
                                    color = colors.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        completedItems.forEachIndexed { index, item ->
                            ClimbingTimelineNodeRow(
                                item = item,
                                colors = colors,
                                amberAccent = amberAccent,
                                isFirst = index == 0,
                                isLast = index == completedItems.lastIndex,
                                revealIndex = index
                            )
                        }
                    }

                    if (upcomingItems.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "JADWAL AKTIF • BELUM DIDAKI (${upcomingItems.size})",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 10.5.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textMuted,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        upcomingItems.forEachIndexed { index, item ->
                            ClimbingTimelineNodeRow(
                                item = item,
                                colors = colors,
                                amberAccent = amberAccent,
                                isFirst = index == 0,
                                isLast = index == upcomingItems.lastIndex,
                                revealIndex = completedItems.size + index
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AlpineBlueAccent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Text(
                        text = "Tutup",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ClimbingTimelineNodeRow(
    item: ClimbingTimelineItem,
    colors: GoSummitColors,
    amberAccent: Color,
    isFirst: Boolean,
    isLast: Boolean,
    revealIndex: Int = 0
) {
    val isCompleted = item.status.equals("completed", ignoreCase = true)
    val lineColor = if (isCompleted) colors.primary.copy(alpha = 0.4f) else colors.border
    val cardBorderColor = when {
        item.isHighestCompleted -> amberAccent.copy(alpha = 0.65f)
        isCompleted -> colors.border
        else -> colors.border.copy(alpha = 0.7f)
    }

    val nodeRevealAlpha = remember(item.bookingId) { Animatable(0f) }
    val nodeRevealOffsetY = remember(item.bookingId) { Animatable(18f) }
    LaunchedEffect(item.bookingId) {
        val staggerDelay = (revealIndex.coerceIn(0, 5) * 45L)
        if (staggerDelay > 0L) delay(staggerDelay)
        launch {
            nodeRevealAlpha.animateTo(1f, tween(durationMillis = 220, easing = FastOutSlowInEasing))
        }
        nodeRevealOffsetY.animateTo(0f, tween(durationMillis = 240, easing = FastOutSlowInEasing))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .graphicsLayer {
                alpha = nodeRevealAlpha.value
                translationY = nodeRevealOffsetY.value
            }
    ) {
        // Vertical timeline rail + marker dot
        Box(
            modifier = Modifier
                .width(24.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (!isFirst) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(16.dp)
                        .background(lineColor)
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(lineColor)
                )
            }

            Box(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .size(if (item.isHighestCompleted) 16.dp else 12.dp),
                contentAlignment = Alignment.Center
            ) {
                if (item.isHighestCompleted) {
                    val haloTransition = rememberInfiniteTransition(label = "timeline_peak_halo")
                    val haloPulse = haloTransition.animateFloat(
                        initialValue = 0.88f,
                        targetValue = 1.25f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "timeline_peak_halo_scale"
                    )
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .graphicsLayer {
                                val p = haloPulse.value
                                scaleX = p
                                scaleY = p
                            }
                            .clip(CircleShape)
                            .background(amberAccent.copy(alpha = 0.25f))
                    )
                }
                Box(
                    modifier = Modifier
                        .size(if (item.isHighestCompleted) 10.dp else 9.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                item.isHighestCompleted -> amberAccent
                                isCompleted -> colors.emerald
                                else -> colors.surface
                            }
                        )
                        .border(
                            width = 1.5.dp,
                            color = when {
                                item.isHighestCompleted -> colors.surface
                                isCompleted -> colors.surface
                                else -> colors.primary
                            },
                            shape = CircleShape
                        )
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isCompleted) colors.surfaceInset else colors.surfaceInset.copy(alpha = 0.6f),
            border = BorderStroke(if (item.isHighestCompleted) 1.2.dp else 1.dp, cardBorderColor),
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.displayDate,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.5.sp,
                        lineHeight = 13.sp,
                        letterSpacing = 0.sp,
                        color = colors.textSecondary,
                        fontWeight = FontWeight.Medium
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = when {
                            item.isHighestCompleted -> colors.warningBg
                            isCompleted -> colors.emeraldBg
                            else -> colors.infoBg
                        },
                        border = BorderStroke(
                            0.5.dp,
                            when {
                                item.isHighestCompleted -> colors.warningBorder
                                isCompleted -> colors.emeraldBorder
                                else -> colors.infoBorder
                            }
                        )
                    ) {
                        Text(
                            text = when {
                                item.isHighestCompleted -> "★ Puncak Tertinggi"
                                isCompleted -> "Selesai Didaki"
                                else -> "Tiket Aktif"
                            },
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 9.5.sp,
                            lineHeight = 12.sp,
                            letterSpacing = 0.sp,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                item.isHighestCompleted -> colors.warningText
                                isCompleted -> colors.emeraldText
                                else -> colors.infoText
                            },
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = item.mountainName,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.5.sp,
                    lineHeight = 17.sp,
                    letterSpacing = 0.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (item.elevationMeters > 0) {
                        Icon(
                            imageVector = Icons.Default.Terrain,
                            contentDescription = null,
                            tint = if (item.isHighestCompleted) amberAccent else colors.skyAccent,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatElevationMetersLabel(item.elevationMeters),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            letterSpacing = 0.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (item.isHighestCompleted) colors.warningText else colors.infoText
                        )
                    }

                    val metaSuffix = buildString {
                        if (item.location.isNotBlank()) {
                            if (item.elevationMeters > 0) append(" • ")
                            append(item.location)
                        }
                        append(" • ${item.ticketQuantity} pendaki")
                    }
                    Text(
                        text = metaSuffix,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        letterSpacing = 0.sp,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }
        }
    }
}
