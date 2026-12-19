package com.example.gosummit.feature.profile.ui

import com.example.gosummit.core.common.GoSummitConfirmButton
import com.example.gosummit.core.common.GoSummitConfirmationDialog
import com.example.gosummit.core.common.GoSummitDialogIconBadge
import com.example.gosummit.core.common.GoSummitDismissButton
import com.example.gosummit.core.common.GoSummitModalItem
import com.example.gosummit.core.common.GoSummitModalVisibility
import com.example.gosummit.core.common.ImageCropDialog
import com.example.gosummit.core.common.ImageCropMode
import com.example.gosummit.core.common.LocalGoSummitNotifications
import com.example.gosummit.core.common.NotificationStatus
import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.gosummit.R
import com.example.gosummit.core.common.GoSummitBrandMark
import com.example.gosummit.core.common.pressScale
import com.example.gosummit.core.util.ImageUtils
import com.example.gosummit.feature.profile.viewmodel.ProfileViewModel
import com.example.gosummit.ui.theme.AlpineBlueAccent
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.LiquidGlassTier
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily
import com.example.gosummit.ui.theme.ambientAlpineBackdrop
import com.example.gosummit.ui.theme.liquidGlass
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

private enum class ProfileMediaTarget {
    AVATAR,
    BANNER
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

private fun extractLocalNumberOnly(phone: String): String {
    val clean = phone.trim()
    if (clean.isBlank()) return ""
    val digits = clean.filter { it.isDigit() }
    return when {
        digits.startsWith("62") -> digits.substring(2)
        digits.startsWith("0") -> digits.substring(1)
        else -> digits
    }
}

/**
 * Fullscreen Edit Profile & Social Media Screen
 * Adapts cleanly to both Dark Alpine Blue and Light Mode.
 */
@Composable
fun EditProfileScreen(
    viewModel: ProfileViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val notifications = LocalGoSummitNotifications.current
    val colors = GoSummitThemeColors.current
    val hairlineColor = colors.border.copy(alpha = if (colors.isDark) 0.50f else 0.72f)
    val cardSurface = if (colors.isDark) colors.surfaceSubtle.copy(alpha = 0.72f) else colors.surfaceSubtle
    val solidModalContainer = if (colors.isDark) Color(0xFF0E1729) else Color(0xFFFFFFFF)
    val solidModalCard = if (colors.isDark) Color(0xFF152238) else Color(0xFFF3F6FC)
    val solidModalBorder = if (colors.isDark) Color(0xFF263858) else Color(0xFFD5DFEE)

    var rawImageToCropUri by remember { mutableStateOf<Uri?>(null) }
    var cameraTempUri by remember { mutableStateOf<Uri?>(null) }
    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    var mediaTarget by remember { mutableStateOf(ProfileMediaTarget.AVATAR) }
    var showResetBannerDialog by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && cameraTempUri != null) {
            rawImageToCropUri = cameraTempUri
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            try {
                val uri = ImageUtils.createTempPictureUri(context)
                cameraTempUri = uri
                cameraLauncher.launch(uri)
            } catch (e: Exception) {
                notifications.show("Gagal menyiapkan kamera: ${e.message}", NotificationStatus.Error)
            }
        } else {
            val targetLabel = if (mediaTarget == ProfileMediaTarget.BANNER) "banner profil" else "foto profil"
            notifications.show("Izin kamera diperlukan untuk mengambil $targetLabel", NotificationStatus.Warning)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            rawImageToCropUri = uri
        }
    }

    val launchCamera: () -> Unit = {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            try {
                val uri = ImageUtils.createTempPictureUri(context)
                cameraTempUri = uri
                cameraLauncher.launch(uri)
            } catch (e: Exception) {
                notifications.show("Gagal menyiapkan kamera: ${e.message}", NotificationStatus.Error)
            }
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    GoSummitModalItem(rawImageToCropUri) { cropUri ->
        val activeMode = if (mediaTarget == ProfileMediaTarget.BANNER) {
            ImageCropMode.PROFILE_BANNER
        } else {
            ImageCropMode.AVATAR_CIRCLE
        }
        ImageCropDialog(
            imageUri = cropUri,
            cropMode = activeMode,
            onCropSuccess = { croppedUri, compressedBytes ->
                if (mediaTarget == ProfileMediaTarget.BANNER) {
                    viewModel.onBannerSelected(croppedUri, compressedBytes)
                } else {
                    viewModel.onPhotoSelected(croppedUri, compressedBytes)
                }
                rawImageToCropUri = null
            },
            onDismiss = {
                rawImageToCropUri = null
            }
        )
    }

    GoSummitModalVisibility(showResetBannerDialog) {
        GoSummitConfirmationDialog(
            onDismissRequest = { showResetBannerDialog = false },
            containerColor = solidModalContainer,
            icon = {
                GoSummitDialogIconBadge(
                    imageVector = Icons.Default.Restore,
                    tint = colors.primary,
                    containerColor = colors.infoBg,
                    borderColor = colors.infoBorder
                )
            },
            title = {
                Text(
                    text = "Kembalikan Banner Bawaan?",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Banner kustom Anda akan diganti kembali dengan latar pegunungan bawaan GoSummit setelah perubahan disimpan.",
                    fontSize = 13.sp,
                    color = colors.textSecondary,
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                GoSummitConfirmButton(
                    onClick = {
                        viewModel.markBannerForReset()
                        showResetBannerDialog = false
                        notifications.show("Banner bawaan dipilih. Tekan Simpan Perubahan untuk menerapkan.", NotificationStatus.Info)
                    }
                ) {
                    Text("Gunakan Banner Bawaan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                GoSummitDismissButton(onClick = { showResetBannerDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    GoSummitModalVisibility(showPhotoSourceDialog) {
        val isBannerTarget = mediaTarget == ProfileMediaTarget.BANNER
        GoSummitConfirmationDialog(
            onDismissRequest = { showPhotoSourceDialog = false },
            containerColor = solidModalContainer,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.infoBg,
                        border = BorderStroke(1.dp, colors.infoBorder),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isBannerTarget) Icons.Default.Wallpaper else Icons.Default.AddAPhoto,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = if (isBannerTarget) "Ubah Banner Profil" else "Ubah Foto Profil",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = if (isBannerTarget) {
                                "Pilih gambar pemandangan atau foto untuk header profil"
                            } else {
                                "Pilih sumber foto pendaki Anda"
                            },
                            fontSize = 11.5.sp,
                            color = colors.textSecondary
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val cameraInteraction = remember { MutableInteractionSource() }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = solidModalCard,
                        border = BorderStroke(1.dp, solidModalBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .pressScale(cameraInteraction)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(interactionSource = cameraInteraction, indication = androidx.compose.foundation.LocalIndication.current) {
                                showPhotoSourceDialog = false
                                launchCamera()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.infoBg,
                                border = BorderStroke(1.dp, colors.infoBorder),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.PhotoCamera,
                                        contentDescription = "Kamera",
                                        tint = colors.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Foto Kamera",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Buka kamera untuk mengambil foto langsung",
                                    fontSize = 11.sp,
                                    color = colors.textMuted
                                )
                            }
                        }
                    }

                    val galleryInteraction = remember { MutableInteractionSource() }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = solidModalCard,
                        border = BorderStroke(1.dp, solidModalBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .pressScale(galleryInteraction)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(interactionSource = galleryInteraction, indication = androidx.compose.foundation.LocalIndication.current) {
                                showPhotoSourceDialog = false
                                photoPickerLauncher.launch("image/*")
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.emeraldBg,
                                border = BorderStroke(1.dp, colors.emeraldBorder),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Image,
                                        contentDescription = "Galeri",
                                        tint = colors.emeraldText,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Upload Galeri",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Pilih foto dari penyimpanan galeri perangkat",
                                    fontSize = 11.sp,
                                    color = colors.textMuted
                                )
                            }
                        }
                    }
                }
            },
            dismissButton = {
                GoSummitDismissButton(onClick = { showPhotoSourceDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    var fullNameInput by remember(uiState.userProfile?.uid, uiState.isEditing) {
        mutableStateOf(uiState.editFullName.ifBlank { uiState.userProfile?.fullName.orEmpty() })
    }
    var bioInput by remember(uiState.userProfile?.uid, uiState.isEditing) {
        mutableStateOf(uiState.editBio.ifBlank { uiState.userProfile?.bio.orEmpty() })
    }
    var phoneLocalInput by remember(uiState.userProfile?.uid, uiState.isEditing) {
        mutableStateOf(extractLocalNumberOnly(uiState.editPhoneNumber.ifBlank { uiState.userProfile?.phoneNumber.orEmpty() }))
    }
    var igUsername by remember(uiState.userProfile?.uid, uiState.isEditing) {
        mutableStateOf(extractCleanSocial(uiState.editInstagramUrl.ifBlank { uiState.userProfile?.instagramUrl.orEmpty() }, ""))
    }
    var tiktokUsername by remember(uiState.userProfile?.uid, uiState.isEditing) {
        mutableStateOf(extractCleanSocial(uiState.editTiktokUrl.ifBlank { uiState.userProfile?.tiktokUrl.orEmpty() }, ""))
    }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        if (uiState.successMessage != null && !uiState.isEditing) {
            notifications.show(uiState.successMessage, NotificationStatus.Success)
            viewModel.clearFeedback()
            onNavigateBack()
        } else if (uiState.errorMessage != null) {
            notifications.show(uiState.errorMessage, NotificationStatus.Error)
            viewModel.clearFeedback()
        }
    }

    val editHazeState = rememberHazeState()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .ambientAlpineBackdrop(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = Color.Transparent,
        topBar = {
            Surface(
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = cardSurface,
                            border = BorderStroke(0.75.dp, hairlineColor),
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .clickable {
                                    viewModel.cancelEditing()
                                    onNavigateBack()
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Kembali",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Edit Profil & Banner",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Perbarui banner, identitas & tautan akun",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.sp,
                                color = colors.textSecondary
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = colors.emeraldBg,
                        border = BorderStroke(0.75.dp, colors.emeraldBorder)
                    ) {
                        Text(
                            text = "✓ Terverifikasi",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.emeraldText,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                        tier = LiquidGlassTier.FloatingChrome,
                        enableLiveBlur = true,
                        hazeState = editHazeState
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            fullNameInput = uiState.userProfile?.fullName.orEmpty()
                            bioInput = uiState.userProfile?.bio.orEmpty()
                            phoneLocalInput = extractLocalNumberOnly(uiState.userProfile?.phoneNumber.orEmpty())
                            igUsername = extractCleanSocial(uiState.userProfile?.instagramUrl.orEmpty(), "")
                            tiktokUsername = extractCleanSocial(uiState.userProfile?.tiktokUrl.orEmpty(), "")

                            viewModel.onFullNameChange(fullNameInput)
                            viewModel.onBioChange(bioInput)
                            viewModel.onPhoneNumberChange(if (phoneLocalInput.isBlank()) "" else "+62 $phoneLocalInput")
                            viewModel.onInstagramUrlChange(if (igUsername.isBlank()) "" else "https://instagram.com/$igUsername")
                            viewModel.onTiktokUrlChange(if (tiktokUsername.isBlank()) "" else "https://tiktok.com/@$tiktokUsername")
                            viewModel.onPhotoSelected(null, null)
                            viewModel.clearPendingBannerChanges()
                            notifications.show("Formulir direset ke data tersimpan")
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, colors.border),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colors.surfaceElevated,
                            contentColor = colors.textSecondary
                        ),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Text(
                            text = "Reset",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    val isBusySaving = uiState.isSaving || uiState.isUploadingPhoto || uiState.isUploadingBanner
                    Button(
                        onClick = {
                            val cleanPhone = phoneLocalInput.trim()
                            viewModel.onFullNameChange(fullNameInput.trim())
                            viewModel.onBioChange(bioInput.trim())
                            viewModel.onPhoneNumberChange(if (cleanPhone.isBlank()) "" else "+62 $cleanPhone")
                            viewModel.onInstagramUrlChange(if (igUsername.trim().isBlank()) "" else "https://instagram.com/${igUsername.trim()}")
                            viewModel.onTiktokUrlChange(if (tiktokUsername.trim().isBlank()) "" else "https://tiktok.com/@${tiktokUsername.trim()}")
                            viewModel.saveProfile()
                        },
                        enabled = !isBusySaving,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AlpineBlueAccent,
                            disabledContainerColor = AlpineBlueAccent.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        if (isBusySaving) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = "Simpan Perubahan",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = editHazeState)
                .padding(innerPadding)
                .padding(horizontal = 18.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 0. Kartu Pratinjau Live Atelier: Banner + Avatar Kompas 48s menyatu real-time
            val savedBannerUrl = uiState.userProfile?.bannerUrl.orEmpty()
            val previewBannerModel: Any? = when {
                uiState.selectedBannerUri != null -> uiState.selectedBannerUri
                uiState.removeCustomBanner -> DEFAULT_PROFILE_BANNER_URL
                savedBannerUrl.isNotBlank() -> savedBannerUrl
                else -> DEFAULT_PROFILE_BANNER_URL
            }
            val previewAvatarModel: Any? = uiState.selectedPhotoUri
                ?: uiState.userProfile?.photoUrl?.takeIf { it.isNotBlank() }
            val bannerBadgeLabel = when {
                uiState.selectedBannerUri != null -> "Pratinjau Baru"
                uiState.removeCustomBanner -> "Banner Bawaan"
                savedBannerUrl.isNotBlank() -> "Banner Kustom"
                else -> "Banner Bawaan"
            }
            val canResetBanner = !uiState.removeCustomBanner && (uiState.selectedBannerUri != null || savedBannerUrl.isNotBlank())

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = cardSurface,
                border = BorderStroke(0.75.dp, hairlineColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Live atmospheric blend preview matching ProfileScreen (Atelier Horizon + Avatar Halo)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(152.dp)
                            .clip(RoundedCornerShape(topStart = 21.dp, topEnd = 21.dp))
                    ) {
                        ProfileAtmosphericBanner(
                            bannerModel = previewBannerModel,
                            colors = colors,
                            contentDescription = "Pratinjau Banner Profil",
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        GoSummitBrandMark(
                                            onDarkSurface = colors.isDark,
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "PASPOR PENDAKI",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.skyAccent,
                                            letterSpacing = 1.2.sp
                                        )
                                    }
                                    Text(
                                        text = "Profil Saya",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = if (colors.isDark) {
                                        Color(0xFF0E182B).copy(alpha = 0.82f)
                                    } else {
                                        colors.surface.copy(alpha = 0.90f)
                                    },
                                    border = BorderStroke(0.75.dp, colors.infoBorder)
                                ) {
                                    Text(
                                        text = bannerBadgeLabel,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (uiState.selectedBannerUri != null) colors.emeraldText else colors.infoText,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // Live floating circular avatar + compass halo over the banner horizon
                            AtelierCompassHaloAvatar(
                                photoModel = previewAvatarModel,
                                initials = getInitials(fullNameInput),
                                contentDescription = "Pratinjau Foto Profil",
                                colors = colors,
                                outerSize = 68.dp,
                                avatarSize = 52.dp,
                                initialsFontSize = 16.sp,
                                animateHalo = true,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 6.dp)
                            )

                            if (uiState.isUploadingBanner || uiState.isUploadingPhoto) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(colors.bg.copy(alpha = 0.60f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            color = colors.primary,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = if (uiState.isUploadingBanner) "Mengunggah banner..." else "Mengunggah foto...",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.textPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Baris 1: Kontrol Banner Header Profil
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Banner Header Profil",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Rasio 2:1 • Adaptif mode gelap & terang",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 10.5.sp,
                                color = colors.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (canResetBanner) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.surfaceInset,
                                    border = BorderStroke(0.75.dp, hairlineColor),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(enabled = !uiState.isUploadingBanner && !uiState.isSaving) {
                                            showResetBannerDialog = true
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Restore,
                                            contentDescription = "Kembalikan Banner Bawaan",
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.surfaceInset,
                                border = BorderStroke(0.75.dp, colors.infoBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = !uiState.isUploadingBanner && !uiState.isSaving) {
                                        mediaTarget = ProfileMediaTarget.BANNER
                                        showPhotoSourceDialog = true
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Wallpaper,
                                        contentDescription = "Ubah Banner",
                                        tint = colors.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Ubah Banner",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textPrimary
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        color = hairlineColor,
                        thickness = 0.75.dp,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )

                    // Baris 2: Kontrol Foto Profil Pendaki
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Foto Profil Pendaki",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Potret bulat ber-kompas • JPG/PNG maks 2MB",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 10.5.sp,
                                color = colors.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.surfaceInset,
                            border = BorderStroke(0.75.dp, hairlineColor),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = !uiState.isUploadingPhoto && !uiState.isSaving) {
                                    mediaTarget = ProfileMediaTarget.AVATAR
                                    showPhotoSourceDialog = true
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoCamera,
                                    contentDescription = "Kamera",
                                    tint = colors.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Ubah Foto",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            // 1. Kartu Informasi Pribadi & Bio Pendaki
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "INFORMASI & BIO PENDAKI",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textMuted,
                        letterSpacing = 1.4.sp
                    )

                    Text(
                        text = "Sesuai Identitas",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 10.5.sp,
                        color = colors.textMuted
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = cardSurface,
                    border = BorderStroke(0.75.dp, hairlineColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Nama Lengkap
                        Column {
                            Text(
                                text = "Nama Lengkap",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.surfaceInset,
                                border = BorderStroke(0.75.dp, hairlineColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = colors.textMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    BasicTextField(
                                        value = fullNameInput,
                                        onValueChange = {
                                            fullNameInput = it
                                            viewModel.onFullNameChange(it)
                                        },
                                        textStyle = TextStyle(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            color = colors.textPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        singleLine = true,
                                        cursorBrush = SolidColor(colors.primary),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // Bio Monograf (Opsional, maks 150 karakter)
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Bio Pendaki (Opsional)",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = "${bioInput.length}/150",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = if (bioInput.length >= 150) colors.warningText else colors.textMuted
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.surfaceInset,
                                border = BorderStroke(0.75.dp, hairlineColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 68.dp)
                            ) {
                                BasicTextField(
                                    value = bioInput,
                                    onValueChange = { next ->
                                        val capped = next.take(150)
                                        bioInput = capped
                                        viewModel.onBioChange(capped)
                                    },
                                    textStyle = TextStyle(
                                        fontFamily = PlusJakartaSansFontFamily,
                                        color = colors.textPrimary,
                                        fontSize = 12.5.sp,
                                        lineHeight = 18.sp,
                                        fontWeight = FontWeight.Normal
                                    ),
                                    maxLines = 3,
                                    cursorBrush = SolidColor(colors.primary),
                                    decorationBox = { innerTextField ->
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                        ) {
                                            if (bioInput.isEmpty()) {
                                                Text(
                                                    text = "Tulis kutipan singkat atau minat jalur pendakian Anda…",
                                                    fontFamily = PlusJakartaSansFontFamily,
                                                    fontSize = 12.sp,
                                                    color = colors.textMuted
                                                )
                                            }
                                            innerTextField()
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (!uiState.bioError.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = uiState.bioError.orEmpty(),
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 10.5.sp,
                                    color = colors.dangerText
                                )
                            }
                        }

                        // WhatsApp
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Nomor Telepon / WhatsApp",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = "Notifikasi Tiket",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textMuted
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.surfaceInset,
                                border = BorderStroke(0.75.dp, hairlineColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .background(colors.surfaceElevated)
                                            .padding(horizontal = 11.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "ID +62",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.primary,
                                            fontFamily = JetBrainsMonoFontFamily
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(0.75.dp)
                                            .fillMaxHeight()
                                            .background(hairlineColor)
                                    )

                                    Spacer(modifier = Modifier.width(10.dp))

                                    BasicTextField(
                                        value = phoneLocalInput,
                                        onValueChange = {
                                            phoneLocalInput = it
                                            viewModel.onPhoneNumberChange(if (it.isBlank()) "" else "+62 $it")
                                        },
                                        textStyle = TextStyle(
                                            color = colors.textPrimary,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        singleLine = true,
                                        cursorBrush = SolidColor(colors.primary),
                                        decorationBox = { innerTextField ->
                                            Box(contentAlignment = Alignment.CenterStart) {
                                                if (phoneLocalInput.isEmpty()) {
                                                    Text(
                                                        text = "812xxxxxxxxx",
                                                        fontSize = 12.sp,
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        color = colors.textMuted
                                                    )
                                                }
                                                innerTextField()
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // Email Utama (Terkunci)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surfaceInset,
                            border = BorderStroke(0.75.dp, hairlineColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = null,
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = uiState.userProfile?.email?.ifBlank { "Belum ada email" } ?: "Belum ada email",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Terkunci",
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Email Utama",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 10.5.sp,
                                    color = colors.textMuted
                                )
                            }
                        }
                    }
                }
            }

            // 2. Kartu Tautan Sosial Media (Atelier Monochrome)
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TAUTAN SOSIAL MEDIA",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textMuted,
                        letterSpacing = 1.4.sp
                    )

                    Text(
                        text = "Tampil di Profil",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 10.5.sp,
                        color = colors.textMuted
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = cardSurface,
                    border = BorderStroke(0.75.dp, hairlineColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Instagram",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (igUsername.isNotBlank()) "Terhubung" else "Belum Terhubung",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (igUsername.isNotBlank()) colors.emeraldText else colors.textMuted
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.surfaceInset,
                                border = BorderStroke(0.75.dp, hairlineColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_instagram),
                                        contentDescription = "Instagram",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "instagram.com/",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.5.sp,
                                        color = colors.textMuted
                                    )
                                    BasicTextField(
                                        value = igUsername,
                                        onValueChange = {
                                            igUsername = it
                                            viewModel.onInstagramUrlChange(if (it.isBlank()) "" else "https://instagram.com/$it")
                                        },
                                        textStyle = TextStyle(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            color = colors.textPrimary,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        singleLine = true,
                                        cursorBrush = SolidColor(colors.primary),
                                        decorationBox = { innerTextField ->
                                            Box(contentAlignment = Alignment.CenterStart) {
                                                if (igUsername.isEmpty()) {
                                                    Text(
                                                        text = "username",
                                                        fontFamily = PlusJakartaSansFontFamily,
                                                        fontSize = 12.sp,
                                                        color = colors.textMuted
                                                    )
                                                }
                                                innerTextField()
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (igUsername.isNotEmpty()) {
                                        IconButton(
                                            onClick = {
                                                igUsername = ""
                                                viewModel.clearInstagramUrl()
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Hapus",
                                                tint = colors.textMuted,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "TikTok",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (tiktokUsername.isNotBlank()) "Terhubung" else "Belum Terhubung",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (tiktokUsername.isNotBlank()) colors.emeraldText else colors.textMuted
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.surfaceInset,
                                border = BorderStroke(0.75.dp, hairlineColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_tiktok),
                                        contentDescription = "TikTok",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "tiktok.com/@",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.5.sp,
                                        color = colors.textMuted
                                    )
                                    BasicTextField(
                                        value = tiktokUsername,
                                        onValueChange = {
                                            tiktokUsername = it
                                            viewModel.onTiktokUrlChange(if (it.isBlank()) "" else "https://tiktok.com/@$it")
                                        },
                                        textStyle = TextStyle(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            color = colors.textPrimary,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        singleLine = true,
                                        cursorBrush = SolidColor(colors.primary),
                                        decorationBox = { innerTextField ->
                                            Box(contentAlignment = Alignment.CenterStart) {
                                                if (tiktokUsername.isEmpty()) {
                                                    Text(
                                                        text = "username",
                                                        fontFamily = PlusJakartaSansFontFamily,
                                                        fontSize = 12.sp,
                                                        color = colors.textMuted
                                                    )
                                                }
                                                innerTextField()
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (tiktokUsername.isNotEmpty()) {
                                        IconButton(
                                            onClick = {
                                                tiktokUsername = ""
                                                viewModel.clearTiktokUrl()
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Hapus",
                                                tint = colors.textMuted,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Pratinjau:",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 10.sp,
                                color = colors.textMuted
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            if (igUsername.isNotBlank()) {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.surfaceInset,
                                    border = BorderStroke(0.75.dp, hairlineColor)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_instagram),
                                            contentDescription = null,
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "@$igUsername",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 10.sp,
                                            color = colors.textPrimary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            if (tiktokUsername.isNotBlank()) {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.surfaceInset,
                                    border = BorderStroke(0.75.dp, hairlineColor)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_tiktok),
                                            contentDescription = null,
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "@$tiktokUsername",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 10.sp,
                                            color = colors.textPrimary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                            if (igUsername.isBlank() && tiktokUsername.isBlank()) {
                                Text(
                                    text = "Belum ada sosmed ditautkan",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 10.sp,
                                    color = colors.textMuted,
                                    fontStyle = FontStyle.Italic
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
