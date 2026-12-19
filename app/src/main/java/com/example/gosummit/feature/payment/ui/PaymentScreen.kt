package com.example.gosummit.feature.payment.ui

import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.core.common.GoSummitModalItem
import com.example.gosummit.core.common.LocalGoSummitNotifications
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gosummit.core.common.AlpinePaymentFailedOverlay
import com.example.gosummit.core.common.AlpineTicketPrintAndStampOverlay
import com.example.gosummit.core.common.ErrorStateView
import com.example.gosummit.core.common.LoadingView
import com.example.gosummit.core.common.Resource
import com.example.gosummit.core.widget.TicketWidgetSyncManager
import com.example.gosummit.domain.model.Ticket
import com.example.gosummit.feature.booking.ui.components.*
import com.example.gosummit.feature.payment.viewmodel.PaymentViewModel
import com.example.gosummit.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PaymentScreen(
    bookingId: String,
    onNavigateBack: () -> Unit,
    onPaymentSuccessNavigateToTicket: (String) -> Unit,
    onPaymentFailedNavigateToHistory: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: PaymentViewModel = viewModel()
) = BookingFlowTheme {
    LaunchedEffect(bookingId) { viewModel.loadBooking(bookingId) }
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbar = LocalGoSummitNotifications.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var simulatedSuccess by rememberSaveable(bookingId) { mutableStateOf(true) }
    var showManifest by rememberSaveable(bookingId) { mutableStateOf(false) }
    var celebratedTicket by remember { mutableStateOf<Ticket?>(null) }
    val booking = (state.bookingResult as? Resource.Success)?.data
    val now = rememberBookingNow(booking?.paymentDeadline ?: 0L)
    val payable = booking?.isPayable(now) == true
    LaunchedEffect(booking?.id, booking?.bookingStatus, booking?.paymentDeadline, now) {
        if (booking != null && booking.isPaymentExpired(now)) {
            viewModel.syncExpiredIfNeeded(booking, now)
        }
    }
    val busy = state.paymentResult is Resource.Loading ||
        celebratedTicket != null ||
        state.failedPaymentBooking != null
    BackHandler(enabled = state.paymentResult is Resource.Loading) {}
    val copy: (String, String) -> Unit = { value, feedback ->
        clipboard.setText(AnnotatedString(value))
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(feedback, actionLabel = "Tutup", duration = SnackbarDuration.Short)
        }
    }
    LaunchedEffect(state.paymentResult) {
        when (val result = state.paymentResult) {
            is Resource.Success -> {
                celebratedTicket = result.data
                TicketWidgetSyncManager.onPaymentSuccess(context, result.data)
                viewModel.resetPaymentResult()
            }
            is Resource.Error -> {
                snackbar.currentSnackbarData?.dismiss()
                snackbar.showSnackbar(result.message, actionLabel = "Tutup", status = NotificationStatus.Error)
                viewModel.resetPaymentResult()
            }
            else -> Unit
        }
    }
    Box(modifier.fillMaxSize().ambientAlpineBackdrop()) {
        Scaffold(containerColor = Color.Transparent,
            topBar = {
                Column {
                    BookingTopBar("Pembayaran Tiket", onNavigateBack)
                    BookingStepIndicator(3, availableSteps = if (busy) emptySet() else setOf(1, 2, 3), onStepClick = {
                        if (it == 1) showManifest = true
                        if (it == 2) onNavigateBack()
                    })
                }
            }, 
            bottomBar = {
                if (booking != null) BookingBottomBar {
                    val effectiveBottomStatus = booking.resolveEffectiveStatus(now)
                    BookingAction("Konfirmasi & Selesaikan Pembayaran →", {
                        if (payable && !busy) {
                            viewModel.executeSimulatedPayment(simulatedSuccess)
                        }
                    }, Modifier.fillMaxWidth(), enabled = payable && celebratedTicket == null && state.failedPaymentBooking == null,
                        loading = state.paymentResult is Resource.Loading)
                    val bottomHelperText = when {
                        payable -> "Mode Demo • Tidak ada saldo riil yang dipotong."
                        effectiveBottomStatus == "cancelled" -> "Pembayaran gagal atau dibatalkan. Kuota pendakian telah dikembalikan."
                        effectiveBottomStatus == "expired" -> "Batas waktu pembayaran telah berakhir."
                        else -> "Pembayaran tidak tersedia untuk status pesanan ini."
                    }
                    Text(bottomHelperText,
                        style = MaterialTheme.typography.labelSmall, color = AlpineTextSecondary)
                }
            }
        ) { padding ->
            when (val result = state.bookingResult) {
                is Resource.Loading -> LoadingView(message = "Memuat pembayaran…", modifier = Modifier.padding(padding))
                is Resource.Error -> ErrorStateView(message = result.message, onRetryClick = { viewModel.loadBooking(bookingId) },
                    modifier = Modifier.padding(padding))
                is Resource.Success -> {
                    val item = result.data
                    val suffix = item.id.filter { it.isDigit() }.takeLast(1).ifEmpty { "5" }
                    val va = "880123456789$suffix"
                    Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp).padding(top = 6.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        val effectiveStatus = item.resolveEffectiveStatus(now)
                        val deadlineTint = when {
                            payable -> Color(0xFFFBBF24)
                            effectiveStatus == "confirmed" || effectiveStatus == "completed" -> AlpineEmerald
                            else -> DarkGoSummitColors.dangerText
                        }
                        val deadlineLabel = when {
                            payable -> "Batas ${bookingDeadline(item.paymentDeadline)}"
                            effectiveStatus == "expired" -> "Waktu habis"
                            effectiveStatus == "cancelled" -> "Dibatalkan"
                            effectiveStatus == "confirmed" || effectiveStatus == "completed" -> "Lunas"
                            else -> "Tidak aktif"
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Transparent,
                            border = BorderStroke(
                                1.1.dp,
                                Brush.linearGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.34f),
                                        Color(0xFF60A5FA).copy(alpha = 0.32f),
                                        Color.White.copy(alpha = 0.16f)
                                    )
                                )
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(Color(0xFF1B459E), Color(0xFF143173), Color(0xFF0E214F))
                                        )
                                    )
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "Total Tagihan Pembayaran",
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFFDBEAFE).copy(alpha = 0.88f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color(0xFF0A142D).copy(alpha = 0.68f),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "ID: ",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF93C5FD)
                                            )
                                            Text(
                                                bookingCode(item.id),
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF93C5FD)
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    val formattedTotal = bookingMoney(item.totalAmount)
                                    Text(
                                        formattedTotal,
                                        modifier = Modifier.weight(1f),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = if (formattedTotal.length > 13) 22.sp else 25.sp,
                                        letterSpacing = (-0.4).sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Surface(
                                        onClick = {
                                            copy(
                                                java.math.BigDecimal.valueOf(item.totalAmount).stripTrailingZeros().toPlainString(),
                                                "Nominal disalin"
                                            )
                                        },
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color(0xFF1E3B7D).copy(alpha = 0.72f),
                                        border = BorderStroke(1.dp, Color(0xFF60A5FA).copy(alpha = 0.35f))
                                    ) {
                                        Text(
                                            "Salin Nominal",
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFE2E8F0)
                                        )
                                    }
                                }

                                HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(Icons.Default.VerifiedUser, null, Modifier.size(14.dp), AlpineSkyAccent)
                                        Text(
                                            "Termasuk SIMAKSI & Asuransi",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF6EE7B7),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(Icons.Default.HourglassTop, null, Modifier.size(13.dp), deadlineTint)
                                        Text(
                                            deadlineLabel,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = deadlineTint
                                        )
                                    }
                                }
                            }
                        }

                        BookingCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(42.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFF172B56),
                                    border = BorderStroke(1.dp, AlpineBlueLight.copy(alpha = 0.35f))
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            "BCA",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            color = AlpineSkyAccent
                                        )
                                    }
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        "Bank Central Asia (BCA)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = AlpineTextPrimary
                                    )
                                    Text(
                                        "Virtual Account Otomatis",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AlpineTextSecondary
                                    )
                                }
                                Surface(
                                    color = DarkGoSummitColors.emeraldBg,
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(1.dp, DarkGoSummitColors.emeraldBorder)
                                ) {
                                    Text(
                                        "Auto Verifikasi",
                                        Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DarkGoSummitColors.emeraldText
                                    )
                                }
                            }

                            Surface(
                                color = AlpineCardInset,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, AlpineBorder)
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            "NOMOR VIRTUAL ACCOUNT",
                                            fontSize = 10.sp,
                                            letterSpacing = 0.6.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = AlpineTextSecondary
                                        )
                                        Text(
                                            va.chunked(4).joinToString(" "),
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            letterSpacing = 0.6.sp
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Surface(
                                        onClick = { copy(va, "Nomor Virtual Account disalin") },
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFF162C58),
                                        border = BorderStroke(1.dp, AlpineBlueLight.copy(alpha = 0.45f))
                                    ) {
                                        Text(
                                            "Salin",
                                            Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = AlpineSkyAccent
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Nama Penerima", style = MaterialTheme.typography.bodySmall, color = AlpineTextSecondary)
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    "GoSummit - ${item.hikerName}",
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = AlpineTextPrimary,
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        BookingAccordion("Rincian Transaksi & Jadwal", leadingIcon = Icons.AutoMirrored.Filled.ReceiptLong) {
                            BookingValue("Gunung & Jadwal", "${item.mountainName} • ${bookingDate(item.climbingDate)} • ${item.ticketQuantity} Orang")
                            BookingCostBreakdown(item)
                        }
                        BookingAccordion("Petunjuk Transfer Virtual Account", leadingIcon = Icons.Default.Info) {
                            listOf("Buka BCA mobile atau ATM BCA.", "Pilih Transfer → BCA Virtual Account.",
                                "Masukkan nomor VA dan cocokkan nama penerima.", "Periksa nominal lalu selesaikan transfer. Status diperbarui otomatis.").forEachIndexed { index, instruction ->
                                Text("${index + 1}. $instruction", style = MaterialTheme.typography.bodySmall, color = AlpineTextSecondary)
                            }
                        }

                        BookingCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(36.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF162A52),
                                    border = BorderStroke(1.dp, AlpineBlueLight.copy(alpha = 0.28f))
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.CreditCard, null, Modifier.size(18.dp), tint = AlpineSkyAccent)
                                    }
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        "Simulasi Pembayaran (Demo)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = AlpineTextPrimary
                                    )
                                    Text(
                                        "Pilih skenario hasil untuk pengujian alur:",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AlpineTextSecondary
                                    )
                                }
                                Surface(
                                    color = DarkGoSummitColors.warningBg,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, DarkGoSummitColors.warningBorder)
                                ) {
                                    Text(
                                        "Mode Uji",
                                        Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DarkGoSummitColors.warningText
                                    )
                                }
                            }
                            Row(
                                Modifier.fillMaxWidth().selectableGroup(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SimulationOption(
                                    label = "Berhasil (Lunas)",
                                    selected = simulatedSuccess,
                                    enabled = !busy && payable,
                                    icon = Icons.Default.Check,
                                    isSuccessTone = true,
                                    modifier = Modifier.weight(1f)
                                ) { simulatedSuccess = true }
                                SimulationOption(
                                    label = "Simulasi Gagal",
                                    selected = !simulatedSuccess,
                                    enabled = !busy && payable,
                                    icon = Icons.Default.Close,
                                    isSuccessTone = false,
                                    modifier = Modifier.weight(1f)
                                ) { simulatedSuccess = false }
                            }
                        }
                    }
                }
                else -> Unit
            }
        }
        GoSummitModalItem(booking?.takeIf { showManifest }) { manifestBooking ->
            BookingManifestDialog(manifestBooking) { showManifest = false }
        }
        celebratedTicket?.let { ticket ->
            AlpineTicketPrintAndStampOverlay(visible = true, mountainName = ticket.mountainName,
                climbingDate = ticket.climbingDate, ticketCode = ticket.ticketCode,
                ticketQuantity = ticket.ticketQuantity, totalAmountText = bookingMoney(booking?.totalAmount ?: 0.0),
                onCelebrationFinished = { onPaymentSuccessNavigateToTicket(ticket.id) })
        }
        state.failedPaymentBooking?.let { failedBooking ->
            AlpinePaymentFailedOverlay(
                visible = true,
                mountainName = failedBooking.mountainName,
                climbingDate = bookingDate(failedBooking.climbingDate),
                bookingCode = bookingCode(failedBooking.id),
                ticketQuantity = failedBooking.ticketQuantity,
                totalAmountText = bookingMoney(failedBooking.totalAmount),
                failureReason = state.failedPaymentReason ?: failedBooking.cancellationReason,
                onOverlayFinished = {
                    onPaymentFailedNavigateToHistory()
                    scope.launch {
                        delay(300)
                        viewModel.clearFailedPaymentEvent()
                    }
                }
            )
        }
    }
}

@Composable
private fun SimulationOption(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    icon: ImageVector,
    isSuccessTone: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val containerColor = when {
        selected && isSuccessTone -> DarkGoSummitColors.emeraldBg
        selected && !isSuccessTone -> DarkGoSummitColors.dangerBg
        else -> colors.surfaceInset
    }
    val borderColor = when {
        selected && isSuccessTone -> AlpineEmerald.copy(alpha = 0.8f)
        selected && !isSuccessTone -> Color(0xFFEF4444).copy(alpha = 0.8f)
        else -> colors.border
    }
    val contentColor = when {
        selected && isSuccessTone -> Color(0xFF6EE7B7)
        selected && !isSuccessTone -> DarkGoSummitColors.dangerText
        else -> AlpineTextSecondary
    }
    val iconTint = when {
        selected && isSuccessTone -> Color(0xFF6EE7B7)
        isSuccessTone -> AlpineEmerald
        selected -> DarkGoSummitColors.dangerText
        else -> Color(0xFFF87171)
    }
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (selected) 1.2.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 46.dp)
                .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, Modifier.size(15.dp), tint = iconTint)
            Spacer(Modifier.width(5.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                fontSize = 11.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
