package com.example.gosummit.feature.tickets.ui

import com.example.gosummit.core.common.GoSummitModalItem
import com.example.gosummit.core.common.GoSummitModalVisibility
import com.example.gosummit.core.common.GoSummitNotificationLayer
import com.example.gosummit.core.common.GoSummitDialog
import com.example.gosummit.core.common.GoSummitDialogIconBadge
import com.example.gosummit.core.common.GoSummitDismissButton
import com.example.gosummit.core.common.GoSummitConfirmButton
import com.example.gosummit.core.common.GoSummitConfirmationDialog
import com.example.gosummit.core.common.LocalGoSummitNotifications
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import com.example.gosummit.core.common.TicketDetailShimmer
import com.example.gosummit.core.common.pressScale
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AddToHomeScreen
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gosummit.core.common.ErrorStateView
import com.example.gosummit.core.common.GoSummitOutlinedButton
import com.example.gosummit.core.common.GoSummitPrimaryButton
import com.example.gosummit.core.common.GoSummitTextField
import com.example.gosummit.core.common.OriginPostPrefs
import com.example.gosummit.core.common.QRCodeGenerator
import com.example.gosummit.core.common.Resource
import com.example.gosummit.core.widget.ClimbingCountdownHelper
import com.example.gosummit.core.widget.TicketWidgetPinHelper
import com.example.gosummit.core.widget.TicketWidgetSyncManager
import com.example.gosummit.domain.model.OriginPostCatalog
import com.example.gosummit.domain.model.OriginPostPreset
import com.example.gosummit.domain.model.Ticket
import com.example.gosummit.feature.tickets.viewmodel.TicketDetailViewModel
import com.example.gosummit.ui.theme.AlpineBlueAccent
import com.example.gosummit.ui.theme.AlpineSkyAccent
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily
import com.example.gosummit.ui.theme.ambientAlpineBackdrop
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun Context.findTicketActivity(): Activity? {
    var cur = this
    while (cur is ContextWrapper) {
        if (cur is Activity) return cur
        cur = cur.baseContext
    }
    return null
}

private fun copyTicketCodeToClipboard(context: Context, code: String): Boolean {
    return try {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return false
        clipboard.setPrimaryClip(ClipData.newPlainText("Kode SIMAKSI GoSummit", code))
        true
    } catch (_: Throwable) {
        false
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketDetailScreen(
    ticketId: String,
    onNavigateBack: () -> Unit,
    onNavigateHome: () -> Unit,
    modifier: Modifier = Modifier,
    fromPayment: Boolean = false,
    viewModel: TicketDetailViewModel = viewModel()
) {
    LaunchedEffect(ticketId) {
        viewModel.loadTicket(ticketId)
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = LocalGoSummitNotifications.current

    val uiState by viewModel.uiState.collectAsState()
    val colors = GoSummitThemeColors.current

    val isPinSupported = remember { TicketWidgetPinHelper.isPinSupported(context) }
    var hasActiveWidget by remember { mutableStateOf(TicketWidgetPinHelper.hasActiveWidgets(context)) }
    var hasOfferedPostPaymentWidget by rememberSaveable(ticketId, fromPayment) { mutableStateOf(false) }
    var showPinWidgetDialog by rememberSaveable(ticketId, fromPayment) { mutableStateOf(false) }

    var isBrightnessBoosted by rememberSaveable(ticketId) { mutableStateOf(false) }
    var showOriginPostSheet by remember { mutableStateOf(false) }
    var showQrZoomDialog by remember { mutableStateOf(false) }
    var justCopiedCode by remember { mutableStateOf(false) }

    // Brightness boost management with safe restoration
    val activity = remember(context) { context.findTicketActivity() }
    var originalBrightness by remember {
        mutableFloatStateOf(
            activity?.window?.attributes?.screenBrightness
                ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        )
    }
    val shouldForceMaxBrightness = isBrightnessBoosted || showQrZoomDialog
    DisposableEffect(shouldForceMaxBrightness, activity) {
        if (activity != null) {
            val lp = activity.window.attributes
            if (shouldForceMaxBrightness) {
                originalBrightness = lp.screenBrightness
                lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
                activity.window.attributes = lp
            } else {
                lp.screenBrightness = originalBrightness
                activity.window.attributes = lp
            }
        }
        onDispose {
            if (activity != null && shouldForceMaxBrightness) {
                val lp = activity.window.attributes
                lp.screenBrightness = originalBrightness
                activity.window.attributes = lp
            }
        }
    }

    LaunchedEffect(justCopiedCode) {
        if (justCopiedCode) {
            delay(2000)
            justCopiedCode = false
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasActiveWidget = TicketWidgetPinHelper.hasActiveWidgets(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val triggerPinWidget: () -> Unit = {
        val launched = TicketWidgetPinHelper.requestPinWidget(context)
        if (!launched) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    "Launcher HP belum mendukung pin otomatis. Tekan lama layar utama -> Widget -> GoSummit."
                )
            }
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .ambientAlpineBackdrop(),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Tiket Digital Pendakian",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = colors.headerContent,
                        fontSize = 17.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = colors.headerContent
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = uiState.ticketResult,
            contentKey = { state ->
                when (state) {
                    is Resource.Loading -> "loading"
                    is Resource.Success -> "success"
                    is Resource.Error -> "error"
                    else -> "idle"
                }
            },
            transitionSpec = {
                fadeIn(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)) togetherWith
                    fadeOut(animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing))
            },
            label = "ticket_detail_content_state",
            modifier = Modifier.fillMaxSize()
        ) { animatedRes ->
            when (animatedRes) {
                is Resource.Loading -> {
                    TicketDetailShimmer(modifier = Modifier.padding(innerPadding))
                }

                is Resource.Success -> {
                    val ticket = animatedRes.data
                val mountain = uiState.mountain
                val qrPayload = remember(ticket.id, ticket.qrTokenHash, ticket.ticketCode) {
                    OriginPostCatalog.resolveQrPayload(ticket)
                }
                val qrBitmap = remember(qrPayload) {
                    QRCodeGenerator.generateQRCodeBitmap(qrPayload, sizePx = 512)
                }

                val isValid = ticket.ticketStatus == "valid" || ticket.ticketStatus.isBlank()
                val isCheckedIn = ticket.ticketStatus == "used"
                val isCompleted = ticket.ticketStatus == "completed"
                val isUpcomingOrToday = ClimbingCountdownHelper.calculate(ticket.climbingDate)?.isPast != true

                // Sync cached Posko Asal (for offline/demo continuity) & Active Widget
                LaunchedEffect(ticket.id, ticket.bookingId) {
                    OriginPostPrefs.getOriginPost(context, ticket.id, ticket.bookingId)?.let { cached ->
                        if (ticket.originPostName.isBlank()) {
                            viewModel.applyCachedOriginPost(cached)
                        }
                    }
                }
                LaunchedEffect(
                    ticket.id,
                    ticket.ticketStatus,
                    ticket.originPostCode,
                    ticket.originPostName,
                    ticket.originGate,
                    mountain?.elevationMeters
                ) {
                    TicketWidgetSyncManager.syncFromTicketIfActive(
                        context = context,
                        ticket = ticket,
                        elevationMeters = mountain?.elevationMeters ?: 0
                    )
                    if (fromPayment && isValid && isUpcomingOrToday && !hasOfferedPostPaymentWidget) {
                        hasOfferedPostPaymentWidget = true
                        if (isPinSupported && !hasActiveWidget) {
                            showPinWidgetDialog = true
                        }
                    }
                }

                val activeOrigin = remember(ticket, mountain, uiState.customOriginOverride) {
                    val override = uiState.customOriginOverride
                    OriginPostCatalog.resolveOriginPost(
                        mountainName = ticket.mountainName,
                        storedCode = ticket.originPostCode.ifBlank { override?.code.orEmpty() },
                        storedName = ticket.originPostName.ifBlank { override?.name.orEmpty() },
                        storedGate = ticket.originGate.ifBlank { override?.gate.orEmpty() },
                        mountainLocation = mountain?.location.orEmpty()
                    )
                }
                val routeInfo = remember(ticket.mountainName, mountain) {
                    OriginPostCatalog.resolveDestinationRoute(
                        mountainName = ticket.mountainName,
                        elevationMeters = mountain?.elevationMeters ?: 0
                    )
                }
                val manifestPassengers = remember(ticket) {
                    OriginPostCatalog.buildManifestPassengers(ticket)
                }
                val displayTicketCode = remember(ticket.ticketCode, ticket.id) {
                    ticket.ticketCode.ifBlank {
                        "GOSUMMIT-2026-${ticket.id.takeLast(6).uppercase()}"
                    }
                }
                val telemetryDate = remember(ticket.climbingDate) {
                    OriginPostCatalog.formatTelemetryDate(ticket.climbingDate)
                }
                val paxLabel = remember(ticket.ticketQuantity, manifestPassengers.size) {
                    OriginPostCatalog.formatPaxLabel(
                        ticket.ticketQuantity.coerceAtLeast(manifestPassengers.size)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(12.dp))

                    // ==============================================================
                    // 1. AIRLINE-STYLE BOARDING PASS CARD
                    // ==============================================================
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        border = BorderStroke(1.dp, colors.border),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (colors.isDark) 0.dp else 4.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {

                            // --------------------------------------------------------------
                            // SEGMEN ATAS: ROUTE DECK (ALPINE BLUE HEADER)
                            // --------------------------------------------------------------
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color(0xFF1D4ED8),
                                                Color(0xFF1E3A8A),
                                                Color(0xFF172554)
                                            )
                                        )
                                    )
                                    .padding(horizontal = 18.dp, vertical = 18.dp)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    // Top Label + Status Pill
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Terrain,
                                                contentDescription = null,
                                                tint = Color(0xFF93C5FD),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "GOSUMMIT • HIKING PASS",
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 11.sp,
                                                letterSpacing = 0.9.sp,
                                                color = Color.White.copy(alpha = 0.92f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        if (isCompleted || isCheckedIn || !isValid) {
                                            Spacer(modifier = Modifier.width(8.dp))

                                            BoardingStatusBadge(
                                                isValid = isValid,
                                                isCheckedIn = isCheckedIn,
                                                isCompleted = isCompleted
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(18.dp))

                                    // Route Deck: POSKO ASAL (3-Letter) ---> PUNCAK (3-Letter)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // LEFT: Interactive Custom POSKO ASAL
                                        val originPostInteraction = remember { MutableInteractionSource() }
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .pressScale(interactionSource = originPostInteraction, pressedScale = 0.96f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable(
                                                    interactionSource = originPostInteraction,
                                                    indication = LocalIndication.current
                                                ) {
                                                    if (isValid) {
                                                        showOriginPostSheet = true
                                                    } else {
                                                        coroutineScope.launch {
                                                            snackbarHostState.showSnackbar(
                                                                "Posko asal hanya bisa diubah pada tiket aktif."
                                                            )
                                                        }
                                                    }
                                                }
                                                .padding(vertical = 4.dp, horizontal = 2.dp),
                                            horizontalAlignment = Alignment.Start
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = "POSKO ASAL",
                                                    fontFamily = PlusJakartaSansFontFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 10.sp,
                                                    letterSpacing = 0.8.sp,
                                                    color = Color(0xFFBFDBFE)
                                                )
                                                if (isValid) {
                                                    Surface(
                                                        shape = RoundedCornerShape(4.dp),
                                                        color = Color.White.copy(alpha = 0.16f)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Edit,
                                                                contentDescription = "Ubah Posko Asal",
                                                                tint = Color.White,
                                                                modifier = Modifier.size(9.dp)
                                                            )
                                                            Text(
                                                                text = "Ubah",
                                                                fontFamily = PlusJakartaSansFontFamily,
                                                                fontSize = 8.5.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = Color.White
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            AnimatedContent(
                                                targetState = activeOrigin.code,
                                                transitionSpec = {
                                                    (slideInVertically(animationSpec = tween(220, easing = FastOutSlowInEasing)) { h -> h / 2 } +
                                                        fadeIn(animationSpec = tween(200))) togetherWith
                                                        (slideOutVertically(animationSpec = tween(160, easing = FastOutSlowInEasing)) { h -> -h / 2 } +
                                                            fadeOut(animationSpec = tween(140)))
                                                },
                                                label = "origin_code_swap"
                                            ) { codeText ->
                                                Text(
                                                    text = codeText,
                                                    fontFamily = PlusJakartaSansFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 31.sp,
                                                    lineHeight = 34.sp,
                                                    color = Color.White,
                                                    maxLines = 1
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            AnimatedContent(
                                                targetState = activeOrigin.name,
                                                transitionSpec = {
                                                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(140))
                                                },
                                                label = "origin_name_swap"
                                            ) { originNameText ->
                                                Text(
                                                    text = originNameText,
                                                    fontFamily = PlusJakartaSansFontFamily,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 12.sp,
                                                    color = Color(0xFFE2E8F0),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        // CENTER: Elevation Pill + Dotted Connector + SIMAKSI
                                        Column(
                                            modifier = Modifier.padding(horizontal = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = Color(0xFF0B132B).copy(alpha = 0.6f),
                                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                                            ) {
                                                Text(
                                                    text = routeInfo.elevationBadge,
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp,
                                                    color = Color(0xFFDBEAFE),
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(6.dp))

                                            // Dotted arrow line
                                            DottedRouteArrow(
                                                modifier = Modifier
                                                    .width(76.dp)
                                                    .height(12.dp)
                                            )

                                            Spacer(modifier = Modifier.height(4.dp))

                                            Text(
                                                text = "SIMAKSI",
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 10.sp,
                                                letterSpacing = 1.sp,
                                                color = Color(0xFF34D399)
                                            )
                                        }

                                        // RIGHT: PUNCAK (Destination Peak)
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(vertical = 4.dp, horizontal = 2.dp),
                                            horizontalAlignment = Alignment.End
                                        ) {
                                            Text(
                                                text = "PUNCAK",
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 10.sp,
                                                letterSpacing = 0.8.sp,
                                                color = Color(0xFFBFDBFE)
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = routeInfo.code,
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 31.sp,
                                                lineHeight = 34.sp,
                                                color = Color(0xFF60A5FA),
                                                maxLines = 1
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = routeInfo.shortName,
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.sp,
                                                color = Color.White,
                                                textAlign = TextAlign.End,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))
                                    HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                                    Spacer(modifier = Modifier.height(14.dp))

                                    // 4-Column Telemetry Bar
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        TelemetryColumn(
                                            label = "TANGGAL",
                                            value = telemetryDate,
                                            modifier = Modifier.weight(1.1f),
                                            alignment = Alignment.Start
                                        )
                                        TelemetryColumn(
                                            label = "GATE",
                                            value = activeOrigin.gate,
                                            animateValueChange = true,
                                            modifier = Modifier
                                                .weight(1.15f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable(enabled = isValid) { showOriginPostSheet = true },
                                            alignment = Alignment.Start
                                        )
                                        TelemetryColumn(
                                            label = "CHECK-IN",
                                            value = "07:00",
                                            valueColor = Color(0xFF34D399),
                                            modifier = Modifier.weight(0.85f),
                                            alignment = Alignment.Start
                                        )
                                        TelemetryColumn(
                                            label = "PAX",
                                            value = paxLabel,
                                            modifier = Modifier.weight(0.9f),
                                            alignment = Alignment.End
                                        )
                                    }
                                }
                            }

                            // --------------------------------------------------------------
                            // PERFORATED TEAR LINE 1 (NOTCHES + DASHED LINE)
                            // --------------------------------------------------------------
                            PerforatedTearDivider(
                                surfaceColor = colors.surface,
                                cutoutBgColor = colors.bg,
                                lineColor = colors.border
                            )

                            // --------------------------------------------------------------
                            // SEGMEN TENGAH: QR STUB (KODE TIKET + QR + BOOST KECERAHAN)
                            // --------------------------------------------------------------
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp)
                            ) {
                                // Ticket Code Bar + Salin Button
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.surfaceInset,
                                    border = BorderStroke(1.dp, colors.border)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 14.dp, end = 8.dp, top = 7.dp, bottom = 7.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = displayTicketCode,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            letterSpacing = 0.4.sp,
                                            color = colors.skyAccent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )

                                        Spacer(modifier = Modifier.width(8.dp))

                                        val copyBg by animateColorAsState(
                                            targetValue = if (justCopiedCode) colors.emeraldBg else colors.surfaceElevated,
                                            animationSpec = tween(220),
                                            label = "copy_btn_bg"
                                        )
                                        val copyBorder by animateColorAsState(
                                            targetValue = if (justCopiedCode) colors.emeraldBorder else colors.border,
                                            animationSpec = tween(220),
                                            label = "copy_btn_border"
                                        )
                                        val copyTextColor by animateColorAsState(
                                            targetValue = if (justCopiedCode) colors.emeraldText else colors.textPrimary,
                                            animationSpec = tween(220),
                                            label = "copy_btn_text"
                                        )
                                        val copyInteraction = remember { MutableInteractionSource() }

                                        Surface(
                                            onClick = {
                                                val copied = copyTicketCodeToClipboard(context, displayTicketCode)
                                                if (copied) {
                                                    justCopiedCode = true
                                                    coroutineScope.launch {
                                                        snackbarHostState.showSnackbar("Kode tiket $displayTicketCode disalin.")
                                                    }
                                                }
                                            },
                                            interactionSource = copyInteraction,
                                            modifier = Modifier.pressScale(interactionSource = copyInteraction),
                                            shape = RoundedCornerShape(9.dp),
                                            color = copyBg,
                                            border = BorderStroke(1.dp, copyBorder)
                                        ) {
                                            AnimatedContent(
                                                targetState = justCopiedCode,
                                                transitionSpec = {
                                                    (scaleIn(
                                                        initialScale = 0.85f,
                                                        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium)
                                                    ) + fadeIn(animationSpec = tween(160))) togetherWith
                                                        (fadeOut(animationSpec = tween(120)))
                                                },
                                                label = "copy_btn_state_swap"
                                            ) { copiedState ->
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (copiedState) Icons.Default.Check else Icons.Default.ContentCopy,
                                                        contentDescription = "Salin Kode",
                                                        tint = copyTextColor,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Text(
                                                        text = if (copiedState) "Tersalin" else "Salin",
                                                        fontFamily = PlusJakartaSansFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.5.sp,
                                                        color = copyTextColor
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Side-by-Side: Crisp 128dp QR Code (Left) + Instructions & Brightness Boost (Right)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    // Crisp Pure White Scannable QR Container (128x128dp QR inside) + Brightness Boost Aura
                                    val qrBorderColor by animateColorAsState(
                                        targetValue = if (isBrightnessBoosted) Color(0xFFF59E0B) else colors.border,
                                        animationSpec = tween(durationMillis = 240),
                                        label = "qr_border_color"
                                    )
                                    val qrBorderWidth by animateDpAsState(
                                        targetValue = if (isBrightnessBoosted) 2.5.dp else 1.5.dp,
                                        animationSpec = tween(durationMillis = 220),
                                        label = "qr_border_width"
                                    )
                                    val qrHaloFade by animateFloatAsState(
                                        targetValue = if (isBrightnessBoosted) 1f else 0f,
                                        animationSpec = tween(durationMillis = 260),
                                        label = "qr_halo_fade"
                                    )
                                    val qrCardInteraction = remember { MutableInteractionSource() }

                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.size(144.dp)
                                        ) {
                                            if (isBrightnessBoosted) {
                                                val haloTransition = rememberInfiniteTransition(label = "qr_boost_halo")
                                                val haloPulseScale = haloTransition.animateFloat(
                                                    initialValue = 1f,
                                                    targetValue = 1.06f,
                                                    animationSpec = infiniteRepeatable(
                                                        animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                                                        repeatMode = RepeatMode.Reverse
                                                    ),
                                                    label = "qr_boost_halo_scale"
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .size(138.dp)
                                                        .graphicsLayer {
                                                            val s = haloPulseScale.value
                                                            scaleX = s
                                                            scaleY = s
                                                            alpha = 0.28f * qrHaloFade
                                                        }
                                                        .clip(RoundedCornerShape(18.dp))
                                                        .background(Color(0xFFF59E0B))
                                                )
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(16.dp),
                                                color = Color.White,
                                                shadowElevation = if (colors.isDark) 0.dp else 4.dp,
                                                border = BorderStroke(
                                                    width = qrBorderWidth,
                                                    color = qrBorderColor
                                                ),
                                                modifier = Modifier
                                                    .size(136.dp)
                                                    .pressScale(
                                                        interactionSource = qrCardInteraction,
                                                        enabled = qrBitmap != null
                                                    )
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .clickable(
                                                        interactionSource = qrCardInteraction,
                                                        indication = LocalIndication.current,
                                                        enabled = qrBitmap != null
                                                    ) {
                                                        showQrZoomDialog = true
                                                    }
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .padding(4.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (qrBitmap != null) {
                                                        Image(
                                                            bitmap = qrBitmap,
                                                            contentDescription = "QR Code E-Tiket GoSummit",
                                                            filterQuality = FilterQuality.None,
                                                            contentScale = ContentScale.Fit,
                                                            modifier = Modifier.size(128.dp)
                                                        )
                                                    } else {
                                                        Text(
                                                            text = "QR Gagal Dimuat",
                                                            fontSize = 11.sp,
                                                            color = Color(0xFF0F172A),
                                                            textAlign = TextAlign.Center
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(5.dp))

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable(enabled = qrBitmap != null) { showQrZoomDialog = true }
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ZoomIn,
                                                contentDescription = null,
                                                tint = colors.skyAccent,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "Perbesar QR",
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.skyAccent
                                            )
                                        }
                                    }

                                    // Right Column: BOARDING ZONE A + Instructions + Boost Kecerahan
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(7.dp),
                                            color = colors.infoBg,
                                            border = BorderStroke(1.dp, colors.infoBorder)
                                        ) {
                                            Text(
                                                text = "BOARDING ZONE A",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                letterSpacing = 0.6.sp,
                                                color = colors.skyAccent,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }

                                        Text(
                                            text = buildAnnotatedString {
                                                withStyle(
                                                    SpanStyle(
                                                        color = colors.textSecondary,
                                                        fontWeight = FontWeight.Normal
                                                    )
                                                ) {
                                                    append("Tunjukkan QR ini kepada petugas ")
                                                }
                                                withStyle(
                                                    SpanStyle(
                                                        color = colors.textPrimary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                ) {
                                                    append("Posko Registrasi.")
                                                }
                                            },
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp
                                        )

                                        val boostBg by animateColorAsState(
                                            targetValue = if (isBrightnessBoosted) Color(0xFFF59E0B) else colors.warningBg,
                                            animationSpec = tween(220),
                                            label = "boost_bg"
                                        )
                                        val boostBorderColor by animateColorAsState(
                                            targetValue = if (isBrightnessBoosted) Color(0xFFD97706) else colors.warningBorder,
                                            animationSpec = tween(220),
                                            label = "boost_border"
                                        )
                                        val boostTextColor by animateColorAsState(
                                            targetValue = if (isBrightnessBoosted) Color(0xFF0F172A) else colors.warningText,
                                            animationSpec = tween(220),
                                            label = "boost_text"
                                        )
                                        val boostInteraction = remember { MutableInteractionSource() }

                                        Surface(
                                            onClick = {
                                                isBrightnessBoosted = !isBrightnessBoosted
                                                coroutineScope.launch {
                                                    snackbarHostState.showSnackbar(
                                                        if (isBrightnessBoosted) {
                                                            "Kecerahan layar dimaksimalkan agar QR mudah dipindai."
                                                        } else {
                                                            "Kecerahan layar dikembalikan ke pengaturan semula."
                                                        }
                                                    )
                                                }
                                            },
                                            interactionSource = boostInteraction,
                                            shape = RoundedCornerShape(11.dp),
                                            color = boostBg,
                                            border = BorderStroke(1.dp, boostBorderColor),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .pressScale(interactionSource = boostInteraction)
                                        ) {
                                            AnimatedContent(
                                                targetState = isBrightnessBoosted,
                                                transitionSpec = {
                                                    fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(140))
                                                },
                                                label = "boost_btn_label_swap"
                                            ) { boosted ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 10.dp, vertical = 9.dp),
                                                    horizontalArrangement = Arrangement.Center,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = if (boosted) "☀️ Kecerahan Penuh" else "☀️ Boost Kecerahan",
                                                        fontFamily = PlusJakartaSansFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.5.sp,
                                                        color = boostTextColor,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // --------------------------------------------------------------
                            // PERFORATED TEAR LINE 2 (SEPARATOR BEFORE MANIFEST)
                            // --------------------------------------------------------------
                            PerforatedTearDivider(
                                surfaceColor = colors.surface,
                                cutoutBgColor = colors.bg,
                                lineColor = colors.border
                            )

                            // --------------------------------------------------------------
                            // SEGMEN BAWAH: HIKER MANIFEST
                            // --------------------------------------------------------------
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp)
                            ) {
                                Text(
                                    text = "HIKER MANIFEST (${manifestPassengers.size} ORANG)",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.8.sp,
                                    color = colors.skyAccent
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    manifestPassengers.forEach { passenger ->
                                        PassengerManifestRow(passenger = passenger)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // ==============================================================
                    // 2. SAFETY & INSURANCE BADGE
                    // ==============================================================
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.emeraldBg,
                        border = BorderStroke(1.dp, colors.emeraldBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = colors.emeraldText,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Izin Resmi & Asuransi Aktif",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = colors.emeraldText
                                )
                                Text(
                                    text = "SIMAKSI ini terintegrasi dengan posko registrasi resmi (${activeOrigin.name}) dan proteksi asuransi keselamatan.",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.sp,
                                    color = colors.textPrimary.copy(alpha = 0.88f),
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // ==============================================================
                    // 3. HOME SCREEN WIDGET CTA CARD (FOR ACTIVE TICKETS)
                    // ==============================================================
                    if (isValid && isUpcomingOrToday) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.surface),
                            border = BorderStroke(1.dp, colors.infoBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.infoBg,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.Widgets,
                                                contentDescription = null,
                                                tint = colors.skyAccent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (hasActiveWidget) "Widget Timeline Terpasang" else "Pantau dari Layar Utama HP",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = if (hasActiveWidget) {
                                                "Countdown H- dan akses QR tiket otomatis tersinkron ke layar utama."
                                            } else {
                                                "Pasang widget countdown pendakian & akses cepat QR Code di Home Screen HP."
                                            },
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 11.5.sp,
                                            color = colors.textSecondary,
                                            lineHeight = 15.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedButton(
                                    onClick = triggerPinWidget,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(42.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, colors.skyAccent),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.skyAccent)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.AddToHomeScreen,
                                        contentDescription = null,
                                        tint = colors.skyAccent,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (hasActiveWidget) {
                                            "Tambah Widget Lagi ke Layar Utama"
                                        } else {
                                            "Pasang Widget ke Layar Utama"
                                        },
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        color = colors.skyAccent
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // ==============================================================
                    // 4. NAVIGATION BUTTONS
                    // ==============================================================
                    GoSummitPrimaryButton(
                        text = "Kembali ke Beranda Utama ➔",
                        onClick = onNavigateHome
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    GoSummitOutlinedButton(
                        text = "Lihat Riwayat Pemesanan",
                        onClick = onNavigateBack
                    )

                    Spacer(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .height(28.dp)
                    )
                }

                // --------------------------------------------------------------
                // DIALOG / SHEETS
                // --------------------------------------------------------------
                if (showOriginPostSheet) {
                    OriginPostPickerBottomSheet(
                        mountainName = routeInfo.fullName,
                        mountainLocation = mountain?.location.orEmpty(),
                        currentCode = activeOrigin.code,
                        currentName = activeOrigin.name,
                        currentGate = activeOrigin.gate,
                        onDismiss = { showOriginPostSheet = false },
                        onSave = { newCode, newName, newGate ->
                            viewModel.updateOriginPost(
                                rawCode = newCode,
                                rawName = newName,
                                rawGate = newGate
                            ) { saved ->
                                OriginPostPrefs.saveOriginPost(
                                    context = context,
                                    ticketId = ticket.id,
                                    bookingId = ticket.bookingId,
                                    post = saved
                                )
                                TicketWidgetSyncManager.syncFromTicketIfActive(
                                    context = context,
                                    ticket = ticket.copy(
                                        originPostCode = saved.code,
                                        originPostName = saved.name,
                                        originGate = saved.gate
                                    ),
                                    elevationMeters = mountain?.elevationMeters ?: 0
                                )
                                showOriginPostSheet = false
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        "Posko asal diperbarui: ${saved.code} • ${saved.name} (${saved.gate})"
                                    )
                                }
                            }
                        }
                    )
                }

                GoSummitModalItem(qrBitmap?.takeIf { showQrZoomDialog }) { retainedQrBitmap ->
                    GoSummitDialog(
                        onDismissRequest = { showQrZoomDialog = false },
                        properties = DialogProperties(usePlatformDefaultWidth = false)
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth(0.90f)
                                .padding(12.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.surface),
                            border = BorderStroke(1.dp, colors.border)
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "QR Check-in Resmi",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = "${activeOrigin.code} ➔ ${routeInfo.code} • $displayTicketCode",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 11.sp,
                                            color = colors.skyAccent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(
                                        onClick = { showQrZoomDialog = false },
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(colors.surfaceInset)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Tutup",
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = Color.White,
                                    border = BorderStroke(2.dp, AlpineBlueAccent.copy(alpha = 0.25f)),
                                    modifier = Modifier.size(268.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Image(
                                            bitmap = retainedQrBitmap,
                                            contentDescription = "QR Code Diperbesar",
                                            filterQuality = FilterQuality.None,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = "Kecerahan layar otomatis dimaksimalkan agar scanner petugas Posko Registrasi dapat membaca tiket dengan cepat.",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }

                GoSummitModalVisibility(showPinWidgetDialog) {
                    GoSummitConfirmationDialog(
                        onDismissRequest = { showPinWidgetDialog = false },
                        containerColor = colors.surface,
                        icon = {
                            GoSummitDialogIconBadge(
                                imageVector = Icons.Default.Widgets,
                                tint = colors.skyAccent,
                                containerColor = colors.infoBg,
                                borderColor = colors.infoBorder
                            )
                        },
                        title = {
                            Text(
                                text = "Pasang Widget ke Layar Utama?",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = colors.textPrimary
                            )
                        },
                        text = {
                            Text(
                                text = "Pembayaran berhasil dan tiket SIMAKSI Anda sudah terbit! Pasang widget GoSummit di layar utama HP untuk memantau hitung mundur H- pendakian dan membuka QR Code lebih cepat.",
                                fontFamily = PlusJakartaSansFontFamily,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        },
                        confirmButton = {
                            GoSummitConfirmButton(
                                onClick = {
                                    showPinWidgetDialog = false
                                    triggerPinWidget()
                                }) {
                                Text("Pasang Widget", fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            GoSummitDismissButton(onClick = { showPinWidgetDialog = false }) {
                                Text("Nanti Saja")
                            }
                        }
                    )
                }
            }

                is Resource.Error -> {
                    val errorMessage = animatedRes.message.ifBlank { "Gagal memuat tiket." }
                    ErrorStateView(
                        message = errorMessage,
                        onRetryClick = { viewModel.loadTicket(ticketId) }
                    )
                }

                else -> Unit
            }
        }
    }
}

@Composable
private fun BoardingStatusBadge(
    isValid: Boolean,
    isCheckedIn: Boolean = false,
    isCompleted: Boolean
) {
    val bgColor = when {
        isCompleted -> Color(0xFF1E3A8A).copy(alpha = 0.85f)
        isCheckedIn -> Color(0xFF92400E).copy(alpha = 0.88f)
        isValid -> Color(0xFF064E3B).copy(alpha = 0.78f)
        else -> Color(0xFF7F1D1D).copy(alpha = 0.82f)
    }
    val borderColor = when {
        isCompleted -> Color(0xFF60A5FA).copy(alpha = 0.65f)
        isCheckedIn -> Color(0xFFFBBF24).copy(alpha = 0.72f)
        isValid -> Color(0xFF10B981).copy(alpha = 0.65f)
        else -> Color(0xFFFCA5A5).copy(alpha = 0.6f)
    }
    val dotColor = when {
        isCompleted -> Color(0xFF60A5FA)
        isCheckedIn -> Color(0xFFFBBF24)
        isValid -> Color(0xFF34D399)
        else -> Color(0xFFFCA5A5)
    }
    val label = when {
        isCompleted -> "SELESAI"
        isCheckedIn -> "SEDANG MENDAKI"
        isValid -> "RESMI VALID"
        else -> "TIDAK AKTIF"
    }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp,
                letterSpacing = 0.4.sp,
                color = dotColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DottedRouteArrow(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val midY = size.height / 2f
        val startX = 4.dp.toPx()
        val endX = size.width - 7.dp.toPx()

        // Left origin circle dot
        drawCircle(
            color = Color(0xFF93C5FD),
            radius = 2.6.dp.toPx(),
            center = Offset(startX, midY)
        )

        // Dashed route connector line
        drawLine(
            color = Color.White.copy(alpha = 0.55f),
            start = Offset(startX + 4.dp.toPx(), midY),
            end = Offset(endX, midY),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
        )

        // Right chevron / arrowhead
        val arrowTipX = size.width - 2.dp.toPx()
        val arrowSize = 3.5.dp.toPx()
        val path = Path().apply {
            moveTo(arrowTipX - arrowSize, midY - arrowSize)
            lineTo(arrowTipX, midY)
            lineTo(arrowTipX - arrowSize, midY + arrowSize)
        }
        drawPath(
            path = path,
            color = Color(0xFF60A5FA),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        )
    }
}

@Composable
private fun TelemetryColumn(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = Color.White,
    alignment: Alignment.Horizontal = Alignment.Start,
    animateValueChange: Boolean = false
) {
    Column(
        modifier = modifier.padding(vertical = 2.dp),
        horizontalAlignment = alignment
    ) {
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 9.5.sp,
            letterSpacing = 0.7.sp,
            color = Color(0xFF93C5FD),
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(3.dp))
        if (animateValueChange) {
            AnimatedContent(
                targetState = value,
                transitionSpec = {
                    (slideInVertically(animationSpec = tween(200)) { h -> h / 2 } + fadeIn(tween(180))) togetherWith
                        (slideOutVertically(animationSpec = tween(150)) { h -> -h / 2 } + fadeOut(tween(130)))
                },
                label = "telemetry_value_$label"
            ) { animatedVal ->
                Text(
                    text = animatedVal,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    color = valueColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PerforatedTearDivider(
    surfaceColor: Color,
    cutoutBgColor: Color,
    lineColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(22.dp)
            .background(surfaceColor),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .offset(x = (-10).dp)
                .clip(CircleShape)
                .background(cutoutBgColor)
                .border(1.dp, lineColor, CircleShape)
        )

        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
        ) {
            drawLine(
                color = lineColor,
                start = Offset(0f, 0f),
                end = Offset(size.width, 0f),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
                strokeWidth = 2f
            )
        }

        Box(
            modifier = Modifier
                .size(20.dp)
                .offset(x = 10.dp)
                .clip(CircleShape)
                .background(cutoutBgColor)
                .border(1.dp, lineColor, CircleShape)
        )
    }
}

@Composable
private fun PassengerManifestRow(
    passenger: com.example.gosummit.domain.model.ManifestPassenger
) {
    val colors = GoSummitThemeColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceInset,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontFamily = PlusJakartaSansFontFamily
                            )
                        ) {
                            append("${passenger.indexNumber} ${passenger.name}")
                        }
                        if (passenger.isLeader) {
                            append("  ")
                            withStyle(
                                SpanStyle(
                                    color = colors.skyAccent,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.5.sp
                                )
                            ) {
                                append("[KETUA]")
                            }
                        }
                    },
                    fontSize = 13.5.sp,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "NIK: ${passenger.formattedNik}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.3.sp,
                    color = colors.textSecondary
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = passenger.seatTag,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = if (passenger.isLeader) colors.emeraldText else colors.textSecondary,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OriginPostPickerBottomSheet(
    mountainName: String,
    mountainLocation: String,
    currentCode: String,
    currentName: String,
    currentGate: String,
    onDismiss: () -> Unit,
    onSave: (code: String, name: String, gate: String) -> Unit
) {
    val colors = GoSummitThemeColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val presets = remember(mountainName, mountainLocation) {
        OriginPostCatalog.getOriginPresetsForMountain(mountainName, mountainLocation)
    }

    var customName by remember(currentName) { mutableStateOf(currentName) }
    var customCode by remember(currentCode) { mutableStateOf(currentCode) }
    var customGate by remember(currentGate) { mutableStateOf(currentGate) }
    var isCodeManuallyEdited by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.textPrimary
    ) {
        GoSummitNotificationLayer()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Atur Posko Asal Keberangkatan",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Pilih jalur posko resmi atau ketik custom posko masuk $mountainName.",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup",
                        tint = colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "POSKO RESMI TERSEDIA",
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.5.sp,
                letterSpacing = 0.7.sp,
                color = colors.skyAccent
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { preset: OriginPostPreset ->
                    val isSelected = customName.equals(preset.name, ignoreCase = true) &&
                        customCode.equals(preset.code, ignoreCase = true)
                    Surface(
                        onClick = {
                            customName = preset.name
                            customCode = preset.code
                            customGate = preset.gate
                            isCodeManuallyEdited = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) colors.infoBg else colors.surfaceInset,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) colors.primarySolid else colors.border
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) colors.primarySolid else colors.surfaceElevated
                                ) {
                                    Text(
                                        text = preset.code,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp,
                                        color = if (isSelected) Color.White else colors.skyAccent,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = preset.name,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "Gate: ${preset.gate}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.5.sp,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Terpilih",
                                    tint = colors.skyAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "CUSTOM POSKO ASAL SENDIRI",
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.5.sp,
                letterSpacing = 0.7.sp,
                color = colors.emeraldText
            )

            Spacer(modifier = Modifier.height(8.dp))

            GoSummitTextField(
                value = customName,
                onValueChange = { updated ->
                    customName = updated
                    if (!isCodeManuallyEdited || updated.isBlank()) {
                        customCode = OriginPostCatalog.suggestThreeLetterCode(updated)
                        if (updated.isBlank()) isCodeManuallyEdited = false
                    }
                },
                label = "Nama Posko / Jalur",
                placeholder = "Contoh: Via Torean atau Basecamp Selo",
                leadingIcon = Icons.Default.LocationOn,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.weight(0.95f)) {
                    GoSummitTextField(
                        value = customCode,
                        onValueChange = { typed ->
                            val clean = OriginPostCatalog.sanitizeThreeLetterCode(typed)
                            customCode = clean
                            isCodeManuallyEdited = clean.isNotBlank()
                        },
                        label = "Kode 3 Huruf",
                        placeholder = "SBL",
                        leadingIcon = Icons.Default.Route,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )
                }
                Box(modifier = Modifier.weight(1.35f)) {
                    GoSummitTextField(
                        value = customGate,
                        onValueChange = { gateInput ->
                            customGate = gateInput.uppercase().take(12)
                        },
                        label = "Gate / Posko",
                        placeholder = "POSKO 01",
                        leadingIcon = Icons.Default.Terrain,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = {
                    val safeName = customName.trim().ifBlank { presets.first().name }
                    val safeCode = OriginPostCatalog.sanitizeThreeLetterCode(customCode)
                        .ifBlank { OriginPostCatalog.suggestThreeLetterCode(safeName) }
                    val safeGate = customGate.trim().uppercase().ifBlank { "POSKO 01" }
                    onSave(safeCode, safeName, safeGate)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AlpineBlueAccent,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Simpan Posko Asal",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
