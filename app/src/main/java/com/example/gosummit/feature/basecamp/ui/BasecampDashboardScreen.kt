package com.example.gosummit.feature.basecamp.ui

import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gosummit.core.common.GoSummitBrandMark
import com.example.gosummit.core.common.LocalGoSummitNotifications
import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.core.common.pressScale
import com.example.gosummit.domain.model.AdminPeriod
import com.example.gosummit.feature.basecamp.viewmodel.BasecampDashboardViewModel
import com.example.gosummit.ui.theme.AlpineEmeraldDark
import com.example.gosummit.ui.theme.GoSummitColors
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt

private val BasecampLocale = Locale.forLanguageTag("id-ID")

internal fun formatBasecampNumber(value: Number): String =
    NumberFormat.getIntegerInstance(BasecampLocale).format(value)

internal fun formatBasecampRupiah(value: Double): String =
    NumberFormat.getCurrencyInstance(BasecampLocale).apply { maximumFractionDigits = 0 }.format(value)

internal fun formatBasecampOccupancyPercent(ratio: Float): String {
    val pct = (ratio.coerceIn(0f, 1f) * 100f).roundToInt()
    return "$pct%"
}

internal fun computeBasecampProgressFraction(occupied: Long, capacity: Long): Float {
    if (capacity <= 0L) return 0f
    return (occupied.toFloat() / capacity.toFloat()).coerceIn(0f, 1f)
}

private data class BasecampAtelierPalette(
    val tonalSurface: Color,
    val segmentedTrack: Color,
    val segmentedActive: Color,
    val hairline: Color,
    val solidMenu: Color,
    val dockScrimTop: Color,
    val dockScrimBottom: Color
)

private fun basecampAtelierPalette(colors: GoSummitColors): BasecampAtelierPalette {
    return if (colors.isDark) {
        BasecampAtelierPalette(
            tonalSurface = Color(0xFF121C30),
            segmentedTrack = Color(0xFF0A1120),
            segmentedActive = Color(0xFF1C2C4B),
            hairline = colors.border.copy(alpha = 0.55f),
            solidMenu = Color(0xFF0E1729),
            dockScrimTop = Color.Transparent,
            dockScrimBottom = colors.bg
        )
    } else {
        BasecampAtelierPalette(
            tonalSurface = Color(0xFFEEF3FA),
            segmentedTrack = Color(0xFFE7EEF8),
            segmentedActive = Color(0xFFFFFFFF),
            hairline = colors.border.copy(alpha = 0.78f),
            solidMenu = Color(0xFFFFFFFF),
            dockScrimTop = Color.Transparent,
            dockScrimBottom = colors.bg
        )
    }
}

@Composable
fun BasecampDashboardScreen(
    onNavigateBackToUserMode: () -> Unit,
    onNavigateToQrScanner: () -> Unit,
    onNavigateToBookings: (AdminPeriod) -> Unit,
    onNavigateToSchedules: (String?) -> Unit,
    onNavigateToAddSchedule: (String?) -> Unit,
    onNavigateToWeekend: (LocalDate, String?) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BasecampDashboardViewModel = viewModel()
) {
    val colors = GoSummitThemeColors.current
    val palette = remember(colors.isDark, colors.bg, colors.border) { basecampAtelierPalette(colors) }
    val state by viewModel.uiState.collectAsState()
    val snackbar = LocalGoSummitNotifications.current
    val context = LocalContext.current
    var menuOpen by remember { mutableStateOf(false) }

    val reducedMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                viewModel.updateDate()
                delay(30_000)
            }
        }
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { msg ->
            snackbar.showSnackbar(msg, status = NotificationStatus.Error)
            viewModel.clearFeedback()
        }
    }

    val primaryMountainId = state.managedMountains.firstOrNull()?.id
    val overview = state.overview
    val weekend = state.weekend
    val weekendProgress = remember(weekend.occupied, weekend.capacity) {
        computeBasecampProgressFraction(weekend.occupied, weekend.capacity)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.bg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 112.dp)
            ) {
                // 1. Editorial Topographic Header Stage (Brand Mark + Mountain Title + Live Sync)
                BasecampEditorialHeader(
                    mountainNamesLabel = state.managedMountainNamesLabel,
                    isLoading = state.isLoading,
                    menuOpen = menuOpen,
                    reducedMotion = reducedMotion,
                    colors = colors,
                    palette = palette,
                    onRefreshClick = viewModel::loadDashboardData,
                    onMenuToggle = { menuOpen = it },
                    onNavigateBackToUserMode = onNavigateBackToUserMode,
                    onNavigateToQrScanner = onNavigateToQrScanner,
                    onNavigateToAddSchedule = { onNavigateToAddSchedule(primaryMountainId) }
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // 2. Open Editorial Dual KPI Strip (Sedang Mendaki | Kuota Akhir Pekan)
                    BasecampDualKpiStrip(
                        activePax = state.activeCheckedInPax,
                        activeGroups = state.activeCheckedInCount,
                        weekendRemaining = weekend.remaining,
                        weekendOccupied = weekend.occupied,
                        weekendCapacity = weekend.capacity,
                        weekendScheduleCount = weekend.scheduleCount,
                        weekendRatio = weekendProgress,
                        colors = colors,
                        palette = palette,
                        onOnTrailClick = { onNavigateToBookings(state.selectedPeriod) },
                        onQuotaClick = {
                            if (weekend.scheduleCount > 0) {
                                onNavigateToWeekend(weekend.start, primaryMountainId)
                            } else {
                                onNavigateToAddSchedule(primaryMountainId)
                            }
                        }
                    )

                    // 3. Ringkasan Operasional (Segmented Period Switcher + Tonal Booking Card)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "RINGKASAN BOOKING",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textMuted,
                                letterSpacing = 1.4.sp
                            )
                            Text(
                                text = "Tgl booking dibuat",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.sp,
                                color = colors.textMuted
                            )
                        }

                        BasecampPeriodSegmentedControl(
                            selected = state.selectedPeriod,
                            onSelect = viewModel::selectPeriod,
                            colors = colors,
                            palette = palette
                        )

                        val summaryInteraction = remember { MutableInteractionSource() }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = palette.tonalSurface,
                            border = BorderStroke(0.75.dp, palette.hairline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .pressScale(interactionSource = summaryInteraction)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(
                                    interactionSource = summaryInteraction,
                                    indication = LocalIndication.current,
                                    onClick = { onNavigateToBookings(state.selectedPeriod) }
                                )
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column {
                                        Text(
                                            text = "Booking ${state.selectedPeriod.label}",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 11.5.sp,
                                            color = colors.textSecondary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(verticalAlignment = Alignment.Bottom) {
                                            Text(
                                                text = formatBasecampNumber(overview.total),
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 24.sp,
                                                lineHeight = 28.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.textPrimary
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "transaksi",
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = colors.textSecondary,
                                                modifier = Modifier.padding(bottom = 2.dp)
                                            )
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "Nilai Terkonfirmasi",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 10.5.sp,
                                            color = colors.textMuted
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = formatBasecampRupiah(overview.confirmedValue),
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.emeraldText
                                        )
                                    }
                                }

                                HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min)
                                        .padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    BasecampStatusColumn(
                                        label = "Pending",
                                        value = overview.pending,
                                        valueColor = if (overview.pending > 0) colors.warningText else colors.textSecondary,
                                        colors = colors,
                                        modifier = Modifier.weight(1f)
                                    )
                                    VerticalHairline(palette.hairline)
                                    BasecampStatusColumn(
                                        label = "Lunas",
                                        value = overview.confirmed,
                                        valueColor = if (overview.confirmed > 0) colors.emeraldText else colors.textSecondary,
                                        colors = colors,
                                        modifier = Modifier.weight(1f)
                                    )
                                    VerticalHairline(palette.hairline)
                                    BasecampStatusColumn(
                                        label = "Selesai",
                                        value = overview.completed,
                                        valueColor = if (overview.completed > 0) colors.skyAccent else colors.textSecondary,
                                        colors = colors,
                                        modifier = Modifier.weight(1f)
                                    )
                                    VerticalHairline(palette.hairline)
                                    val cancelledTotal = overview.cancelled + overview.expired
                                    BasecampStatusColumn(
                                        label = "Batal",
                                        value = cancelledTotal,
                                        valueColor = if (cancelledTotal > 0) colors.dangerText else colors.textSecondary,
                                        colors = colors,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 11.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Kelola daftar booking",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.primary
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = colors.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 4. Kapasitas Akhir Pekan (Clean Progress Track tanpa titik ujung aneh)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "KAPASITAS AKHIR PEKAN",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textMuted,
                                letterSpacing = 1.4.sp
                            )
                            Text(
                                text = weekend.dateLabel,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.5.sp,
                                color = colors.textMuted
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = palette.tonalSurface,
                            border = BorderStroke(0.75.dp, palette.hairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (weekend.scheduleCount == 0) {
                                    Text(
                                        text = "Belum ada jadwal dibuka untuk akhir pekan ini.",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.5.sp,
                                        color = colors.textSecondary
                                    )
                                    Button(
                                        onClick = { onNavigateToAddSchedule(primaryMountainId) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AlpineEmeraldDark,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = "Buka Jadwal Akhir Pekan",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.Bottom) {
                                            Text(
                                                text = formatBasecampNumber(weekend.remaining),
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (weekendProgress >= 0.85f) colors.warningText else colors.emeraldText
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "kuota tersisa",
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = colors.textPrimary,
                                                modifier = Modifier.padding(bottom = 1.dp)
                                            )
                                        }
                                        Text(
                                            text = "${formatBasecampNumber(weekend.occupied)} / ${formatBasecampNumber(weekend.capacity)} · ${formatBasecampOccupancyPercent(weekendProgress)}",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = colors.textSecondary
                                        )
                                    }

                                    // Clean continuous pill progress track (no M3 trailing stop dot)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(CircleShape)
                                            .background(palette.segmentedTrack)
                                    ) {
                                        val fillColor = if (weekendProgress >= 0.85f) colors.warningText else colors.emerald
                                        if (weekendProgress > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .fillMaxWidth(weekendProgress.coerceAtLeast(0.03f))
                                                    .clip(CircleShape)
                                                    .background(fillColor)
                                            )
                                        }
                                    }

                                    val weekendInteraction = remember { MutableInteractionSource() }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(
                                                interactionSource = weekendInteraction,
                                                indication = LocalIndication.current,
                                                onClick = { onNavigateToWeekend(weekend.start, primaryMountainId) }
                                            )
                                            .padding(vertical = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Lihat jadwal akhir pekan (${weekend.scheduleCount} jadwal)",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.primary
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = null,
                                            tint = colors.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. Menu Pengelolaan (Atelier Monochrome Hairline List)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "MENU PENGELOLAAN",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textMuted,
                            letterSpacing = 1.4.sp
                        )

                        Column(modifier = Modifier.fillMaxWidth()) {
                            HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)

                            BasecampAtelierNavRow(
                                icon = Icons.Default.ConfirmationNumber,
                                title = "Kelola Booking",
                                subtitle = "Konfirmasi, pembatalan & manifest pendaki",
                                rightMeta = if (overview.pending > 0) "${overview.pending} pending" else null,
                                rightMetaColor = colors.warningText,
                                colors = colors,
                                palette = palette,
                                onClick = { onNavigateToBookings(state.selectedPeriod) }
                            )

                            HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)

                            BasecampAtelierNavRow(
                                icon = Icons.Default.CalendarMonth,
                                title = "Kuota & Harga",
                                subtitle = "Jadwal, kapasitas harian & tarif tiket",
                                rightMeta = if (state.schedules.isNotEmpty()) "${state.schedules.size} jadwal" else null,
                                rightMetaColor = colors.textSecondary,
                                colors = colors,
                                palette = palette,
                                onClick = { onNavigateToSchedules(primaryMountainId) }
                            )

                            HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)

                            BasecampAtelierNavRow(
                                icon = Icons.Default.AddCircleOutline,
                                title = "Tambah Jadwal & Kuota",
                                subtitle = "Buka tanggal pendakian baru untuk posko",
                                rightMeta = null,
                                rightMetaColor = colors.textSecondary,
                                colors = colors,
                                palette = palette,
                                onClick = { onNavigateToAddSchedule(primaryMountainId) }
                            )

                            HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)
                        }
                    }
                }
            }

            // 6. Floating Bottom Scan QR Dock (Always 1-thumb-tap away)
            BasecampBottomScanDock(
                colors = colors,
                palette = palette,
                onScanClick = onNavigateToQrScanner,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun BasecampEditorialHeader(
    mountainNamesLabel: String,
    isLoading: Boolean,
    menuOpen: Boolean,
    reducedMotion: Boolean,
    colors: GoSummitColors,
    palette: BasecampAtelierPalette,
    onRefreshClick: () -> Unit,
    onMenuToggle: (Boolean) -> Unit,
    onNavigateBackToUserMode: () -> Unit,
    onNavigateToQrScanner: () -> Unit,
    onNavigateToAddSchedule: () -> Unit
) {
    val pulseAlpha = if (reducedMotion) {
        1f
    } else {
        val transition = rememberInfiniteTransition(label = "basecamp_live_pulse")
        transition.animateFloat(
            initialValue = 0.40f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "basecamp_live_dot_alpha"
        ).value
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        // Subtle editorial topographic contour curves
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val contour1 = Path().apply {
                moveTo(0f, h * 0.78f)
                cubicTo(w * 0.28f, h * 0.44f, w * 0.56f, h * 0.72f, w, h * 0.36f)
            }
            val contour2 = Path().apply {
                moveTo(0f, h * 0.92f)
                cubicTo(w * 0.34f, h * 0.62f, w * 0.64f, h * 0.88f, w, h * 0.56f)
            }
            val strokeAlpha = if (colors.isDark) 0.14f else 0.16f
            drawPath(
                path = contour1,
                color = colors.emerald.copy(alpha = strokeAlpha),
                style = Stroke(width = 1.1.dp.toPx())
            )
            drawPath(
                path = contour2,
                color = colors.skyAccent.copy(alpha = strokeAlpha * 0.8f),
                style = Stroke(width = 0.9.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GoSummitBrandMark(
                        onDarkSurface = colors.isDark,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "PANEL BASECAMP",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.emeraldText,
                        letterSpacing = 1.5.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = palette.tonalSurface,
                        border = BorderStroke(0.75.dp, palette.hairline),
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !isLoading, onClick = onRefreshClick)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = colors.emeraldText,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Muat ulang",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    Box {
                        Surface(
                            shape = CircleShape,
                            color = palette.tonalSurface,
                            border = BorderStroke(0.75.dp, palette.hairline),
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .clickable { onMenuToggle(true) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Menu basecamp",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { onMenuToggle(false) },
                            containerColor = palette.solidMenu
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Mode pendaki",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 13.sp,
                                        color = colors.textPrimary
                                    )
                                },
                                onClick = {
                                    onMenuToggle(false)
                                    onNavigateBackToUserMode()
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Scan QR tiket",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 13.sp,
                                        color = colors.textPrimary
                                    )
                                },
                                onClick = {
                                    onMenuToggle(false)
                                    onNavigateToQrScanner()
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Tambah jadwal & kuota",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 13.sp,
                                        color = colors.textPrimary
                                    )
                                },
                                onClick = {
                                    onMenuToggle(false)
                                    onNavigateToAddSchedule()
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = mountainNamesLabel,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 25.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                letterSpacing = (-0.5).sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(5.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .graphicsLayer { alpha = pulseAlpha }
                        .clip(CircleShape)
                        .background(colors.emerald)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = "Tersinkron otomatis ke Admin Pusat",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.sp,
                    color = colors.textSecondary
                )
            }
        }

        HorizontalDivider(
            color = palette.hairline,
            thickness = 0.75.dp,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun BasecampDualKpiStrip(
    activePax: Int,
    activeGroups: Int,
    weekendRemaining: Long,
    weekendOccupied: Long,
    weekendCapacity: Long,
    weekendScheduleCount: Int,
    weekendRatio: Float,
    colors: GoSummitColors,
    palette: BasecampAtelierPalette,
    onOnTrailClick: () -> Unit,
    onQuotaClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val leftInteraction = remember { MutableInteractionSource() }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(
                        interactionSource = leftInteraction,
                        indication = LocalIndication.current,
                        onClick = onOnTrailClick
                    )
                    .padding(end = 12.dp, top = 4.dp, bottom = 4.dp)
            ) {
                Text(
                    text = "SEDANG MENDAKI",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textMuted,
                    letterSpacing = 1.2.sp
                )
                Spacer(modifier = Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = formatBasecampNumber(activePax),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 25.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "pendaki",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${formatBasecampNumber(activeGroups)} rombongan aktif",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.skyAccent
                )
            }

            Box(
                modifier = Modifier
                    .width(0.75.dp)
                    .fillMaxHeight(0.84f)
                    .background(palette.hairline)
            )

            val rightInteraction = remember { MutableInteractionSource() }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(
                        interactionSource = rightInteraction,
                        indication = LocalIndication.current,
                        onClick = onQuotaClick
                    )
                    .padding(start = 14.dp, top = 4.dp, bottom = 4.dp)
            ) {
                Text(
                    text = "KUOTA AKHIR PEKAN",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textMuted,
                    letterSpacing = 1.2.sp
                )
                Spacer(modifier = Modifier.height(5.dp))
                if (weekendScheduleCount > 0) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = formatBasecampNumber(weekendRemaining),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 25.sp,
                            lineHeight = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (weekendRatio >= 0.85f) colors.warningText else colors.emeraldText
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "sisa",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${formatBasecampNumber(weekendOccupied)}/${formatBasecampNumber(weekendCapacity)} (${formatBasecampOccupancyPercent(weekendRatio)})",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.5.sp,
                        color = colors.textMuted
                    )
                } else {
                    Text(
                        text = "Belum buka",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ketuk buat jadwal",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.emeraldText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)
    }
}

@Composable
private fun BasecampPeriodSegmentedControl(
    selected: AdminPeriod,
    onSelect: (AdminPeriod) -> Unit,
    colors: GoSummitColors,
    palette: BasecampAtelierPalette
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
                    label = "period_bg_${period.name}"
                )
                val tabFg by animateColorAsState(
                    targetValue = if (isSelected) colors.textPrimary else colors.textMuted,
                    animationSpec = tween(durationMillis = 180),
                    label = "period_fg_${period.name}"
                )
                val interaction = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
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
private fun BasecampStatusColumn(
    label: String,
    value: Int,
    valueColor: Color,
    colors: GoSummitColors,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = formatBasecampNumber(value),
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 10.5.sp,
            color = colors.textMuted,
            maxLines = 1
        )
    }
}

@Composable
private fun VerticalHairline(color: Color) {
    Box(
        modifier = Modifier
            .width(0.75.dp)
            .fillMaxHeight(0.70f)
            .background(color)
    )
}

@Composable
private fun BasecampAtelierNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    rightMeta: String?,
    rightMetaColor: Color,
    colors: GoSummitColors,
    palette: BasecampAtelierPalette,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = palette.tonalSurface,
            border = BorderStroke(0.75.dp, palette.hairline),
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp)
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

        if (!rightMeta.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = rightMeta,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = rightMetaColor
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

@Composable
private fun BasecampBottomScanDock(
    colors: GoSummitColors,
    palette: BasecampAtelierPalette,
    onScanClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scanInteraction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to palette.dockScrimTop,
                        0.32f to palette.dockScrimBottom.copy(alpha = 0.88f),
                        1.00f to palette.dockScrimBottom
                    )
                )
            )
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (colors.isDark) 14.dp else 10.dp,
                    shape = RoundedCornerShape(18.dp),
                    ambientColor = Color(0xFF047857).copy(alpha = 0.45f),
                    spotColor = Color(0xFF047857).copy(alpha = 0.45f)
                )
                .pressScale(interactionSource = scanInteraction)
                .clip(RoundedCornerShape(18.dp))
                .clickable(
                    interactionSource = scanInteraction,
                    indication = LocalIndication.current,
                    onClick = onScanClick
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF065F46), Color(0xFF059669))
                        )
                    )
                    .border(
                        width = 0.75.dp,
                        color = Color.White.copy(alpha = 0.20f),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 13.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(Color.White.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Scan QR Verifikasi Tiket",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Check-in naik & Check-out turun posko",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.sp,
                            color = Color(0xFFD1FAE5),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Buka Scanner QR",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
