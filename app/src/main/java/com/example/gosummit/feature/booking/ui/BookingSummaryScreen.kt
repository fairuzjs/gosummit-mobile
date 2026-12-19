package com.example.gosummit.feature.booking.ui

import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.core.common.GoSummitConfirmButton
import com.example.gosummit.core.common.GoSummitDialogIconBadge
import com.example.gosummit.core.common.GoSummitModalItem
import com.example.gosummit.core.common.GoSummitModalVisibility
import com.example.gosummit.core.common.GoSummitDismissButton
import com.example.gosummit.core.common.GoSummitConfirmationDialog
import com.example.gosummit.core.common.LocalGoSummitNotifications
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gosummit.core.common.ErrorStateView
import com.example.gosummit.core.common.LoadingView
import com.example.gosummit.core.common.Resource
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.OriginPostCatalog
import com.example.gosummit.feature.booking.ui.components.*
import com.example.gosummit.feature.booking.viewmodel.BookingSummaryViewModel
import com.example.gosummit.ui.theme.*

@Composable
fun BookingSummaryScreen(
    bookingId: String,
    onNavigateBack: () -> Unit,
    onNavigateToPayment: (String) -> Unit,
    onNavigateToTicketsHistory: () -> Unit,
    onNavigateToTicketDetail: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: BookingSummaryViewModel = viewModel()
) = BookingFlowTheme {
    LaunchedEffect(bookingId) { viewModel.loadBooking(bookingId) }
    val state by viewModel.uiState.collectAsState()
    val snackbar = LocalGoSummitNotifications.current
    val booking = (state.bookingResult as? Resource.Success)?.data
    val now = rememberBookingNow(booking?.paymentDeadline ?: 0L)
    val payable = booking?.isPayable(now) == true
    LaunchedEffect(booking?.id, booking?.bookingStatus, booking?.paymentDeadline, now) {
        if (booking != null && booking.isPaymentExpired(now)) {
            viewModel.syncExpiredIfNeeded(booking, now)
        }
    }
    var showManifest by rememberSaveable(bookingId) { mutableStateOf(false) }
    LaunchedEffect(state.message, state.error) {
        (state.message ?: state.error)?.let { snackbar.showSnackbar(it, status = if (state.message != null) NotificationStatus.Success else NotificationStatus.Error); viewModel.clearFeedback() }
    }
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .ambientAlpineBackdrop(),
        containerColor = Color.Transparent,
        topBar = {
            Column {
                BookingTopBar("Ringkasan Pemesanan", onNavigateBack)
                BookingStepIndicator(2, availableSteps = if (payable && !state.isCancelling) setOf(1, 2, 3) else setOf(1, 2),
                    onStepClick = { step ->
                        if (step == 1) showManifest = true
                        if (step == 3 && payable) onNavigateToPayment(bookingId)
                    })
            }
        },

        bottomBar = {
            if (booking != null) BookingBottomBar {
                if (payable) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(viewModel::showCancelConfirmation, enabled = !state.isCancelling,
                            modifier = Modifier.heightIn(min = 52.dp), shape = RoundedCornerShape(13.dp),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = DarkGoSummitColors.dangerBg, contentColor = DarkGoSummitColors.dangerText),
                            border = BorderStroke(1.dp, DarkGoSummitColors.dangerBorder),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)) {
                            Text("Batalkan", style = MaterialTheme.typography.labelMedium)
                        }
                        BookingAction("Lanjutkan Pembayaran →", { onNavigateToPayment(booking.id) },
                            Modifier.weight(1f), enabled = !state.isCancelling)
                    }
                } else if (booking.bookingStatus == "confirmed" || booking.bookingStatus == "completed") {
                    BookingAction("Lihat E-Tiket →", { onNavigateToTicketDetail(booking.id) }, Modifier.fillMaxWidth())
                    if (booking.canBeCancelled) TextButton(viewModel::showCancelConfirmation, Modifier.fillMaxWidth()) {
                        Text("Batalkan Pemesanan", color = DarkGoSummitColors.dangerText)
                    }
                } else {
                    BookingAction("Kembali ke Riwayat Tiket", onNavigateToTicketsHistory, Modifier.fillMaxWidth())
                }
            }
        }
    ) { padding ->
        when (val result = state.bookingResult) {
            is Resource.Loading -> LoadingView(message = "Memuat ringkasan…", modifier = Modifier.padding(padding))
            is Resource.Error -> ErrorStateView(message = result.message,
                onRetryClick = { viewModel.loadBooking(bookingId) }, modifier = Modifier.padding(padding))
            is Resource.Success -> Column(
                Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp).padding(top = 6.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (payable) {
                    Surface(color = DarkGoSummitColors.warningBg, border = BorderStroke(1.dp, DarkGoSummitColors.warningBorder),
                        shape = RoundedCornerShape(13.dp)) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.HourglassTop, null, Modifier.size(16.dp), DarkGoSummitColors.warningText)
                                Text("Menunggu Pembayaran", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, color = DarkGoSummitColors.warningText)
                                Text(bookingCountdown(result.data.paymentDeadline, now), fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelMedium, color = DarkGoSummitColors.warningText)
                            }
                            Text("Selesaikan sebelum ${bookingDeadline(result.data.paymentDeadline)}", style = MaterialTheme.typography.labelSmall,
                                color = DarkGoSummitColors.warningText)
                        }
                    }
                } else {
                    BookingCard {
                        Text(when (result.data.resolveEffectiveStatus(now)) {
                            "confirmed" -> "✓ Pembayaran Lunas"
                            "completed" -> "✓ Pendakian Selesai"
                            "cancelled" -> "Pemesanan Dibatalkan"
                            else -> "Batas Pembayaran Berakhir"
                        }, color = if (result.data.resolveEffectiveStatus(now) in listOf("confirmed", "completed")) AlpineEmerald else DarkGoSummitColors.dangerText,
                            style = MaterialTheme.typography.titleSmall)
                        if (result.data.cancellationReason.isNotBlank()) Text(result.data.cancellationReason, style = MaterialTheme.typography.bodySmall)
                    }
                }
                ExpeditionPass(result.data)
                BookingCard {
                    Text("Rincian Komponen Biaya", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    BookingCostBreakdown(result.data)
                }
                Text("Pastikan identitas dan jadwal pendakian sudah sesuai sebelum melanjutkan pembayaran.",
                    style = MaterialTheme.typography.labelSmall, color = AlpineTextSecondary)
            }
            else -> Unit
        }
    }
    GoSummitModalItem(booking?.takeIf { showManifest }) { manifestBooking ->
        BookingManifestDialog(manifestBooking) { showManifest = false }
    }
    GoSummitModalVisibility(state.showCancelDialog && booking != null) {
        GoSummitConfirmationDialog(
            onDismissRequest = {
                if (!state.isCancelling) viewModel.dismissCancelConfirmation()
            },
            icon = {
                GoSummitDialogIconBadge(
                    imageVector = Icons.Default.WarningAmber,
                    tint = DarkGoSummitColors.dangerText,
                    containerColor = DarkGoSummitColors.dangerBg,
                    borderColor = DarkGoSummitColors.dangerBorder
                )
            },
            title = { Text("Batalkan pemesanan?") },
            text = { Text("Pemesanan akan dibatalkan dan kuota pendakian dikembalikan.") },
            confirmButton = {
                GoSummitConfirmButton({ viewModel.cancelCurrentBooking() }, enabled = !state.isCancelling, destructive = true) {
                    Text(if (state.isCancelling) "Membatalkan…" else "Ya, Batalkan")
                }
            },
            dismissButton = {
                GoSummitDismissButton(viewModel::dismissCancelConfirmation, enabled = !state.isCancelling) { Text("Kembali") }
            }
        )
    }
}

@Composable
internal fun ExpeditionPass(booking: Booking) {
    val origin = OriginPostCatalog.resolveOriginPost(
        booking.mountainName, booking.originPostCode, booking.originPostName, booking.originGate
    )
    val passShape = RoundedCornerShape(20.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = passShape, tier = LiquidGlassTier.Card),
        shape = passShape,
        color = Color.Transparent,
        contentColor = AlpineTextPrimary
    ) {
        Column {
            Column(
                Modifier.fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(AlpineBlueAccent, Color(0xFF163B88))))
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Terrain, null, Modifier.size(18.dp), Color.White)
                        Text(
                            "EXPEDITION PASS",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.7.sp
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFF0A142D).copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                    ) {
                        Text(
                            text = bookingCode(booking.id),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color(0xFFBFDBFE),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = booking.mountainName,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "GoSummit",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = .78f)
                    )
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.18f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PassTelemetryField(
                        label = "JADWAL",
                        value = bookingDate(booking.climbingDate, short = true),
                        modifier = Modifier.weight(0.95f)
                    )
                    PassTelemetryField(
                        label = "POSKO ASAL",
                        value = "${origin.name} • ${origin.gate}",
                        modifier = Modifier.weight(1.45f)
                    )
                    PassTelemetryField(
                        label = "PESERTA",
                        value = "${booking.ticketQuantity} Orang",
                        alignment = Alignment.End,
                        modifier = Modifier.weight(0.75f)
                    )
                }
            }
            // Both notches and the dashed line share this exact section boundary.
            TicketPerforation()
            Column(Modifier.padding(start = 18.dp, end = 18.dp, bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("MANIFEST PENDAKI", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = AlpineSkyAccent)
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = AlpineCardElevated,
                        border = BorderStroke(1.dp, AlpineBorder)
                    ) {
                        Text(
                            "${booking.ticketQuantity} PENDAKI",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = AlpineTextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                BookingManifest(booking, showOriginInGrid = false)
            }
        }
    }
}

@Composable
private fun PassTelemetryField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    alignment: Alignment.Horizontal = Alignment.Start
) {
    Column(modifier = modifier, horizontalAlignment = alignment, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.7.sp,
            color = Color(0xFFBFDBFE)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = if (alignment == Alignment.End) TextAlign.End else TextAlign.Start
        )
    }
}
