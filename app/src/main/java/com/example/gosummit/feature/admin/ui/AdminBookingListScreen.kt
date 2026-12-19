package com.example.gosummit.feature.admin.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gosummit.core.common.GoSummitConfirmButton
import com.example.gosummit.core.common.GoSummitConfirmationDialog
import com.example.gosummit.core.common.GoSummitDialogIconBadge
import com.example.gosummit.core.common.GoSummitDismissButton
import com.example.gosummit.core.common.GoSummitModalItem
import com.example.gosummit.core.common.GoSummitNotificationLayer
import com.example.gosummit.core.common.LocalGoSummitNotifications
import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.core.common.pressScale
import com.example.gosummit.domain.model.AdminConstants
import com.example.gosummit.domain.model.AdminPeriod
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.CommunityReview
import com.example.gosummit.feature.admin.viewmodel.AdminBookingViewModel
import com.example.gosummit.feature.booking.ui.components.rememberDeadlineNow
import com.example.gosummit.ui.theme.AlpineEmeraldDark
import com.example.gosummit.ui.theme.GoSummitColors
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BookingLocale = Locale.forLanguageTag("id-ID")

private data class BookingAtelierPalette(
    val tonalCard: Color,
    val segmentedTrack: Color,
    val segmentedActive: Color,
    val hairline: Color,
    val modalContainer: Color,
    val modalSection: Color,
    val modalInput: Color,
    val modalCloseBg: Color
)

private fun bookingAtelierPalette(colors: GoSummitColors): BookingAtelierPalette {
    return if (colors.isDark) {
        BookingAtelierPalette(
            tonalCard = Color(0xFF121C30),
            segmentedTrack = Color(0xFF0A1120),
            segmentedActive = Color(0xFF1C2C4B),
            hairline = colors.border.copy(alpha = 0.55f),
            modalContainer = Color(0xFF0E1729),
            modalSection = Color(0xFF152238),
            modalInput = Color(0xFF0B1322),
            modalCloseBg = Color(0xFF1B2B46)
        )
    } else {
        BookingAtelierPalette(
            tonalCard = Color(0xFFFFFFFF),
            segmentedTrack = Color(0xFFE7EEF8),
            segmentedActive = Color(0xFFFFFFFF),
            hairline = colors.border.copy(alpha = 0.78f),
            modalContainer = Color(0xFFFFFFFF),
            modalSection = Color(0xFFF3F6FC),
            modalInput = Color(0xFFFFFFFF),
            modalCloseBg = Color(0xFFEEF3FA)
        )
    }
}

private data class BookingStatusVisual(
    val bg: Color,
    val fg: Color,
    val dot: Color,
    val cardLabel: String,
    val detailLabel: String
)

private fun resolveBookingStatusVisual(status: String, colors: GoSummitColors): BookingStatusVisual {
    return when (status) {
        "completed" -> BookingStatusVisual(
            bg = colors.infoBg,
            fg = colors.infoText,
            dot = colors.skyAccent,
            cardLabel = "Selesai",
            detailLabel = "Pendakian Selesai"
        )
        "confirmed" -> BookingStatusVisual(
            bg = colors.emeraldBg,
            fg = colors.emeraldText,
            dot = colors.emerald,
            cardLabel = "Terkonfirmasi",
            detailLabel = "Terkonfirmasi (Lunas)"
        )
        "pending_payment" -> BookingStatusVisual(
            bg = colors.warningBg,
            fg = colors.warningText,
            dot = colors.warningText,
            cardLabel = "Menunggu Bayar",
            detailLabel = "Menunggu Pembayaran"
        )
        "cancelled" -> BookingStatusVisual(
            bg = colors.dangerBg,
            fg = colors.dangerText,
            dot = colors.dangerText,
            cardLabel = "Dibatalkan",
            detailLabel = "Dibatalkan"
        )
        else -> BookingStatusVisual(
            bg = colors.surfaceSubtle,
            fg = colors.textMuted,
            dot = colors.textMuted,
            cardLabel = "Kedaluwarsa",
            detailLabel = "Kedaluwarsa"
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminBookingListScreen(
    onNavigateBack: () -> Unit,
    initialPeriod: String? = null,
    modifier: Modifier = Modifier,
    viewModel: AdminBookingViewModel = viewModel()
) {
    val colors = GoSummitThemeColors.current
    val palette = remember(colors.isDark, colors.border) { bookingAtelierPalette(colors) }
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = LocalGoSummitNotifications.current
    val nowMs = rememberDeadlineNow(uiState.bookings)

    LaunchedEffect(initialPeriod) {
        viewModel.onPeriodChanged(AdminPeriod.fromRoute(initialPeriod))
    }
    LaunchedEffect(uiState.bookings, nowMs) {
        if (uiState.bookings.any { it.isPaymentExpired(nowMs) }) {
            viewModel.refreshPeriod()
        }
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                viewModel.refreshPeriod()
                delay(30_000)
            }
        }
    }

    val context = LocalContext.current
    var cancelReasonInput by remember { mutableStateOf("") }
    var deleteReasonInput by remember { mutableStateOf("") }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        val msg = uiState.successMessage ?: uiState.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(
                msg,
                status = if (uiState.successMessage != null) NotificationStatus.Success else NotificationStatus.Error
            )
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Kelola Booking Pendaki",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.headerContent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${uiState.filteredBookings.size} dari ${uiState.bookings.size} pemesanan · WIB",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.5.sp,
                                color = colors.textMuted
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Surface(
                                modifier = Modifier.size(36.dp),
                                shape = CircleShape,
                                color = palette.tonalCard,
                                border = BorderStroke(0.75.dp, palette.hairline)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Kembali",
                                        tint = colors.headerContent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        if (uiState.canDeleteBookings && uiState.bookings.isNotEmpty()) {
                            TextButton(
                                onClick = { viewModel.toggleSelectionMode() },
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = if (uiState.isSelectionMode) colors.dangerText else colors.primary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Checklist,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (uiState.isSelectionMode) "Batal" else "Pilih",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                        if (uiState.canManageReviews) {
                            TextButton(
                                onClick = { viewModel.openReviewManagement() },
                                colors = ButtonDefaults.textButtonColors(contentColor = colors.primary)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = colors.warningText,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Review",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.bg)
                )
                HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)
            }
        },
        bottomBar = {
            if (uiState.canDeleteBookings) {
                AdminSelectiveBottomBar(
                    visible = uiState.isSelectionMode,
                    selectedCount = uiState.selectedBookingIds.size,
                    itemLabel = "booking",
                    isDeleting = uiState.isActionLoading,
                    onClearSelection = viewModel::clearSelection,
                    onDeleteSelected = {
                        deleteReasonInput = "Penghapusan data booking terpilih oleh admin"
                        viewModel.promptDeleteSelectedBookings()
                    }
                )
            }
        },
        containerColor = colors.bg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Compact Atelier Filter & Search Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BookingPeriodSegmentedControl(
                    selected = uiState.selectedPeriod,
                    onSelect = viewModel::onPeriodChanged,
                    colors = colors,
                    palette = palette
                )

                // Slim Atelier Search Bar
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.tonalCard,
                    border = BorderStroke(0.75.dp, palette.hairline),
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
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        BasicTextField(
                            value = uiState.searchQuery,
                            onValueChange = { viewModel.onSearchQueryChanged(it) },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textPrimary
                            ),
                            cursorBrush = SolidColor(colors.primary),
                            decorationBox = { innerTextField ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (uiState.searchQuery.isEmpty()) {
                                        Text(
                                            text = "Cari nama pendaki, KTP, ID booking, HP...",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            color = colors.textMuted,
                                            fontSize = 12.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { viewModel.onSearchQueryChanged("") },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Hapus",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Minimalist Status Filter Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminConstants.BOOKING_STATUSES.forEach { (statusKey, label) ->
                    val isSelected = uiState.selectedStatus == statusKey
                    AtelierFilterPill(
                        label = label,
                        selected = isSelected,
                        selectedBg = colors.infoBg,
                        selectedBorder = colors.infoBorder,
                        selectedFg = colors.skyAccent,
                        palette = palette,
                        colors = colors,
                        onClick = { viewModel.onStatusFilterChanged(statusKey) }
                    )
                }
            }

            // Mountain Filter Pills — only shown when actor manages multiple mountains
            if (uiState.mountains.size > 1) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AtelierFilterPill(
                        label = "Semua Gunung",
                        selected = uiState.selectedMountainId == "Semua",
                        selectedBg = colors.emeraldBg,
                        selectedBorder = colors.emeraldBorder,
                        selectedFg = colors.emeraldText,
                        palette = palette,
                        colors = colors,
                        onClick = { viewModel.onMountainFilterChanged("Semua") }
                    )

                    uiState.mountains.forEach { m ->
                        AtelierFilterPill(
                            label = m.name,
                            selected = uiState.selectedMountainId == m.id,
                            selectedBg = colors.emeraldBg,
                            selectedBorder = colors.emeraldBorder,
                            selectedFg = colors.emeraldText,
                            palette = palette,
                            colors = colors,
                            onClick = { viewModel.onMountainFilterChanged(m.id) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)

            // Bookings List
            if (uiState.isLoading && uiState.bookings.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colors.primary)
                }
            } else if (uiState.errorMessage != null && uiState.bookings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = colors.dangerText,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Gagal Memuat Data Pemesanan",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = uiState.errorMessage ?: "Terjadi kendala saat menghubungi database.",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.loadData() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primarySolid,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Coba Muat Ulang",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            } else if (uiState.filteredBookings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.ConfirmationNumber,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (uiState.bookings.isNotEmpty()) "Tidak Ada Hasil Pencarian" else "Belum Ada Pemesanan",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (uiState.bookings.isNotEmpty()) {
                                "Tidak ada transaksi pemesanan yang cocok dengan filter atau kata kunci saat ini."
                            } else {
                                "Belum ada transaksi pemesanan tiket pendakian yang tercatat."
                            },
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 14.dp,
                        bottom = if (uiState.isSelectionMode) 104.dp else 32.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.filteredBookings, key = { it.id }) { booking ->
                        AdminBookingCard(
                            booking = booking,
                            palette = palette,
                            nowMs = nowMs,
                            canDelete = uiState.canDeleteBookings,
                            isSelectionMode = uiState.canDeleteBookings && uiState.isSelectionMode,
                            isSelected = booking.id in uiState.selectedBookingIds,
                            onToggleSelect = { viewModel.toggleBookingSelection(booking.id) },
                            onDetailClick = { viewModel.selectBookingForDetail(booking) },
                            onConfirmClick = { viewModel.promptConfirmBooking(booking) },
                            onCompleteClick = { viewModel.promptCompleteBooking(booking) },
                            onCancelClick = {
                                cancelReasonInput = if (uiState.canDeleteBookings) {
                                    "Dibatalkan oleh Administrator pos pendakian"
                                } else {
                                    "Dibatalkan oleh Pengelola Basecamp"
                                }
                                viewModel.promptCancelBooking(booking)
                            },
                            onDeleteClick = {
                                deleteReasonInput = "Dihapus oleh administrator"
                                viewModel.promptDeleteBooking(booking)
                            }
                        )
                    }
                }
            }
        }
    }

    // Detail Bottom Sheet (100% Solid Opaque Atelier Dossier)
    if (uiState.selectedBookingDetail != null) {
        val detailBooking = uiState.selectedBookingDetail!!
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = { viewModel.dismissBookingDetail() },
            sheetState = sheetState,
            containerColor = palette.modalContainer
        ) {
            GoSummitNotificationLayer()
            AdminBookingDetailContent(
                booking = detailBooking,
                context = context,
                palette = palette,
                nowMs = nowMs,
                canDelete = uiState.canDeleteBookings,
                onCopyBookingId = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText("Booking ID", detailBooking.id))
                    snackbarHostState.show("ID Booking disalin", NotificationStatus.Info)
                },
                onConfirmClick = { viewModel.promptConfirmBooking(detailBooking) },
                onCompleteClick = { viewModel.promptCompleteBooking(detailBooking) },
                onCancelClick = {
                    cancelReasonInput = if (uiState.canDeleteBookings) {
                        "Dibatalkan oleh Administrator pos pendakian"
                    } else {
                        "Dibatalkan oleh Pengelola Basecamp"
                    }
                    viewModel.promptCancelBooking(detailBooking)
                },
                onDeleteClick = {
                    deleteReasonInput = "Dihapus oleh administrator"
                    viewModel.promptDeleteBooking(detailBooking)
                },
                onDismiss = { viewModel.dismissBookingDetail() }
            )
        }
    }

    // Confirm Payment Dialog (100% Solid Opaque)
    GoSummitModalItem(uiState.bookingToConfirm) { b ->
        GoSummitConfirmationDialog(
            onDismissRequest = { if (!uiState.isActionLoading) viewModel.dismissConfirmDialog() },
            containerColor = palette.modalContainer,
            icon = {
                GoSummitDialogIconBadge(
                    imageVector = Icons.Default.CheckCircle,
                    tint = colors.emeraldText,
                    containerColor = colors.emeraldBg,
                    borderColor = colors.emeraldBorder
                )
            },
            title = {
                Text(
                    text = "Konfirmasi Pembayaran?",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Tandai pembayaran booking atas nama ${b.hikerName} sebesar ${formatRupiah(b.totalAmount)} sebagai LUNAS dan terkonfirmasi?",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                GoSummitConfirmButton(
                    onClick = { viewModel.executeConfirmBooking() },
                    enabled = !uiState.isActionLoading
                ) {
                    if (uiState.isActionLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                    } else {
                        Text("Ya, Konfirmasi Lunas", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                GoSummitDismissButton(
                    onClick = { viewModel.dismissConfirmDialog() },
                    enabled = !uiState.isActionLoading
                ) {
                    Text("Batal", fontFamily = PlusJakartaSansFontFamily)
                }
            }
        )
    }

    // Cancel Booking Dialog (100% Solid Opaque)
    GoSummitModalItem(uiState.bookingToCancel) { b ->
        GoSummitConfirmationDialog(
            onDismissRequest = { if (!uiState.isActionLoading) viewModel.dismissCancelDialog() },
            containerColor = palette.modalContainer,
            icon = {
                GoSummitDialogIconBadge(
                    imageVector = Icons.Default.Cancel,
                    tint = colors.dangerText,
                    containerColor = colors.dangerBg,
                    borderColor = colors.dangerBorder
                )
            },
            title = {
                Text(
                    text = "Batalkan Booking Pendaki?",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            text = {
                Column {
                    Text(
                        text = "Booking atas nama ${b.hikerName} (${b.ticketQuantity} tiket) akan dibatalkan. Kuota tiket dikembalikan otomatis ke jadwal terkait.",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = cancelReasonInput,
                        onValueChange = { cancelReasonInput = it },
                        label = { Text("Alasan Pembatalan", fontFamily = PlusJakartaSansFontFamily) },
                        placeholder = { Text("Contoh: Cuaca buruk / permintaan pendaki", color = colors.textMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary,
                            focusedContainerColor = palette.modalInput,
                            unfocusedContainerColor = palette.modalInput,
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = palette.hairline,
                            focusedLabelColor = colors.skyAccent,
                            unfocusedLabelColor = colors.textSecondary
                        )
                    )
                }
            },
            confirmButton = {
                GoSummitConfirmButton(
                    onClick = { viewModel.executeCancelBooking(cancelReasonInput) },
                    enabled = !uiState.isActionLoading,
                    destructive = true
                ) {
                    if (uiState.isActionLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = colors.dangerText)
                    } else {
                        Text("Ya, Batalkan", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                GoSummitDismissButton(
                    onClick = { viewModel.dismissCancelDialog() },
                    enabled = !uiState.isActionLoading
                ) {
                    Text("Tutup", fontFamily = PlusJakartaSansFontFamily)
                }
            }
        )
    }

    // Complete Booking Dialog (100% Solid Opaque)
    GoSummitModalItem(uiState.bookingToComplete) { b ->
        GoSummitConfirmationDialog(
            onDismissRequest = { if (!uiState.isActionLoading) viewModel.dismissCompleteDialog() },
            containerColor = palette.modalContainer,
            icon = {
                GoSummitDialogIconBadge(
                    imageVector = Icons.Default.CheckCircle,
                    tint = colors.emeraldText,
                    containerColor = colors.emeraldBg,
                    borderColor = colors.emeraldBorder
                )
            },
            title = {
                Text(
                    text = "Tandai Pendakian Selesai?",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Tandai pendakian rombongan ${b.hikerName} (${b.ticketQuantity} tiket) ke ${b.mountainName} sebagai SELESAI? Status tiket menjadi Selesai dan pendaki dapat menulis ulasan.",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                GoSummitConfirmButton(
                    onClick = { viewModel.executeCompleteBooking() },
                    enabled = !uiState.isActionLoading
                ) {
                    if (uiState.isActionLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                    } else {
                        Text("Ya, Tandai Selesai", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                GoSummitDismissButton(
                    onClick = { viewModel.dismissCompleteDialog() },
                    enabled = !uiState.isActionLoading
                ) {
                    Text("Batal", fontFamily = PlusJakartaSansFontFamily)
                }
            }
        )
    }

    // Selective Booking Deletion Confirmation Dialog (100% Solid Opaque)
    GoSummitModalItem(uiState.bookingsPendingDelete) { targets ->
        val isSingle = targets.size == 1
        val impact = uiState.bookingDeleteImpact

        GoSummitConfirmationDialog(
            onDismissRequest = { if (!uiState.isActionLoading) viewModel.dismissDeleteDialog() },
            containerColor = palette.modalContainer,
            icon = {
                GoSummitDialogIconBadge(
                    imageVector = Icons.Default.Delete,
                    tint = colors.dangerText,
                    containerColor = colors.dangerBg,
                    borderColor = colors.dangerBorder
                )
            },
            title = {
                Text(
                    text = if (isSingle) {
                        "Hapus Booking #${targets.first().id.takeLast(8).uppercase()}?"
                    } else {
                        "Hapus ${targets.size} Booking Terpilih?"
                    },
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isSingle) {
                            "Data booking atas nama ${targets.first().hikerName} (${targets.first().mountainName}) akan dihapus dari daftar aktif dan dicatat dalam audit log."
                        } else {
                            "Hanya ${targets.size} data booking terpilih yang akan dihapus dari daftar aktif dan dicatat dalam audit log."
                        },
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = colors.textSecondary
                    )
                    if (impact != null) {
                        val lines = buildList {
                            if (impact.pendingCount + impact.confirmedCount > 0) {
                                add("${impact.pendingCount + impact.confirmedCount} booking aktif akan dibatalkan otomatis")
                            }
                            if (impact.totalQuotaToRelease > 0) {
                                add("${impact.totalQuotaToRelease} kuota pendakian dikembalikan ke jadwal terkait")
                            }
                            if (impact.linkedTicketsCount > 0) {
                                add("${impact.linkedTicketsCount} e-ticket terkait dinonaktifkan")
                            }
                            if (impact.completedCount + impact.cancelledOrExpiredCount > 0) {
                                add("${impact.completedCount + impact.cancelledOrExpiredCount} transaksi selesai/non-aktif dihapus dari daftar")
                            }
                        }
                        if (lines.isNotEmpty()) {
                            AdminImpactBox(
                                icon = if (impact.totalQuotaToRelease > 0) Icons.Default.WarningAmber else Icons.Default.Info,
                                title = "Ringkasan Dampak Penghapusan",
                                lines = lines,
                                isBlockedOrDanger = impact.confirmedCount > 0,
                                isWarning = impact.confirmedCount == 0
                            )
                        }
                    }
                    AdminReasonTextField(
                        value = deleteReasonInput,
                        onValueChange = { deleteReasonInput = it },
                        label = "Alasan Penghapusan",
                        placeholder = "Contoh: Data uji coba / duplikat / permintaan pembatalan"
                    )
                }
            },
            confirmButton = {
                GoSummitConfirmButton(
                    onClick = { viewModel.executeDeleteBookings(deleteReasonInput) },
                    enabled = !uiState.isActionLoading,
                    destructive = true
                ) {
                    if (uiState.isActionLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = colors.dangerText)
                    } else {
                        Text("Ya, Hapus Booking", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                GoSummitDismissButton(
                    onClick = { viewModel.dismissDeleteDialog() },
                    enabled = !uiState.isActionLoading
                ) {
                    Text("Batal", fontFamily = PlusJakartaSansFontFamily)
                }
            }
        )
    }

    // Review Management Bottom Sheet (100% Solid Opaque)
    if (uiState.isReviewSheetOpen) {
        val reviewSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { viewModel.closeReviewManagement() },
            sheetState = reviewSheetState,
            containerColor = palette.modalContainer
        ) {
            GoSummitNotificationLayer()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Kelola Ulasan Pendaki",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "${uiState.allReviews.size} total ulasan • Sematkan ke Beranda",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.5.sp,
                            color = colors.textSecondary
                        )
                    }
                    IconButton(
                        onClick = { viewModel.closeReviewManagement() },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(palette.modalCloseBg)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)

                if (uiState.allReviews.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada ulasan yang masuk dari pendaki.",
                            fontFamily = PlusJakartaSansFontFamily,
                            color = colors.textSecondary,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    uiState.allReviews.forEach { review ->
                        AdminReviewCard(
                            review = review,
                            palette = palette,
                            onTogglePin = { viewModel.togglePinReview(review) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingPeriodSegmentedControl(
    selected: AdminPeriod,
    onSelect: (AdminPeriod) -> Unit,
    colors: GoSummitColors,
    palette: BookingAtelierPalette
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.segmentedTrack,
        border = BorderStroke(0.75.dp, palette.hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AdminPeriod.entries.forEach { period ->
                val isSelected = period == selected
                val tabBg by animateColorAsState(
                    targetValue = if (isSelected) palette.segmentedActive else Color.Transparent,
                    animationSpec = tween(durationMillis = 180),
                    label = "booking_period_bg_${period.name}"
                )
                val tabFg by animateColorAsState(
                    targetValue = if (isSelected) colors.textPrimary else colors.textMuted,
                    animationSpec = tween(durationMillis = 180),
                    label = "booking_period_fg_${period.name}"
                )
                val interaction = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .pressScale(interactionSource = interaction)
                        .clip(RoundedCornerShape(10.dp))
                        .background(tabBg)
                        .then(
                            if (isSelected) {
                                Modifier.border(0.75.dp, palette.hairline, RoundedCornerShape(10.dp))
                            } else {
                                Modifier
                            }
                        )
                        .clickable(
                            interactionSource = interaction,
                            indication = LocalIndication.current,
                            onClick = { onSelect(period) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = period.label,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = tabFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun AtelierFilterPill(
    label: String,
    selected: Boolean,
    selectedBg: Color,
    selectedBorder: Color,
    selectedFg: Color,
    palette: BookingAtelierPalette,
    colors: GoSummitColors,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        shape = CircleShape,
        color = if (selected) selectedBg else Color.Transparent,
        border = BorderStroke(0.75.dp, if (selected) selectedBorder else palette.hairline),
        modifier = Modifier
            .pressScale(interactionSource = interaction)
            .clip(CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick
            )
    ) {
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) selectedFg else colors.textSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            maxLines = 1
        )
    }
}

@Composable
private fun AdminBookingCard(
    booking: Booking,
    palette: BookingAtelierPalette,
    nowMs: Long = System.currentTimeMillis(),
    canDelete: Boolean = true,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onToggleSelect: () -> Unit = {},
    onDetailClick: () -> Unit,
    onConfirmClick: () -> Unit,
    onCompleteClick: () -> Unit,
    onCancelClick: () -> Unit,
    onDeleteClick: () -> Unit = {}
) {
    val colors = GoSummitThemeColors.current
    val effectiveStatus = booking.resolveEffectiveStatus(nowMs)
    val statusVisual = resolveBookingStatusVisual(effectiveStatus, colors)
    val shortId = remember(booking.id) { "#${booking.id.takeLast(8).uppercase()}" }
    val cardInteraction = remember { MutableInteractionSource() }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.tonalCard,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 0.75.dp,
            color = if (isSelected) colors.primary else palette.hairline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource = cardInteraction)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = cardInteraction,
                indication = LocalIndication.current
            ) {
                if (isSelectionMode) onToggleSelect() else onDetailClick()
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp)
        ) {
            // Row 1: Booking ID + Status Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    if (isSelectionMode) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { onToggleSelect() },
                            colors = CheckboxDefaults.colors(
                                checkedColor = colors.primary,
                                checkmarkColor = Color.White
                            ),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = shortId,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textMuted,
                        letterSpacing = 0.4.sp
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (booking.isCheckedIn) {
                        StatusBadgePill(
                            label = "Check-in QR",
                            bg = colors.infoBg,
                            fg = colors.skyAccent,
                            dotColor = colors.skyAccent
                        )
                    } else if (booking.isCheckedOut) {
                        StatusBadgePill(
                            label = "Check-out QR",
                            bg = colors.emeraldBg,
                            fg = colors.emeraldText,
                            dotColor = colors.emerald
                        )
                    }

                    StatusBadgePill(
                        label = statusVisual.cardLabel,
                        bg = statusVisual.bg,
                        fg = statusVisual.fg,
                        dotColor = statusVisual.dot
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Row 2: Hiker Name (Primary Focus) + Mountain / Date / Pax
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = booking.hikerName,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${booking.mountainName} · ${booking.climbingDate}",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = palette.segmentedTrack,
                    border = BorderStroke(0.75.dp, palette.hairline)
                ) {
                    Text(
                        text = "${booking.ticketQuantity} Pax",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)
            Spacer(modifier = Modifier.height(11.dp))

            // Row 3: Financial Total + Clean Action Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Total Pembayaran",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 10.sp,
                        color = colors.textMuted
                    )
                    Text(
                        text = formatRupiah(booking.totalAmount),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (effectiveStatus == "pending_payment") {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.emeraldBg,
                            border = BorderStroke(0.75.dp, colors.emeraldBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onConfirmClick)
                        ) {
                            Text(
                                text = "Konfirmasi Lunas",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.emeraldText,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            )
                        }
                    } else if (effectiveStatus == "confirmed") {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AlpineEmeraldDark,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onCompleteClick)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Selesai",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    } else if (effectiveStatus == "completed" && booking.hasReviewed) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = colors.warningText,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Diulas",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textSecondary
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Transparent,
                        border = BorderStroke(0.75.dp, palette.hairline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onDetailClick)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Detail",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    if (canDelete && !isSelectionMode) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.dangerBg,
                            border = BorderStroke(0.75.dp, colors.dangerBorder),
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onDeleteClick() }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Hapus Booking",
                                    tint = colors.dangerText,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadgePill(
    label: String,
    bg: Color,
    fg: Color,
    dotColor: Color
) {
    Surface(
        shape = CircleShape,
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AdminBookingDetailContent(
    booking: Booking,
    context: Context,
    palette: BookingAtelierPalette,
    nowMs: Long = System.currentTimeMillis(),
    canDelete: Boolean = true,
    onCopyBookingId: () -> Unit,
    onConfirmClick: () -> Unit,
    onCompleteClick: () -> Unit,
    onCancelClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val effectiveStatus = booking.resolveEffectiveStatus(nowMs)
    val statusVisual = resolveBookingStatusVisual(effectiveStatus, colors)
    val shortId = remember(booking.id) { "#${booking.id.takeLast(8).uppercase()}" }
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", BookingLocale) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Clean Dossier Sheet Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Detail Pemesanan",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onCopyBookingId)
                        .padding(vertical = 2.dp)
                ) {
                    Text(
                        text = shortId,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Salin ID Booking",
                        tint = colors.textMuted,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            StatusBadgePill(
                label = statusVisual.detailLabel,
                bg = statusVisual.bg,
                fg = statusVisual.fg,
                dotColor = statusVisual.dot
            )
        }

        // 2. Hero Summary Card (Mountain + Date + Pax + Total Payment)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = palette.modalSection,
            border = BorderStroke(0.75.dp, palette.hairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = booking.mountainName,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${booking.climbingDate} · ${booking.ticketQuantity} Orang",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            color = colors.textSecondary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = formatRupiah(booking.totalAmount),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.skyAccent
                        )
                        Text(
                            text = "${booking.ticketQuantity} × ${formatRupiah(booking.priceSnapshot)}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = colors.textMuted
                        )
                    }
                }
            }
        }

        // 3. Ketua Rombongan & Direct Contact Actions
        DetailAtelierSection(
            eyebrow = "KETUA ROMBONGAN",
            palette = palette,
            colors = colors
        ) {
            DetailLedgerRow(label = "Nama Lengkap", value = booking.hikerName)
            HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)
            DetailLedgerRow(
                label = "NIK / KTP",
                value = booking.hikerIdNumber.ifBlank { "-" },
                useMono = booking.hikerIdNumber.isNotBlank()
            )
            HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)
            DetailLedgerRow(label = "Email", value = booking.hikerEmail.ifBlank { "-" })
            HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)
            DetailLedgerRow(
                label = "Telepon / WA",
                value = booking.hikerPhone.ifBlank { "-" },
                useMono = booking.hikerPhone.isNotBlank()
            )

            if (booking.hikerPhone.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = colors.infoBg,
                        border = BorderStroke(0.75.dp, colors.infoBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .clickable {
                                val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${booking.hikerPhone}"))
                                context.startActivity(callIntent)
                            }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = null,
                                tint = colors.skyAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Panggil",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.skyAccent
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = colors.emeraldBg,
                        border = BorderStroke(0.75.dp, colors.emeraldBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .clickable {
                                val cleanPhone = booking.hikerPhone.replace("[^0-9]".toRegex(), "").let {
                                    if (it.startsWith("0")) "62" + it.drop(1) else it
                                }
                                val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$cleanPhone"))
                                context.startActivity(waIntent)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "WhatsApp",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.emeraldText
                            )
                        }
                    }
                }
            }
        }

        // 4. Kontak Darurat Keluarga
        DetailAtelierSection(
            eyebrow = "KONTAK DARURAT KELUARGA",
            palette = palette,
            colors = colors
        ) {
            DetailLedgerRow(
                label = "Nama Kontak",
                value = booking.emergencyContactName.ifBlank { "-" }
            )
            HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)
            DetailLedgerRow(
                label = "No. Darurat",
                value = booking.emergencyContactPhone.ifBlank { "-" },
                useMono = booking.emergencyContactPhone.isNotBlank(),
                valueColor = if (booking.emergencyContactPhone.isNotBlank()) colors.primary else colors.textPrimary,
                onClick = if (booking.emergencyContactPhone.isNotBlank()) {
                    {
                        val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${booking.emergencyContactPhone}"))
                        context.startActivity(callIntent)
                    }
                } else {
                    null
                }
            )
        }

        // 5. Riwayat Waktu & Posko
        DetailAtelierSection(
            eyebrow = "RIWAYAT WAKTU",
            palette = palette,
            colors = colors
        ) {
            DetailLedgerRow(
                label = "Dibuat pada",
                value = dateFormatter.format(Date(booking.createdAt)),
                useMono = true
            )
            if (effectiveStatus == "pending_payment" || effectiveStatus == "expired") {
                HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)
                DetailLedgerRow(
                    label = "Batas Pembayaran",
                    value = dateFormatter.format(Date(booking.paymentDeadline)),
                    useMono = true,
                    valueColor = colors.warningText
                )
            }
            if (booking.isCheckedIn) {
                HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)
                DetailLedgerRow(
                    label = "Status Posko",
                    value = "Sudah Check-in QR",
                    valueColor = colors.skyAccent
                )
            } else if (booking.isCheckedOut) {
                HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)
                DetailLedgerRow(
                    label = "Status Posko",
                    value = "Sudah Check-out QR",
                    valueColor = colors.emeraldText
                )
            }
            if (effectiveStatus == "completed") {
                HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)
                DetailLedgerRow(
                    label = "Diselesaikan",
                    value = if (booking.completedAt > 0) dateFormatter.format(Date(booking.completedAt)) else "Telah Selesai",
                    useMono = booking.completedAt > 0
                )
                HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)
                DetailLedgerRow(
                    label = "Ulasan Pendaki",
                    value = if (booking.hasReviewed) "Sudah Diulas" else "Belum Diulas"
                )
            }
            if (effectiveStatus == "cancelled") {
                HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)
                DetailLedgerRow(
                    label = "Dibatalkan pada",
                    value = if (booking.cancelledAt > 0) dateFormatter.format(Date(booking.cancelledAt)) else "-",
                    useMono = booking.cancelledAt > 0
                )
                HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)
                DetailLedgerRow(
                    label = "Alasan",
                    value = booking.cancellationReason.ifBlank { "-" }
                )
            }
        }

        // 6. Primary Action Buttons
        if (effectiveStatus == "pending_payment" || effectiveStatus == "confirmed") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onCancelClick()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.dangerText),
                    border = BorderStroke(1.dp, colors.dangerBorder),
                    shape = RoundedCornerShape(13.dp)
                ) {
                    Text(
                        text = "Batalkan Booking",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = {
                        onDismiss()
                        if (effectiveStatus == "pending_payment") onConfirmClick() else onCompleteClick()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AlpineEmeraldDark,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(13.dp)
                ) {
                    Text(
                        text = if (effectiveStatus == "pending_payment") "Konfirmasi Lunas" else "Tandai Selesai",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }

        if (canDelete) {
            OutlinedButton(
                onClick = {
                    onDismiss()
                    onDeleteClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = colors.dangerText
                ),
                border = BorderStroke(1.dp, colors.dangerBorder),
                shape = RoundedCornerShape(13.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Hapus Data Booking",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun DetailAtelierSection(
    eyebrow: String,
    palette: BookingAtelierPalette,
    colors: GoSummitColors,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = eyebrow,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textMuted,
            letterSpacing = 1.4.sp,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = palette.modalSection,
            border = BorderStroke(0.75.dp, palette.hairline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun DetailLedgerRow(
    label: String,
    value: String,
    useMono: Boolean = false,
    valueColor: Color? = null,
    onClick: (() -> Unit)? = null
) {
    val colors = GoSummitThemeColors.current
    val rowModifier = Modifier
        .fillMaxWidth()
        .then(
            if (onClick != null) {
                Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onClick)
                    .padding(vertical = 2.dp)
            } else {
                Modifier.padding(vertical = 1.dp)
            }
        )

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 12.sp,
            color = colors.textSecondary
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            fontFamily = if (useMono) JetBrainsMonoFontFamily else PlusJakartaSansFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = valueColor ?: colors.textPrimary,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}

private fun formatRupiah(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(BookingLocale)
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}

@Composable
private fun AdminReviewCard(
    review: CommunityReview,
    palette: BookingAtelierPalette,
    onTogglePin: () -> Unit
) {
    val colors = GoSummitThemeColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.modalSection,
        border = BorderStroke(0.75.dp, palette.hairline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = review.userName,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "${review.mountainName} • ${review.climbingDate}",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.5.sp,
                        color = colors.textSecondary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(review.rating.coerceIn(1, 5)) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = colors.warningText,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Text(
                text = "\"${review.storyText}\"",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = colors.textPrimary
            )

            HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = null,
                        tint = if (review.isPinned) colors.emeraldText else colors.textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (review.isPinned) "Disematkan di Beranda" else "Tidak Disematkan",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (review.isPinned) colors.emeraldText else colors.textSecondary
                    )
                }

                Switch(
                    checked = review.isPinned,
                    onCheckedChange = { onTogglePin() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AlpineEmeraldDark,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = colors.border
                    )
                )
            }
        }
    }
}
