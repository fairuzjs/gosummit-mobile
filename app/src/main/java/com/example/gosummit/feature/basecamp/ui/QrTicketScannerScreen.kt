package com.example.gosummit.feature.basecamp.ui

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gosummit.core.common.GoSummitNotificationLayer
import com.example.gosummit.core.common.LocalGoSummitNotifications
import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.domain.model.OriginPostCatalog
import com.example.gosummit.domain.model.TicketVerificationLookup
import com.example.gosummit.feature.basecamp.viewmodel.QrCheckInViewModel
import com.example.gosummit.ui.theme.AlpineEmeraldDark
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

private data class QrAtelierPalette(
    val cardSurface: Color,
    val insetSurface: Color,
    val sheetContainer: Color,
    val sheetCard: Color,
    val hairline: Color,
    val controlSurface: Color,
    val emeraldGlow: Color,
    val emeraldBorder: Color
)

@Composable
private fun rememberQrAtelierPalette(isDark: Boolean): QrAtelierPalette = remember(isDark) {
    if (isDark) {
        QrAtelierPalette(
            cardSurface = Color(0xFF121C30),
            insetSurface = Color(0xFF0B1322),
            sheetContainer = Color(0xFF0E1729),
            sheetCard = Color(0xFF142036),
            hairline = Color.White.copy(alpha = 0.08f),
            controlSurface = Color.White.copy(alpha = 0.05f),
            emeraldGlow = AlpineEmeraldDark.copy(alpha = 0.14f),
            emeraldBorder = AlpineEmeraldDark.copy(alpha = 0.34f)
        )
    } else {
        QrAtelierPalette(
            cardSurface = Color.White,
            insetSurface = Color(0xFFF8FAFC),
            sheetContainer = Color.White,
            sheetCard = Color(0xFFF6F8FC),
            hairline = Color(0xFFE2E8F0),
            controlSurface = Color(0xFFF1F5F9),
            emeraldGlow = Color(0xFF059669).copy(alpha = 0.08f),
            emeraldBorder = Color(0xFF059669).copy(alpha = 0.28f)
        )
    }
}

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrTicketScannerScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QrCheckInViewModel = viewModel()
) {
    val colors = GoSummitThemeColors.current
    val palette = rememberQrAtelierPalette(colors.isDark)
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    val snackbar = LocalGoSummitNotifications.current
    val coroutineScope = rememberCoroutineScope()

    val reducedMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var isTorchEnabled by remember { mutableStateOf(false) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(state.successMessage, state.errorMessage) {
        val msg = state.successMessage ?: state.errorMessage
        if (msg != null) {
            snackbar.showSnackbar(
                message = msg,
                status = if (state.successMessage != null) NotificationStatus.Success else NotificationStatus.Error
            )
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.bg,
        topBar = {
            QrScannerAtelierTopBar(
                hasFlash = hasCameraPermission && boundCamera?.cameraInfo?.hasFlashUnit() == true,
                isTorchEnabled = isTorchEnabled,
                palette = palette,
                onBack = onNavigateBack,
                onToggleTorch = {
                    val next = !isTorchEnabled
                    isTorchEnabled = next
                    boundCamera?.cameraControl?.enableTorch(next)
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Hero Camera Viewfinder (Precision Corner Brackets + Ambient Laser Sweep)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(352.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF060B16))
                    .border(0.75.dp, palette.hairline, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (hasCameraPermission) {
                    val scannerPaused = state.isScannerPaused || state.lookupResult != null
                    CameraQrPreviewView(
                        isPaused = scannerPaused,
                        onCameraBound = { boundCamera = it },
                        onQrDetected = viewModel::onQrCodeDetected,
                        modifier = Modifier.fillMaxSize()
                    )

                    QrCornerBracketOverlay(
                        accentColor = if (state.isLookingUp) colors.warningText else Color(0xFF34D399),
                        animateSweep = !scannerPaused && !state.isLookingUp && !reducedMotion,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Top subtle live indicator pill
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 14.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF060B16).copy(alpha = 0.72f))
                            .border(0.75.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        state.isLookingUp -> colors.warningText
                                        scannerPaused -> Color(0xFF94A3B8)
                                        else -> Color(0xFF34D399)
                                    }
                                )
                        )
                        Text(
                            text = when {
                                state.isLookingUp -> "MEMERIKSA TIKET"
                                scannerPaused -> "SCANNER DIJEDA"
                                else -> "SIAP MEMINDAI QR"
                            },
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.92f),
                            letterSpacing = 0.8.sp
                        )
                    }

                    // Bottom viewfinder guide pill
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF060B16).copy(alpha = 0.76f))
                            .border(0.75.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (state.isLookingUp) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(13.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFF34D399)
                            )
                            Text(
                                text = "Memverifikasi di server...",
                                fontFamily = PlusJakartaSansFontFamily,
                                color = Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = null,
                                tint = Color(0xFF34D399),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Posisikan QR E-Ticket di dalam bingkai",
                                fontFamily = PlusJakartaSansFontFamily,
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.padding(horizontal = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(0.75.dp, Color.White.copy(alpha = 0.14f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = Color(0xFF34D399),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Text(
                            text = "Izin Kamera Diperlukan",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Aktifkan kamera untuk memindai QR SIMAKSI pendaki, atau masukkan kode tiket di bawah.",
                            fontFamily = PlusJakartaSansFontFamily,
                            color = Color(0xFF94A3B8),
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(AlpineEmeraldDark)
                                .clickable { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) }
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "Izinkan Kamera",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // 2. Compact Inline Manual Code Input Dock
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "INPUT KODE SIMAKSI MANUAL",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textMuted,
                    letterSpacing = 1.1.sp
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(palette.cardSurface)
                        .border(0.75.dp, palette.hairline, RoundedCornerShape(15.dp))
                        .padding(start = 14.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BasicTextField(
                        value = state.manualCodeInput,
                        onValueChange = viewModel::onManualCodeChange,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(onSearch = { viewModel.lookupManualCode() }),
                        textStyle = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            color = colors.textPrimary
                        ),
                        cursorBrush = SolidColor(colors.emerald),
                        modifier = Modifier.weight(1f),
                        decorationBox = { innerTextField ->
                            if (state.manualCodeInput.isEmpty()) {
                                Text(
                                    text = "GOSUMMIT-2026-XXXXXX",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.5.sp,
                                    color = colors.textMuted.copy(alpha = 0.6f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            innerTextField()
                        }
                    )

                    val canSubmit = !state.isLookingUp && state.manualCodeInput.isNotBlank()
                    Box(
                        modifier = Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (canSubmit) AlpineEmeraldDark else palette.controlSurface)
                            .clickable(enabled = canSubmit, onClick = viewModel::lookupManualCode)
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.isLookingUp) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Text(
                                text = "Periksa",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = if (canSubmit) Color.White else colors.textMuted
                            )
                        }
                    }
                }

                Text(
                    text = "Gunakan jika layar ponsel pendaki buram atau QR sulit terbaca.",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.5.sp,
                    color = colors.textMuted
                )
            }

            // 3. Compact 2-Column Posko Verification Flow Strip
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ALUR VERIFIKASI POSKO",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textMuted,
                    letterSpacing = 1.1.sp
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.cardSurface)
                        .border(0.75.dp, palette.hairline, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    PoskoFlowStepColumn(
                        stepCode = "01 · NAIK",
                        title = "Check-in Posko",
                        subtitle = "Cocokkan KTP → status Sedang Mendaki",
                        accentColor = colors.emeraldText,
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .width(0.75.dp)
                            .height(48.dp)
                            .background(palette.hairline)
                    )

                    PoskoFlowStepColumn(
                        stepCode = "02 · TURUN",
                        title = "Check-out Posko",
                        subtitle = "Scan ulang → status Pendakian Selesai",
                        accentColor = colors.skyAccent,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    // 100% Solid Opaque Ticket Verification Detail Bottom Sheet
    val lookup = state.lookupResult
    if (lookup != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { if (!state.isProcessingAction) viewModel.dismissLookupResult() },
            sheetState = sheetState,
            containerColor = palette.sheetContainer,
            dragHandle = {
                BottomSheetDefaults.DragHandle(
                    color = colors.textMuted.copy(alpha = 0.35f)
                )
            }
        ) {
            GoSummitNotificationLayer()
            TicketVerificationSheetContent(
                lookup = lookup,
                verifiedPaxCount = state.verifiedPaxCount,
                isProcessing = state.isProcessingAction,
                palette = palette,
                onCopyCode = { code ->
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText("Kode SIMAKSI", code))
                    coroutineScope.launch {
                        snackbar.showSnackbar("Kode tiket disalin: $code", status = NotificationStatus.Success)
                    }
                },
                onCallPhone = { phone ->
                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                    runCatching { context.startActivity(dialIntent) }
                },
                onIncrementPax = viewModel::incrementVerifiedPax,
                onDecrementPax = viewModel::decrementVerifiedPax,
                onConfirmCheckIn = viewModel::confirmCheckIn,
                onConfirmCheckOut = viewModel::confirmCheckOut,
                onScanNext = viewModel::dismissLookupResult
            )
        }
    }
}

@Composable
private fun QrScannerAtelierTopBar(
    hasFlash: Boolean,
    isTorchEnabled: Boolean,
    palette: QrAtelierPalette,
    onBack: () -> Unit,
    onToggleTorch: () -> Unit
) {
    val colors = GoSummitThemeColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.bg)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(palette.controlSurface)
                        .border(0.75.dp, palette.hairline, CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column {
                    Text(
                        text = "Verifikasi Tiket QR",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = colors.textPrimary,
                        letterSpacing = (-0.3).sp
                    )
                    Text(
                        text = "POSKO CHECK-IN · CHECK-OUT",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.sp,
                        color = colors.textMuted,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            if (hasFlash) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (isTorchEnabled) colors.warningBg else palette.controlSurface)
                        .border(
                            0.75.dp,
                            if (isTorchEnabled) colors.warningBorder else palette.hairline,
                            CircleShape
                        )
                        .clickable(onClick = onToggleTorch),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isTorchEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                        contentDescription = "Senter",
                        tint = if (isTorchEnabled) colors.warningText else colors.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        HorizontalDivider(thickness = 0.75.dp, color = palette.hairline)
    }
}

@Composable
private fun PoskoFlowStepColumn(
    stepCode: String,
    title: String,
    subtitle: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = GoSummitThemeColors.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = stepCode,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = accentColor,
            letterSpacing = 0.7.sp
        )
        Text(
            text = title,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = colors.textPrimary
        )
        Text(
            text = subtitle,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            color = colors.textMuted
        )
    }
}

@Composable
private fun QrCornerBracketOverlay(
    accentColor: Color,
    animateSweep: Boolean,
    modifier: Modifier = Modifier
) {
    val sweepFraction = if (animateSweep) {
        val transition = rememberInfiniteTransition(label = "qr_laser_sweep")
        transition.animateFloat(
            initialValue = 0.10f,
            targetValue = 0.90f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2300, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "qr_laser_y"
        ).value
    } else {
        0.5f
    }

    Canvas(modifier = modifier) {
        val boxSide = 218.dp.toPx().coerceAtMost(size.minDimension * 0.74f)
        val left = (size.width - boxSide) * 0.5f
        val top = (size.height - boxSide) * 0.5f
        val right = left + boxSide
        val bottom = top + boxSide
        val cornerRadius = 20.dp.toPx()

        // Dim exterior around scan window
        val windowPath = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(left, top, right, bottom),
                    cornerRadius = CornerRadius(cornerRadius, cornerRadius)
                )
            )
        }
        clipPath(windowPath, clipOp = ClipOp.Difference) {
            drawRect(color = Color(0xFF040812).copy(alpha = 0.54f))
        }

        // Subtle hairline frame
        drawRoundRect(
            color = Color.White.copy(alpha = 0.12f),
            topLeft = Offset(left, top),
            size = Size(boxSide, boxSide),
            cornerRadius = CornerRadius(cornerRadius, cornerRadius),
            style = Stroke(width = 1.dp.toPx())
        )

        // 4 Precision Corner L-Brackets
        val arm = 28.dp.toPx()
        val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        val bracketPaths = listOf(
            Path().apply {
                moveTo(left, top + arm)
                lineTo(left, top + cornerRadius)
                quadraticTo(left, top, left + cornerRadius, top)
                lineTo(left + arm, top)
            },
            Path().apply {
                moveTo(right - arm, top)
                lineTo(right - cornerRadius, top)
                quadraticTo(right, top, right, top + cornerRadius)
                lineTo(right, top + arm)
            },
            Path().apply {
                moveTo(left, bottom - arm)
                lineTo(left, bottom - cornerRadius)
                quadraticTo(left, bottom, left + cornerRadius, bottom)
                lineTo(left + arm, bottom)
            },
            Path().apply {
                moveTo(right - arm, bottom)
                lineTo(right - cornerRadius, bottom)
                quadraticTo(right, bottom, right, bottom - cornerRadius)
                lineTo(right, bottom - arm)
            }
        )
        bracketPaths.forEach { drawPath(path = it, color = accentColor, style = stroke) }

        // Smooth horizontal emerald laser sweep inside window
        if (animateSweep) {
            val laserY = top + (boxSide * sweepFraction)
            val pad = 14.dp.toPx()
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        accentColor.copy(alpha = 0.85f),
                        Color.Transparent
                    ),
                    startX = left + pad,
                    endX = right - pad
                ),
                start = Offset(left + pad, laserY),
                end = Offset(right - pad, laserY),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@OptIn(ExperimentalGetImage::class)
@Composable
private fun CameraQrPreviewView(
    isPaused: Boolean,
    onCameraBound: (Camera) -> Unit,
    onQrDetected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor = remember { Executors.newSingleThreadExecutor() }
    val scanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
        BarcodeScanning.getClient(options)
    }
    var pausedRef by remember { mutableStateOf(isPaused) }
    pausedRef = isPaused

    DisposableEffect(Unit) {
        onDispose {
            runCatching { scanner.close() }
            runCatching { executor.shutdown() }
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener(
                {
                    runCatching {
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }
                        val analysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                            .also { imageAnalysis ->
                                imageAnalysis.setAnalyzer(executor) { imageProxy ->
                                    val mediaImage = imageProxy.image
                                    if (pausedRef || mediaImage == null) {
                                        imageProxy.close()
                                        return@setAnalyzer
                                    }
                                    val inputImage = InputImage.fromMediaImage(
                                        mediaImage,
                                        imageProxy.imageInfo.rotationDegrees
                                    )
                                    scanner.process(inputImage)
                                        .addOnSuccessListener { barcodes ->
                                            val rawValue = barcodes.firstOrNull()?.rawValue?.trim()
                                            if (!rawValue.isNullOrBlank() && !pausedRef) {
                                                onQrDetected(rawValue)
                                            }
                                        }
                                        .addOnCompleteListener {
                                            imageProxy.close()
                                        }
                                }
                            }
                        cameraProvider.unbindAll()
                        val camera = cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            analysis
                        )
                        onCameraBound(camera)
                    }
                },
                ContextCompat.getMainExecutor(ctx)
            )
            previewView
        }
    )
}

private data class VerificationHeaderState(
    val title: String,
    val subtitle: String,
    val pillLabel: String,
    val pillBg: Color,
    val pillBorder: Color,
    val accentColor: Color
)

@Composable
private fun TicketVerificationSheetContent(
    lookup: TicketVerificationLookup,
    verifiedPaxCount: Int,
    isProcessing: Boolean,
    palette: QrAtelierPalette,
    onCopyCode: (String) -> Unit,
    onCallPhone: (String) -> Unit,
    onIncrementPax: () -> Unit,
    onDecrementPax: () -> Unit,
    onConfirmCheckIn: () -> Unit,
    onConfirmCheckOut: () -> Unit,
    onScanNext: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val ticket = lookup.ticket
    val manifest = remember(ticket) { OriginPostCatalog.buildManifestPassengers(ticket) }
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID")) }
    val displayTicketCode = ticket.ticketCode.ifBlank { ticket.id }

    val header = when {
        !lookup.isAllowedInScope -> VerificationHeaderState(
            title = "Di Luar Wilayah Kelola",
            subtitle = "Tiket ini terdaftar untuk ${ticket.mountainName.ifBlank { "gunung lain" }}, bukan wilayah posko Anda.",
            pillLabel = "Ditolak",
            pillBg = colors.dangerBg,
            pillBorder = colors.dangerBorder,
            accentColor = colors.dangerText
        )
        ticket.isCancelled -> VerificationHeaderState(
            title = "Tiket Dibatalkan",
            subtitle = "Tiket sudah dibatalkan dan tidak dapat digunakan untuk pendakian.",
            pillLabel = "Dibatalkan",
            pillBg = colors.dangerBg,
            pillBorder = colors.dangerBorder,
            accentColor = colors.dangerText
        )
        ticket.isCompleted -> VerificationHeaderState(
            title = "Pendakian Selesai",
            subtitle = ticket.checkedOutAt.takeIf { it > 0L }?.let {
                "Check-out tercatat ${dateFmt.format(Date(it))}"
            } ?: "Rombongan sudah menyelesaikan pendakian.",
            pillLabel = "Selesai",
            pillBg = colors.infoBg,
            pillBorder = colors.infoBorder,
            accentColor = colors.skyAccent
        )
        ticket.isCheckedIn -> VerificationHeaderState(
            title = "Sedang Mendaki",
            subtitle = buildString {
                if (ticket.checkedInAt > 0L) append("Check-in ${dateFmt.format(Date(ticket.checkedInAt))}")
                if (ticket.checkedInByName.isNotBlank()) append(" · ${ticket.checkedInByName}")
                if (isEmpty()) append("Siap konfirmasi check-out saat rombongan turun.")
            },
            pillLabel = "Checked-in",
            pillBg = colors.warningBg,
            pillBorder = colors.warningBorder,
            accentColor = colors.warningText
        )
        else -> VerificationHeaderState(
            title = "Siap Check-in",
            subtitle = "Cocokkan KTP fisik pendaki dengan manifest rombongan di bawah.",
            pillLabel = "Tiket Valid",
            pillBg = colors.emeraldBg,
            pillBorder = colors.emeraldBorder,
            accentColor = colors.emeraldText
        )
    }

    val canCheckIn = lookup.isAllowedInScope && ticket.isValidForCheckIn
    val canCheckOut = lookup.isAllowedInScope && ticket.isCheckedIn
    val emergencyName = lookup.booking?.emergencyContactName?.trim().orEmpty()
    val emergencyPhone = lookup.booking?.emergencyContactPhone?.trim().orEmpty()
    val hasEmergency = emergencyName.isNotBlank() || emergencyPhone.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Clean Editorial Header (No heavy banner box, no X close button)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = header.title,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = colors.textPrimary,
                    letterSpacing = (-0.4).sp,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(10.dp))

                // Semantic Status Pill
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(header.pillBg)
                        .border(0.75.dp, header.pillBorder, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(header.accentColor)
                    )
                    Text(
                        text = header.pillLabel,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        color = header.accentColor
                    )
                }
            }

            // 1-Tap Copyable Ticket Code
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onCopyCode(displayTicketCode) }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = displayTicketCode,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = colors.textSecondary
                )
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Salin Kode Tiket",
                    tint = colors.textMuted,
                    modifier = Modifier.size(13.dp)
                )
            }

            Text(
                text = header.subtitle,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = colors.textSecondary
            )
        }

        // 2. Slim Inline Date Warning Callout (only if date mismatch)
        if (lookup.isDateMismatchWarning && !lookup.dateWarningMessage.isNullOrBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.warningBg)
                    .border(0.75.dp, colors.warningBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = colors.warningText,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = lookup.dateWarningMessage,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = colors.warningText,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Unified Mountain & Climbing Summary Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(palette.sheetCard)
                .border(0.75.dp, palette.hairline, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mountain & Post Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.emeraldGlow)
                        .border(0.75.dp, palette.emeraldBorder, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Terrain,
                        contentDescription = null,
                        tint = colors.emeraldText,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ticket.mountainName.ifBlank { ticket.mountainId },
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (ticket.originPostName.isNotBlank()) {
                        val gateSuffix = ticket.originGate.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()
                        Text(
                            text = "${ticket.originPostName}$gateSuffix",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 0.75.dp, color = palette.hairline)

            // 2-Column Climbing Date & Quota Telemetry
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1.25f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "TANGGAL PENDAKIAN",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 9.5.sp,
                        color = colors.textMuted,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = ticket.climbingDate.ifBlank { "-" },
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.textPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .width(0.75.dp)
                        .height(30.dp)
                        .background(palette.hairline)
                )

                Column(
                    modifier = Modifier.weight(0.95f),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (ticket.verifiedPaxCount > 0 && (ticket.isCheckedIn || ticket.isCompleted)) {
                            "HADIR AKTUAL"
                        } else {
                            "KUOTA TIKET"
                        },
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 9.5.sp,
                        color = colors.textMuted,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = if (ticket.verifiedPaxCount > 0 && (ticket.isCheckedIn || ticket.isCompleted)) {
                            "${ticket.verifiedPaxCount}/${ticket.ticketQuantity} Pendaki"
                        } else {
                            "${ticket.ticketQuantity} Pendaki"
                        },
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.textPrimary
                    )
                }
            }

            // Clickable Emergency Contact Line (if available)
            if (hasEmergency) {
                HorizontalDivider(thickness = 0.75.dp, color = palette.hairline)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "KONTAK DARURAT",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp,
                            color = colors.textMuted,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = listOf(emergencyName, emergencyPhone)
                                .filter { it.isNotBlank() }
                                .joinToString(" · "),
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.5.sp,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (emergencyPhone.isNotBlank()) {
                        Spacer(modifier = Modifier.width(10.dp))
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.controlSurface)
                                .border(0.75.dp, palette.hairline, CircleShape)
                                .clickable { onCallPhone(emergencyPhone) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Hubungi Kontak Darurat",
                                tint = colors.emeraldText,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Hubungi",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }

        // 4. Precision Manifest Rombongan (KTP Check List)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MANIFEST ROMBONGAN",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    color = colors.textMuted,
                    letterSpacing = 1.0.sp
                )
                Text(
                    text = "${manifest.size} ORANG",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    color = colors.emeraldText,
                    letterSpacing = 0.6.sp
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.sheetCard)
                    .border(0.75.dp, palette.hairline, RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                manifest.forEachIndexed { index, pax ->
                    if (index > 0) {
                        HorizontalDivider(thickness = 0.75.dp, color = palette.hairline)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(palette.controlSurface)
                                .border(0.75.dp, palette.hairline, RoundedCornerShape(9.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = pax.indexNumber.removeSuffix("."),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = colors.textSecondary
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Text(
                                    text = pax.name,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (pax.isLeader) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(palette.emeraldGlow)
                                            .border(0.75.dp, palette.emeraldBorder, CircleShape)
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "KETUA",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp,
                                            color = colors.emeraldText,
                                            letterSpacing = 0.6.sp
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "NIK ${pax.formattedNik}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.5.sp,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }
        }

        // 5. Tactile Actual Attendance Stepper (Check-in mode only)
        if (canCheckIn) {
            val maxPax = ticket.ticketQuantity.coerceAtLeast(1)
            val canDecrement = verifiedPaxCount > 1 && !isProcessing
            val canIncrement = verifiedPaxCount < maxPax && !isProcessing

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.sheetCard)
                    .border(0.75.dp, palette.hairline, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Pendaki Hadir Aktual",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Sesuai kapasitas tiket maks. $maxPax orang",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.5.sp,
                        color = colors.textMuted
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.insetSurface)
                        .border(0.75.dp, palette.hairline, RoundedCornerShape(12.dp))
                        .padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (canDecrement) palette.controlSurface else Color.Transparent)
                            .clickable(enabled = canDecrement, onClick = onDecrementPax),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Kurangi",
                            tint = if (canDecrement) colors.textPrimary else colors.textMuted.copy(alpha = 0.35f),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Text(
                        text = "$verifiedPaxCount",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = colors.emeraldText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(30.dp)
                    )

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (canIncrement) palette.controlSurface else Color.Transparent)
                            .clickable(enabled = canIncrement, onClick = onIncrementPax),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Tambah",
                            tint = if (canIncrement) colors.textPrimary else colors.textMuted.copy(alpha = 0.35f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // 6. Action Footer
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (canCheckIn) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(AlpineEmeraldDark)
                        .clickable(enabled = !isProcessing, onClick = onConfirmCheckIn),
                    contentAlignment = Alignment.Center
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(19.dp),
                            strokeWidth = 2.2.dp,
                            color = Color.White
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Verifikasi & Check-in Naik",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            } else if (canCheckOut) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(colors.primarySolid)
                        .clickable(enabled = !isProcessing, onClick = onConfirmCheckOut),
                    contentAlignment = Alignment.Center
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(19.dp),
                            strokeWidth = 2.2.dp,
                            color = Color.White
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Konfirmasi Check-out Turun",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Secondary / Close & Scan Next Button
            val isOnlyAction = !canCheckIn && !canCheckOut
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isOnlyAction) 50.dp else 44.dp)
                    .clip(RoundedCornerShape(if (isOnlyAction) 15.dp else 13.dp))
                    .background(if (isOnlyAction) AlpineEmeraldDark else palette.controlSurface)
                    .then(
                        if (!isOnlyAction) {
                            Modifier.border(0.75.dp, palette.hairline, RoundedCornerShape(13.dp))
                        } else {
                            Modifier
                        }
                    )
                    .clickable(enabled = !isProcessing, onClick = onScanNext),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Scan Tiket Berikutnya",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = if (isOnlyAction) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = if (isOnlyAction) 14.5.sp else 13.5.sp,
                    color = if (isOnlyAction) Color.White else colors.textPrimary
                )
            }
        }
    }
}
