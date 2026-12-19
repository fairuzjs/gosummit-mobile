package com.example.gosummit.feature.admin.ui

import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.core.common.GoSummitConfirmButton
import com.example.gosummit.core.common.GoSummitDialogIconBadge
import com.example.gosummit.core.common.GoSummitModalVisibility
import com.example.gosummit.core.common.GoSummitDismissButton
import com.example.gosummit.core.common.GoSummitConfirmationDialog
import com.example.gosummit.core.common.LocalGoSummitNotifications
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gosummit.domain.model.*
import com.example.gosummit.feature.admin.viewmodel.AdminDashboardViewModel
import com.example.gosummit.ui.theme.*
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

private val DashboardLocale = Locale.forLanguageTag("id-ID")
private fun number(value: Number) = NumberFormat.getIntegerInstance(DashboardLocale).format(value)
private fun rupiah(value: Double) = NumberFormat.getCurrencyInstance(DashboardLocale).apply { maximumFractionDigits = 0 }.format(value)
private val HeroMuted = Color(0xFFDCE9F9)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    onNavigateBackToUserMode: () -> Unit,
    onNavigateToMountains: () -> Unit,
    onNavigateToSchedules: () -> Unit,
    onNavigateToBookings: (AdminPeriod) -> Unit,
    onNavigateToAddMountain: () -> Unit,
    onNavigateToAddSchedule: () -> Unit,
    onNavigateToWeekend: (LocalDate, String?) -> Unit,
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToUsers: () -> Unit = {},
    onNavigateToQrScanner: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: AdminDashboardViewModel = viewModel()
) {
    val colors = GoSummitThemeColors.current
    val state by viewModel.uiState.collectAsState()
    val snackbar = LocalGoSummitNotifications.current
    var menuOpen by remember { mutableStateOf(false) }
    var utilitiesOpen by rememberSaveable { mutableStateOf(false) }
    var seedDialog by rememberSaveable { mutableStateOf(false) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) { viewModel.updateDate(); delay(30_000) }
        }
    }
    LaunchedEffect(state.errorMessage, state.successMessage) {
        (state.errorMessage ?: state.successMessage)?.let {
            snackbar.showSnackbar(it, status = if (state.errorMessage != null) NotificationStatus.Error else NotificationStatus.Success)
            viewModel.clearFeedback()
        }
    }
    Scaffold(
        modifier = modifier.fillMaxSize(), containerColor = colors.bg,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        IconBadge(Icons.Default.Terrain, colors.skyAccent)
                        Column {
                            Text("GoSummit", fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 22.sp, color = colors.headerContent)
                            Text("Panel admin", fontSize = 12.sp, lineHeight = 16.sp, color = colors.headerSubtitle)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::loadDashboardData, enabled = !state.isLoading) {
                        if (state.isLoading) CircularProgressIndicator(Modifier.size(20.dp), color = colors.skyAccent, strokeWidth = 2.dp)
                        else Icon(Icons.Default.Refresh, "Muat ulang", tint = colors.headerContent)
                    }
                    Box {
                        IconButton(onClick = { menuOpen = true }) { Icon(Icons.Default.MoreVert, "Menu admin", tint = colors.headerContent) }
                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false },
                            containerColor = colors.surface
                        ) {
                            DropdownMenuItem(text = { Text("Mode pendaki", color = colors.textPrimary) }, onClick = { menuOpen = false; onNavigateBackToUserMode() })
                            DropdownMenuItem(text = { Text("Tambah gunung", color = colors.textPrimary) }, onClick = { menuOpen = false; onNavigateToAddMountain() })
                            DropdownMenuItem(text = { Text("Tambah jadwal", color = colors.textPrimary) }, onClick = { menuOpen = false; onNavigateToAddSchedule() })
                        }
                    }
                }, colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.headerBg)
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Ringkasan operasional", fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                Text("Periode berdasarkan tanggal booking dibuat", fontSize = 12.sp, lineHeight = 16.sp, color = colors.textSecondary)
            }
            AdminPeriodChips(state.selectedPeriod, viewModel::selectPeriod)
            BookingHero(state.overview, state.selectedPeriod, state.bookingsLoaded) { onNavigateToBookings(state.selectedPeriod) }
            state.bookingsError?.let { LoadIssue("Ringkasan booking belum diperbarui. $it", viewModel::loadDashboardData) }
            Text("Nilai terkonfirmasi tidak termasuk booking selesai.", fontSize = 12.sp, lineHeight = 16.sp, color = colors.textSecondary)
            SectionLabel("Kelola operasional")
            val mountainSubtitle = if (state.mountainsLoaded) "${number(state.mountains.size)} total" else if (state.mountainsLoading) "Memuat data..." else "Data belum tersedia"
            AdaptivePair(
                first = { MenuTile("Gunung", mountainSubtitle, Icons.Default.Terrain, colors.skyAccent,
                    onNavigateToMountains, activeLabel = if (state.mountainsLoaded) "${number(state.mountains.count { it.status == "active" })} aktif" else null) },
                second = { MenuTile("Jadwal & kuota", "Kalender & kapasitas", Icons.Default.CalendarMonth, colors.emeraldText, onNavigateToSchedules) }
            )
            AdaptivePair(
                first = { MenuTile("Scan QR / Check-in", "Verifikasi naik & turun", Icons.Default.QrCodeScanner, colors.emeraldText, onNavigateToQrScanner) },
                second = { MenuTile("Notifikasi", "Siaran & otomatisasi", Icons.Default.NotificationsNone, colors.skyAccent, onNavigateToNotifications) }
            )
            MenuTile(
                title = "Akun Pengguna",
                subtitle = "Pantau akun, riwayat booking, ban & hapus aman",
                icon = Icons.Default.ManageAccounts,
                tint = colors.skyAccent,
                onClick = onNavigateToUsers
            )
            SectionLabel("Akhir pekan ini")
            val weekend = state.weekend
            Text("${weekend.dateLabel} · Tanggal pendakian", color = colors.textSecondary, fontSize = 12.sp, lineHeight = 16.sp)
            if (state.mountainsLoaded && state.schedulesLoaded) {
                WeekendCard(weekend, onNavigateToAddSchedule, onNavigateToWeekend)
            } else {
                DashboardSurface { Text(if (state.mountainsLoading || state.schedulesLoading) "Memuat kapasitas akhir pekan..." else "Kapasitas belum tersedia.", Modifier.padding(20.dp), color = colors.textSecondary) }
            }
            (state.mountainsError ?: state.schedulesError)?.let { LoadIssue("Kapasitas belum lengkap atau belum diperbarui. $it", viewModel::loadDashboardData) }
            HorizontalDivider(color = colors.border)
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { utilitiesOpen = !utilitiesOpen },
                verticalAlignment = Alignment.CenterVertically) {
                Text("Utilitas admin", Modifier.weight(1f), fontWeight = FontWeight.SemiBold, color = colors.textSecondary)
                Icon(if (utilitiesOpen) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    if (utilitiesOpen) "Tutup utilitas" else "Buka utilitas", tint = colors.textSecondary)
            }
            if (utilitiesOpen) {
                OutlinedButton(
                    onClick = { seedDialog = true },
                    enabled = !state.isSeeding,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.skyAccent),
                    border = BorderStroke(1.dp, colors.border)
                ) {
                    Text(if (state.isSeeding) "Mengisi data awal..." else "Isi data awal (Seed)")
                }
            }
        }
    }
    GoSummitModalVisibility(seedDialog) {
        GoSummitConfirmationDialog(
            onDismissRequest = { seedDialog = false },
            containerColor = colors.surface,
            icon = {
                GoSummitDialogIconBadge(
                    imageVector = Icons.Default.CloudUpload,
                    tint = colors.skyAccent,
                    containerColor = colors.infoBg,
                    borderColor = colors.infoBorder
                )
            },
            title = { Text("Isi data awal?", color = colors.textPrimary) },
            text = { Text("Menambahkan data contoh Sumbing, Rinjani, dan dua jadwal. Data dengan ID yang sama akan ditimpa. Lanjutkan hanya jika data contoh ini diperlukan.", color = colors.textSecondary) },
            confirmButton = { GoSummitConfirmButton(onClick = { seedDialog = false; viewModel.seedData() }) { Text("Isi data awal") } },
            dismissButton = { GoSummitDismissButton(onClick = { seedDialog = false }) { Text("Batal") } }
        )
    }
}

@Composable
fun AdminPeriodChips(selected: AdminPeriod, onSelect: (AdminPeriod) -> Unit, modifier: Modifier = Modifier) {
    val colors = GoSummitThemeColors.current
    Row(modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        AdminPeriod.entries.forEach { period ->
            val isSelected = period == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(period) },
                label = { Text(period.label) },
                shape = CircleShape,
                modifier = Modifier.heightIn(min = 48.dp),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = colors.surface,
                    selectedContainerColor = colors.primarySolid,
                    selectedLabelColor = Color.White,
                    labelColor = colors.textSecondary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = colors.border,
                    selectedBorderColor = colors.primarySolid
                )
            )
        }
    }
}

@Composable
private fun SectionLabel(label: String) {
    val colors = GoSummitThemeColors.current
    Text(label, fontSize = 18.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
}

@Composable
private fun DashboardSurface(content: @Composable ColumnScope.() -> Unit) {
    val colors = GoSummitThemeColors.current
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = colors.surface, border = BorderStroke(1.dp, colors.border)) {
        Column(content = content)
    }
}

@Composable
private fun IconBadge(icon: ImageVector, tint: Color) {
    val colors = GoSummitThemeColors.current
    Box(Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(tint.copy(alpha = if (colors.isDark) .16f else .10f)), contentAlignment = Alignment.Center) {
        Icon(icon, null, Modifier.size(22.dp), tint = tint)
    }
}

@Composable
private fun AdaptivePair(first: @Composable () -> Unit, second: @Composable () -> Unit) {
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth < 310.dp || fontScale > 1.25f) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { first(); second() }
        } else {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f).fillMaxHeight(), propagateMinConstraints = true) { first() }
                Box(Modifier.weight(1f).fillMaxHeight(), propagateMinConstraints = true) { second() }
            }
        }
    }
}

@Composable
private fun MenuTile(title: String, subtitle: String, icon: ImageVector, tint: Color, onClick: () -> Unit, activeLabel: String? = null) {
    val colors = GoSummitThemeColors.current
    Surface(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 116.dp),
        shape = RoundedCornerShape(16.dp), color = colors.surface, border = BorderStroke(1.dp, colors.border)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconBadge(icon, tint); Spacer(Modifier.weight(1f))
                Icon(Icons.Default.ChevronRight, null, Modifier.size(18.dp), tint = colors.textSecondary)
            }
            Text(title, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
            if (activeLabel == null) Text(subtitle, fontSize = 12.sp, lineHeight = 16.sp, color = colors.textSecondary)
            else Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(subtitle, fontSize = 12.sp, lineHeight = 16.sp, color = colors.textSecondary)
                    Box(Modifier.size(6.dp).background(colors.emerald, CircleShape))
                    Text(activeLabel, fontSize = 12.sp, lineHeight = 16.sp, color = colors.emeraldText)
                }
            }
        }
    }
}

@Composable
private fun BookingHero(data: BookingOverview, period: AdminPeriod, loaded: Boolean, onClick: () -> Unit) {
    val fontScale = LocalDensity.current.fontScale
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
        .background(Brush.linearGradient(listOf(MountainBlueDark, MountainBluePrimary))).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("BOOKING · ${period.label.uppercase(DashboardLocale)}", color = HeroMuted, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold)
        val amount = if (loaded) rupiah(data.confirmedValue) else "—"
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth < 320.dp || fontScale > 1.15f || amount.length > 13) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    HeroMetric("Total booking", if (loaded) number(data.total) else "—")
                    HeroMetric("Nilai terkonfirmasi", amount)
                }
            } else Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(.85f)) { HeroMetric("Total booking", if (loaded) number(data.total) else "—") }
                Box(Modifier.weight(1.15f)) { HeroMetric("Nilai terkonfirmasi", amount) }
            }
        }
        val statuses = listOf("Menunggu" to data.pending, "Terkonfirmasi" to data.confirmed, "Selesai" to data.completed)
        Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = .09f)) {
            if (fontScale > 1.25f) Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                statuses.forEach { (label, value) -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, color = HeroMuted, fontSize = 13.sp, lineHeight = 17.sp)
                    Text(if (loaded) number(value) else "—", color = Color.White, fontWeight = FontWeight.Bold)
                } }
            } else Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                statuses.forEach { (label, value) -> Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (loaded) number(value) else "—", color = if (label == "Menunggu" && value > 0) Color(0xFFFDE68A) else Color.White,
                        fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 22.sp)
                    Text(label, color = HeroMuted, fontSize = 11.sp, lineHeight = 15.sp)
                } }
            }
        }
        Text(if (loaded) "${number(data.cancelled)} dibatalkan · ${number(data.expired)} kedaluwarsa" +
            (if (data.other > 0) " · ${number(data.other)} lainnya" else "") else "Memuat ringkasan booking...", color = HeroMuted, fontSize = 12.sp, lineHeight = 16.sp)
        if (loaded && data.total == 0) Text("Belum ada booking pada periode ini.", color = Color.White, fontSize = 13.sp, lineHeight = 17.sp)
        HorizontalDivider(color = Color.White.copy(alpha = .18f))
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(onClick = onClick), verticalAlignment = Alignment.CenterVertically) {
            Text("Kelola booking", Modifier.weight(1f), color = Color.White, fontWeight = FontWeight.SemiBold)
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color.White)
        }
    }
}

@Composable
private fun HeroMetric(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = HeroMuted, fontSize = 12.sp, lineHeight = 16.sp)
        Text(value, color = Color.White, fontSize = 26.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun LoadIssue(message: String, retry: () -> Unit) {
    val colors = GoSummitThemeColors.current
    DashboardSurface {
        Column(Modifier.padding(14.dp)) {
            Text(message, color = colors.dangerText, fontSize = 13.sp, lineHeight = 17.sp)
            TextButton(onClick = retry, colors = ButtonDefaults.textButtonColors(contentColor = colors.skyAccent)) { Text("Coba lagi") }
        }
    }
}

@Composable
private fun WeekendCard(data: WeekendOverview, addSchedule: () -> Unit, navigate: (LocalDate, String?) -> Unit) {
    val colors = GoSummitThemeColors.current
    val percent = NumberFormat.getPercentInstance(DashboardLocale).apply { maximumFractionDigits = 1 }
    val tint = if (data.ratio >= 1f) colors.dangerText else if (data.ratio >= .8f) colors.warningText else colors.skyAccent
    DashboardSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (data.scheduleCount == 0) {
                Text("Belum ada jadwal terbuka akhir pekan ini.", color = colors.textPrimary)
                TextButton(onClick = addSchedule, colors = ButtonDefaults.textButtonColors(contentColor = colors.skyAccent)) { Text("Buat jadwal") }
            } else {
                Text("${number(data.remaining)} tempat tersisa", fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                Text(if (data.capacity > 0) "${percent.format(data.ratio)} terisi" else "Tidak ada kapasitas", color = tint, fontWeight = FontWeight.SemiBold)
                if (data.capacity > 0) LinearProgressIndicator(progress = { data.ratio.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), color = tint, trackColor = colors.border,
                    drawStopIndicator = {})
                Text("${number(data.occupied)} / ${number(data.capacity)} tempat · Reservasi + terkonfirmasi", fontSize = 12.sp, lineHeight = 16.sp, color = colors.textSecondary)
                Text("GUNUNG TERPADAT", fontSize = 11.sp, lineHeight = 15.sp, fontWeight = FontWeight.Bold, color = colors.textSecondary)
                data.busiest.forEach { mountain ->
                    Column(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { navigate(data.start, mountain.mountainId) }.padding(vertical = 8.dp)) {
                        Text(mountain.name, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                        Text("${percent.format(mountain.ratio)} terisi · Sisa ${number(mountain.remaining)}", fontSize = 12.sp, lineHeight = 16.sp,
                            color = if (mountain.ratio >= .8f) colors.warningText else colors.textSecondary)
                    }
                    HorizontalDivider(color = colors.border.copy(alpha = .5f))
                }
                TextButton(onClick = { navigate(data.start, null) }, colors = ButtonDefaults.textButtonColors(contentColor = colors.skyAccent)) { Text("Lihat jadwal akhir pekan") }
            }
            if (data.closedCount > 0) Text("${data.closedCount} jadwal ditutup, tidak masuk kapasitas di atas.", color = colors.warningText, fontSize = 12.sp, lineHeight = 16.sp)
            if (data.invalidDateCount > 0) Text("${data.invalidDateCount} tanggal jadwal tidak dapat dibaca; ringkasan mungkin belum lengkap.", color = colors.dangerText, fontSize = 12.sp, lineHeight = 16.sp)
            if (data.inconsistentCount > 0) Text("${data.inconsistentCount} jadwal memiliki kapasitas atau keterisian tidak valid. Periksa kuota jadwal.", color = colors.dangerText, fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
}
