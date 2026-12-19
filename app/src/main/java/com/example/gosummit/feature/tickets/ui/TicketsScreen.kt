package com.example.gosummit.feature.tickets.ui

import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.core.common.GoSummitConfirmButton
import com.example.gosummit.core.common.GoSummitDialogIconBadge
import com.example.gosummit.core.common.GoSummitModalItem
import com.example.gosummit.core.common.GoSummitNotificationLayer
import com.example.gosummit.core.common.GoSummitDismissButton
import com.example.gosummit.core.common.GoSummitConfirmationDialog
import com.example.gosummit.core.common.LocalGoSummitNotifications
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gosummit.core.common.AnimatedCounterText
import com.example.gosummit.core.common.EmptyStateView
import com.example.gosummit.core.common.ErrorStateView
import com.example.gosummit.core.common.Formatters
import com.example.gosummit.core.common.Resource
import com.example.gosummit.core.common.TicketsShimmerList
import com.example.gosummit.core.common.pressScale
import com.example.gosummit.core.widget.TicketWidgetSyncManager
import com.example.gosummit.domain.model.Booking
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.gosummit.core.util.ImageUtils
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary

import com.example.gosummit.feature.booking.ui.components.rememberDeadlineNow
import com.example.gosummit.feature.tickets.viewmodel.TicketsViewModel
import com.example.gosummit.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketsScreen(
    onNavigateToBookingDetail: (String) -> Unit,
    onNavigateToExplore: () -> Unit,
    onNavigateToTicketDetail: (String) -> Unit = onNavigateToBookingDetail,
    isTabActive: Boolean = true,
    modifier: Modifier = Modifier,
    viewModel: TicketsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = GoSummitThemeColors.current
    val context = LocalContext.current
    val snackbarHostState = LocalGoSummitNotifications.current
    val bookingsListState = rememberLazyListState()
    val allBookings = remember(uiState.bookingsResult) {
        (uiState.bookingsResult as? Resource.Success<List<Booking>>)?.data.orEmpty()
    }
    val nowMs = rememberDeadlineNow(allBookings)

    LaunchedEffect(isTabActive) {
        if (isTabActive) {
            viewModel.refreshIfInMemoryMode()
        }
    }

    LaunchedEffect(uiState.bookingsResult) {
        val res = uiState.bookingsResult
        if (res is Resource.Success) {
            TicketWidgetSyncManager.syncFromBookingsList(context, res.data)
        }
    }

    LaunchedEffect(allBookings, nowMs) {
        if (allBookings.any { it.isPaymentExpired(nowMs) }) {
            viewModel.syncExpiredBookings(allBookings, nowMs)
        }
    }

    // Filter status tab: "all", "active", "completed", "pending", "expired", "cancelled"
    var selectedFilter by rememberSaveable { mutableStateOf("all") }
    var bookingToReview by remember { mutableStateOf<Booking?>(null) }

    LaunchedEffect(uiState.message, uiState.error) {
        val msg = uiState.message ?: uiState.error
        if (msg != null) {
            snackbarHostState.showSnackbar(msg, status = if (uiState.message != null) NotificationStatus.Success else NotificationStatus.Error)
            viewModel.clearFeedback()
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
                        text = "Riwayat Pemesanan",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        fontSize = 20.sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val res = uiState.bookingsResult
            val ticketsStateKey = when (res) {
                is Resource.Loading -> "loading"
                is Resource.Success -> if (res.data.isEmpty()) "empty" else "content"
                is Resource.Error -> "error"
                else -> "idle"
            }

            AnimatedContent(
                targetState = ticketsStateKey,
                transitionSpec = {
                    fadeIn(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)) togetherWith
                        fadeOut(animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing))
                },
                label = "tickets_content_state",
                modifier = Modifier.fillMaxSize()
            ) { stateKey ->
                when (stateKey) {
                    "loading" -> {
                        TicketsShimmerList()
                    }
                    "empty" -> {
                        EmptyStateView(
                            title = "Belum Ada Riwayat Pemesanan",
                            message = "Anda belum memiliki tiket atau reservasi pendakian. Yuk rencanakan pendakian pertamamu!",
                            icon = Icons.Default.ConfirmationNumber,
                            actionButtonText = "Jelajahi Gunung",
                            onActionClick = onNavigateToExplore
                        )
                    }
                    "content" -> {
                        // Filter Logic using effective status so expired pending_payment reflects immediately
                        val filteredBookings = remember(allBookings, selectedFilter, nowMs) {
                            when (selectedFilter) {
                                "active" -> allBookings.filter { it.resolveEffectiveStatus(nowMs) == "confirmed" }
                                "completed" -> allBookings.filter { it.resolveEffectiveStatus(nowMs) == "completed" }
                                "pending" -> allBookings.filter { it.resolveEffectiveStatus(nowMs) == "pending_payment" }
                                "expired" -> allBookings.filter { it.resolveEffectiveStatus(nowMs) == "expired" }
                                "cancelled" -> allBookings.filter { it.resolveEffectiveStatus(nowMs) == "cancelled" }
                                else -> allBookings
                            }
                        }

                        val activeCount = remember(allBookings, nowMs) {
                            allBookings.count { it.resolveEffectiveStatus(nowMs) == "confirmed" }
                        }
                        val completedCount = remember(allBookings, nowMs) {
                            allBookings.count { it.resolveEffectiveStatus(nowMs) == "completed" }
                        }
                        val pendingCount = remember(allBookings, nowMs) {
                            allBookings.count { it.resolveEffectiveStatus(nowMs) == "pending_payment" }
                        }
                        val expiredCount = remember(allBookings, nowMs) {
                            allBookings.count { it.resolveEffectiveStatus(nowMs) == "expired" }
                        }
                        val cancelledCount = remember(allBookings, nowMs) {
                            allBookings.count { it.resolveEffectiveStatus(nowMs) == "cancelled" }
                        }

                        Column(modifier = Modifier.fillMaxSize()) {
                            // Quick Status Filter Chips
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 20.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilterChipItem(
                                    label = "Semua",
                                    count = allBookings.size,
                                    isSelected = selectedFilter == "all",
                                    activeColor = colors.skyAccent,
                                    onClick = { selectedFilter = "all" }
                                )
                                FilterChipItem(
                                    label = "Tiket Aktif",
                                    count = activeCount,
                                    isSelected = selectedFilter == "active",
                                    activeColor = colors.emeraldText,
                                    onClick = { selectedFilter = "active" }
                                )
                                FilterChipItem(
                                    label = "Selesai",
                                    count = completedCount,
                                    isSelected = selectedFilter == "completed",
                                    activeColor = colors.skyAccent,
                                    onClick = { selectedFilter = "completed" }
                                )
                                FilterChipItem(
                                    label = "Menunggu Bayar",
                                    count = pendingCount,
                                    isSelected = selectedFilter == "pending",
                                    activeColor = colors.warningText,
                                    onClick = { selectedFilter = "pending" }
                                )
                                FilterChipItem(
                                    label = "Kedaluwarsa",
                                    count = expiredCount,
                                    isSelected = selectedFilter == "expired",
                                    activeColor = colors.dangerText,
                                    onClick = { selectedFilter = "expired" }
                                )
                                FilterChipItem(
                                    label = "Dibatalkan",
                                    count = cancelledCount,
                                    isSelected = selectedFilter == "cancelled",
                                    activeColor = colors.dangerText,
                                    onClick = { selectedFilter = "cancelled" }
                                )
                            }

                            AnimatedContent(
                                targetState = filteredBookings.isEmpty(),
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(durationMillis = 200)) togetherWith
                                        fadeOut(animationSpec = tween(durationMillis = 150))
                                },
                                label = "tickets_filtered_list_state",
                                modifier = Modifier.fillMaxSize()
                            ) { isFilteredEmpty ->
                                if (isFilteredEmpty) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(40.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(
                                                imageVector = Icons.Default.ConfirmationNumber,
                                                contentDescription = null,
                                                tint = colors.textMuted.copy(alpha = 0.6f),
                                                modifier = Modifier.size(48.dp)
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text(
                                                text = "Tidak ada transaksi di kategori ini",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.textSecondary,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                } else {
                                    LazyColumn(
                                        state = bookingsListState,
                                        contentPadding = PaddingValues(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 100.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        items(
                                            items = filteredBookings,
                                            key = { it.id },
                                            contentType = { "booking_ticket_card" }
                                        ) { booking ->
                                            val effectiveStatus = booking.resolveEffectiveStatus(nowMs)
                                            val isTicketReady = effectiveStatus == "confirmed" || effectiveStatus == "completed"
                                            BookingTicketCardItem(
                                                booking = booking,
                                                nowMs = nowMs,
                                                modifier = Modifier.animateItem(
                                                    fadeInSpec = tween(durationMillis = 200),
                                                    placementSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                                    fadeOutSpec = tween(durationMillis = 160)
                                                ),
                                                onClick = {
                                                    if (isTicketReady) {
                                                        onNavigateToTicketDetail(booking.id)
                                                    } else {
                                                        onNavigateToBookingDetail(booking.id)
                                                    }
                                                },
                                                onCancelClick = {
                                                    viewModel.requestCancelBooking(booking)
                                                },
                                                onReviewClick = {
                                                    bookingToReview = booking
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    "error" -> {
                        val errorMessage = (res as? Resource.Error)?.message ?: "Gagal memuat riwayat tiket."
                        ErrorStateView(
                            message = errorMessage,
                            onRetryClick = { viewModel.loadUserBookings(forceRefresh = true) }
                        )
                    }
                }
            }
        }
    }

    // Cancellation Confirmation Dialog
    GoSummitModalItem(uiState.bookingToCancel) { targetBooking ->
        GoSummitConfirmationDialog(
            onDismissRequest = {
                if (!uiState.isCancelling) viewModel.dismissCancelDialog()
            },
            containerColor = colors.surface,
            icon = {
                GoSummitDialogIconBadge(
                    imageVector = Icons.Default.Warning,
                    tint = colors.dangerText,
                    containerColor = colors.dangerBg,
                    borderColor = colors.dangerBorder
                )
            },
            title = {
                Text(
                    text = "Batalkan Pemesanan?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            text = {
                Column {
                    Text(
                        text = "Apakah Anda yakin ingin membatalkan pemesanan pendakian ke ${targetBooking.mountainName} (${targetBooking.ticketQuantity} tiket) pada ${targetBooking.climbingDate}?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Peringatan: Kuota jadwal pendakian akan dikembalikan ke sistem dan reservasi ini tidak dapat dipulihkan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.dangerText
                    )
                    if (uiState.isCancelling) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp,
                                color = colors.dangerText
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Memproses pembatalan...",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                GoSummitConfirmButton(
                    onClick = { viewModel.confirmCancelBooking() },
                    enabled = !uiState.isCancelling, destructive = true) {
                    Text("Ya, Batalkan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                GoSummitDismissButton(
                    onClick = { viewModel.dismissCancelDialog() },
                    enabled = !uiState.isCancelling
                ) {
                    Text("Kembali")
                }
            }
        )
    }

    // Review Submission Sheet (Redesigned with Camera & Multi-Photo Upload)
    if (bookingToReview != null) {
        val booking = bookingToReview!!
        ReviewSubmissionSheet(
            booking = booking,
            isSubmitting = uiState.isSubmittingReview,
            onDismiss = {
                if (!uiState.isSubmittingReview) bookingToReview = null
            },
            onSubmit = { rating, story, photos ->
                viewModel.submitReview(
                    booking = booking,
                    rating = rating,
                    storyText = story,
                    photosBytes = photos
                )
                bookingToReview = null
            }
        )
    }
}

@Composable
private fun FilterChipItem(
    label: String,
    count: Int,
    isSelected: Boolean,
    activeColor: Color? = null,
    onClick: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val resolvedActiveColor = activeColor ?: colors.skyAccent
    val chipInteraction = remember { MutableInteractionSource() }
    val chipBgColor by animateColorAsState(
        targetValue = if (isSelected) resolvedActiveColor.copy(alpha = 0.16f) else colors.surface,
        animationSpec = tween(durationMillis = 180),
        label = "tickets_filter_chip_bg"
    )
    val chipBorderColor by animateColorAsState(
        targetValue = if (isSelected) resolvedActiveColor else colors.border,
        animationSpec = tween(durationMillis = 180),
        label = "tickets_filter_chip_border"
    )
    val chipBorderWidth by animateDpAsState(
        targetValue = if (isSelected) 1.5.dp else 1.dp,
        animationSpec = tween(durationMillis = 180),
        label = "tickets_filter_chip_border_width"
    )
    val chipTextColor by animateColorAsState(
        targetValue = if (isSelected) resolvedActiveColor else colors.textSecondary,
        animationSpec = tween(durationMillis = 180),
        label = "tickets_filter_chip_text"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = chipBgColor,
        border = BorderStroke(chipBorderWidth, chipBorderColor),
        modifier = Modifier
            .pressScale(interactionSource = chipInteraction, pressedScale = 0.95f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = chipInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$label (",
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = chipTextColor
            )
            AnimatedCounterText(
                count = count,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = chipTextColor,
                label = "ticket_filter_chip_count"
            )
            Text(
                text = ")",
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = chipTextColor
            )
        }
    }
}

@Composable
fun BookingTicketCardItem(
    booking: Booking,
    onClick: () -> Unit,
    onCancelClick: () -> Unit,
    onReviewClick: () -> Unit = {},
    nowMs: Long = System.currentTimeMillis(),
    modifier: Modifier = Modifier
) {
    val colors = GoSummitThemeColors.current
    val formattedTotal = remember(booking.totalAmount) {
        Formatters.formatCurrencyId(booking.totalAmount)
    }

    val effectiveStatus = booking.resolveEffectiveStatus(nowMs)
    val isConfirmed = effectiveStatus == "confirmed"
    val isCompleted = effectiveStatus == "completed"
    val isExpired = effectiveStatus == "expired"
    val isCancelled = effectiveStatus == "cancelled" || isExpired
    val isPending = effectiveStatus == "pending_payment"

    val (statusLabel, statusColor) = when {
        isCompleted -> Pair("SELESAI", colors.skyAccent)
        isConfirmed -> Pair("TIKET AKTIF", colors.emeraldText)
        isPending -> Pair("MENUNGGU BAYAR", colors.warningText)
        isExpired -> Pair("KEDALUWARSA", colors.dangerText)
        else -> Pair("DIBATALKAN", colors.dangerText)
    }

    val deadlineTimeStr = remember(booking.paymentDeadline) {
        if (booking.paymentDeadline > 0) {
            Formatters.formatTimeWib(booking.paymentDeadline)
        } else {
            "2 Jam"
        }
    }

    val ticketCardInteraction = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interactionSource = ticketCardInteraction)
            .liquidGlass(
                shape = RoundedCornerShape(20.dp),
                tier = LiquidGlassTier.Card
            )
            .clickable(
                interactionSource = ticketCardInteraction,
                indication = LocalIndication.current
            ) { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Mountain Icon & Name + Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isCancelled) colors.surfaceInset
                                else colors.infoBg
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Terrain,
                            contentDescription = null,
                            tint = if (isCancelled) colors.textMuted else colors.skyAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = booking.mountainName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "#${booking.id.takeLast(8).uppercase()}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textSecondary
                        )
                    }
                }

                // Status Badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                isCompleted -> Icons.Default.CheckCircle
                                isConfirmed -> Icons.Default.CheckCircle
                                isPending -> Icons.Default.HourglassTop
                                else -> Icons.Default.Cancel
                            },
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Info Rows: Date & Participant
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "${booking.climbingDate} • ${booking.ticketQuantity} Orang",
                    fontSize = 12.sp,
                    color = colors.textPrimary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "${booking.hikerName} (Ketua Rombongan)",
                    fontSize = 12.sp,
                    color = colors.textPrimary
                )
            }

            // Urgency Pill for Pending Bookings, Expiration Notice, or Cancellation Reason
            if (isPending) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.warningBg,
                    border = BorderStroke(1.dp, colors.warningBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.HourglassTop,
                            contentDescription = null,
                            tint = colors.warningText,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Selesaikan pembayaran sebelum $deadlineTimeStr",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.warningText
                        )
                    }
                }
            } else if (isExpired) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.dangerBg,
                    border = BorderStroke(1.dp, colors.dangerBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Cancel,
                            contentDescription = null,
                            tint = colors.dangerText,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (booking.paymentDeadline > 0L) {
                                "Batas pembayaran berakhir ($deadlineTimeStr)"
                            } else {
                                "Batas pembayaran telah berakhir"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.dangerText
                        )
                    }
                }
            } else if (isCancelled && booking.cancellationReason.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.dangerBg,
                    border = BorderStroke(1.dp, colors.dangerBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Alasan: ${booking.cancellationReason}",
                        fontSize = 11.sp,
                        color = colors.dangerText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = colors.border
            )

            // Footer: Price & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total Pembayaran",
                        fontSize = 10.5.sp,
                        color = colors.textSecondary
                    )
                    Text(
                        text = formattedTotal,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isCancelled) colors.textSecondary else colors.skyAccent
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isCompleted) {
                        if (booking.hasReviewed) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.infoBg,
                                border = BorderStroke(1.dp, colors.infoBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = StatusWarningOrange,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Sudah Diulas",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = colors.infoText
                                    )
                                }
                            }
                        } else {
                            Button(
                                onClick = onReviewClick,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFD97706),
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Tulis Ulasan",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color.White
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onClick,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, colors.border),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textPrimary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Detail ➔",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                color = colors.textPrimary
                            )
                        }
                    } else if (isConfirmed) {
                        Button(
                            onClick = onClick,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AlpineEmeraldDark,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCode,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Tampilkan QR ➔",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color.White
                            )
                        }
                    } else if (isPending) {
                        if (booking.isPayable(nowMs)) {
                            OutlinedButton(
                                onClick = onCancelClick,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, colors.dangerBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.dangerText),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "Batalkan",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    color = colors.dangerText
                                )
                            }
                        }

                        Button(
                            onClick = onClick,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primarySolid,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Bayar Segera ➔",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color.White
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = onClick,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, colors.border),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textPrimary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Detail ➔",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReviewSubmissionSheet(
    booking: Booking,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (rating: Int, story: String, photos: List<ByteArray>) -> Unit
) {
    val context = LocalContext.current
    val colors = GoSummitThemeColors.current
    var selectedRating by remember { mutableIntStateOf(5) }
    var reviewStory by remember { mutableStateOf("") }
    var selectedPhotoUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var cameraTempUri by remember { mutableStateOf<Uri?>(null) }
    var showSourceSelector by remember { mutableStateOf(false) }

    // Launcher Camera
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && cameraTempUri != null) {
            if (selectedPhotoUris.size < 5) {
                selectedPhotoUris = selectedPhotoUris + cameraTempUri!!
            }
        }
    }

    // Launcher Gallery
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris ->
        if (uris.isNotEmpty()) {
            val remaining = 5 - selectedPhotoUris.size
            selectedPhotoUris = selectedPhotoUris + uris.take(remaining)
        }
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.textMuted.copy(alpha = 0.5f)) },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        GoSummitNotificationLayer()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Beri Ulasan Pendakian",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Bagikan cerita dan dokumentasi terkini jalur pendakian",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.emeraldBg,
                    border = BorderStroke(1.dp, colors.emeraldBorder)
                ) {
                    Text(
                        text = "🏔️ ${booking.mountainName} (${booking.climbingDate})",
                        color = colors.emeraldText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Star Rating Section
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.surfaceInset,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        (1..5).forEach { starIndex ->
                            IconButton(
                                onClick = { selectedRating = starIndex },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "$starIndex Bintang",
                                    tint = if (starIndex <= selectedRating) StatusWarningOrange else colors.textMuted.copy(alpha = 0.45f),
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when (selectedRating) {
                            5 -> "⭐⭐⭐⭐⭐ Luar Biasa / Sangat Puas"
                            4 -> "⭐⭐⭐⭐ Sangat Bagus & Rekomended"
                            3 -> "⭐⭐⭐ Cukup Baik"
                            2 -> "⭐⭐ Kurang Memuaskan"
                            else -> "⭐ Sangat Kurang"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.warningText
                    )
                }
            }

            // Input Cerita & Tips Pendakian
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Cerita & Tips Pendakian",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                OutlinedTextField(
                    value = reviewStory,
                    onValueChange = { if (it.length <= 500) reviewStory = it },
                    placeholder = {
                        Text(
                            text = "Ceritakan kondisi jalur, ketersediaan mata air, kebersihan basecamp/pos, atau tips bermanfaat bagi pendaki lain...",
                            fontSize = 13.sp,
                            color = colors.textMuted
                        )
                    },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.emerald,
                        unfocusedBorderColor = colors.border,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        focusedContainerColor = colors.surfaceInset,
                        unfocusedContainerColor = colors.surfaceInset,
                        cursorColor = colors.emerald
                    )
                )
                Text(
                    text = "${reviewStory.length}/500 karakter",
                    fontSize = 11.sp,
                    color = colors.textSecondary,
                    modifier = Modifier.align(Alignment.End)
                )
            }

            // Photo Upload Section (Kamera & Galeri Sekaligus)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = colors.emeraldText,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Foto Dokumentasi",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }
                    Text(
                        text = "${selectedPhotoUris.size}/5 Foto",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary
                    )
                }

                // Grid/Row of Photos & Add Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Add Button
                    if (selectedPhotoUris.size < 5) {
                        Surface(
                            onClick = { showSourceSelector = !showSourceSelector },
                            shape = RoundedCornerShape(14.dp),
                            color = colors.emeraldBg,
                            border = BorderStroke(1.5.dp, colors.emeraldBorder),
                            modifier = Modifier.size(76.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = "Tambah Foto",
                                    tint = colors.emeraldText,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Tambah",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.emeraldText
                                )
                            }
                        }
                    }

                    // Selected Photo Thumbnails
                    selectedPhotoUris.forEachIndexed { index, uri ->
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(14.dp))
                        ) {
                            AsyncImage(
                                model = uri,
                                contentDescription = "Foto Ulasan $index",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            // Remove Photo Badge Button
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFEF4444).copy(alpha = 0.9f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(22.dp)
                                    .clickable {
                                        selectedPhotoUris = selectedPhotoUris.filterIndexed { i, _ -> i != index }
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Hapus Foto",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Source Selector Pills (Kamera vs Galeri)
                AnimatedVisibility(visible = showSourceSelector) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surfaceInset)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Opsi 1: Kamera
                        Surface(
                            onClick = {
                                showSourceSelector = false
                                try {
                                    val uri = ImageUtils.createTempPictureUri(context)
                                    cameraTempUri = uri
                                    cameraLauncher.launch(uri)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = colors.surface,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    tint = colors.emeraldText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Ambil Kamera",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }
                        }

                        // Opsi 2: Galeri
                        Surface(
                            onClick = {
                                showSourceSelector = false
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = colors.surface,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoLibrary,
                                    contentDescription = null,
                                    tint = colors.emeraldText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Pilih Galeri",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isSubmitting,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, colors.border),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textPrimary)
                ) {
                    Text("Batal", fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                }

                Button(
                    onClick = {
                        val compressedPhotos = selectedPhotoUris.mapNotNull { uri ->
                            ImageUtils.uriToCompressedBytes(context, uri)
                        }
                        onSubmit(
                            selectedRating,
                            reviewStory.trim().ifBlank { "Pengalaman mendaki yang sangat berkesan di ${booking.mountainName}!" },
                            compressedPhotos
                        )
                    },
                    enabled = !isSubmitting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AlpineEmeraldDark,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.weight(2f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Mengunggah...", fontWeight = FontWeight.Bold, color = Color.White)
                    } else {
                        Text("Kirim Ulasan", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}
