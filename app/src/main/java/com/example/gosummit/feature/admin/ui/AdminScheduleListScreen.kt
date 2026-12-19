package com.example.gosummit.feature.admin.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gosummit.core.common.GoSummitConfirmButton
import com.example.gosummit.core.common.GoSummitConfirmationDialog
import com.example.gosummit.core.common.GoSummitDialogIconBadge
import com.example.gosummit.core.common.GoSummitDismissButton
import com.example.gosummit.core.common.GoSummitModalItem
import com.example.gosummit.core.common.LocalGoSummitNotifications
import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.core.common.pressScale
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.Schedule
import com.example.gosummit.domain.model.parseAdminScheduleDate
import com.example.gosummit.feature.admin.viewmodel.AdminScheduleUiState
import com.example.gosummit.feature.admin.viewmodel.AdminScheduleViewModel
import com.example.gosummit.feature.admin.viewmodel.ScheduleDateFilter
import com.example.gosummit.ui.theme.GoSummitColors
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ScheduleLocale = Locale.forLanguageTag("id-ID")

private data class ScheduleAtelierPalette(
    val tonalCard: Color,
    val trackBg: Color,
    val hairline: Color,
    val modalContainer: Color
)

private fun scheduleAtelierPalette(colors: GoSummitColors): ScheduleAtelierPalette {
    return if (colors.isDark) {
        ScheduleAtelierPalette(
            tonalCard = Color(0xFF121C30),
            trackBg = Color(0xFF0A1120),
            hairline = colors.border.copy(alpha = 0.55f),
            modalContainer = Color(0xFF0E1729)
        )
    } else {
        ScheduleAtelierPalette(
            tonalCard = Color(0xFFFFFFFF),
            trackBg = Color(0xFFE7EEF8),
            hairline = colors.border.copy(alpha = 0.78f),
            modalContainer = Color(0xFFFFFFFF)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScheduleListScreen(
    initialMountainId: String? = null,
    initialWeekendStart: String? = null,
    onNavigateBack: () -> Unit,
    onNavigateToAddSchedule: (String?) -> Unit,
    onNavigateToEditSchedule: (String, String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AdminScheduleViewModel = viewModel()
) {
    val colors = GoSummitThemeColors.current
    val palette = remember(colors.isDark, colors.border) { scheduleAtelierPalette(colors) }
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = LocalGoSummitNotifications.current
    var showDatePicker by remember { mutableStateOf(false) }
    var deleteReasonInput by remember { mutableStateOf("") }

    LaunchedEffect(initialMountainId, initialWeekendStart) {
        viewModel.setInitialFilters(initialMountainId, initialWeekendStart)
    }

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
                                text = "Kelola Jadwal & Kuota",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = colors.headerContent,
                                fontSize = 17.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${uiState.filteredSchedules.size} dari ${uiState.schedules.size} jadwal terdaftar",
                                fontFamily = JetBrainsMonoFontFamily,
                                color = colors.textMuted,
                                fontSize = 10.5.sp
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
                        if (uiState.canDeleteSchedules && uiState.schedules.isNotEmpty()) {
                            TextButton(
                                onClick = { viewModel.toggleSelectionMode() },
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = if (uiState.isSelectionMode) colors.dangerText else colors.emeraldText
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
                        IconButton(
                            onClick = { viewModel.loadData() },
                            enabled = !uiState.isLoading
                        ) {
                            Surface(
                                modifier = Modifier.size(36.dp),
                                shape = CircleShape,
                                color = palette.tonalCard,
                                border = BorderStroke(0.75.dp, palette.hairline)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (uiState.isLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = colors.emeraldText,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "Muat ulang",
                                            tint = colors.headerContent,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.bg)
                )
                HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)
            }
        },
        bottomBar = {
            if (uiState.canDeleteSchedules && uiState.isSelectionMode) {
                AdminSelectiveBottomBar(
                    visible = true,
                    selectedCount = uiState.selectedScheduleIds.size,
                    itemLabel = "jadwal kuota",
                    isDeleting = uiState.isDeleting,
                    onClearSelection = viewModel::clearSelection,
                    onDeleteSelected = {
                        deleteReasonInput = "Penghapusan kuota jadwal terpilih oleh admin"
                        viewModel.confirmDeleteSelectedSchedules()
                    }
                )
            }
        },
        containerColor = colors.bg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 14.dp,
                    bottom = if (uiState.isSelectionMode) 104.dp else 108.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Weekend Filter Active Pill (if navigated from Weekend Capacity)
                if (uiState.weekendStart != null) {
                    item {
                        WeekendFilterBanner(
                            weekendStart = uiState.weekendStart!!,
                            palette = palette,
                            onClearWeekend = viewModel::clearWeekend
                        )
                    }
                }

                // 2. Open Editorial Summary Ledger (calm & architectural, replaces loud green box)
                item {
                    ScheduleAtelierStatsStrip(uiState = uiState, palette = palette)
                }

                // 3. Slim Atelier Search Bar
                item {
                    ScheduleSearchPill(
                        query = uiState.searchQuery,
                        palette = palette,
                        onQueryChanged = viewModel::onSearchQueryChanged
                    )
                }

                // 4. Mountain Filter Tabs — only rendered when managing multiple mountains
                if (uiState.mountains.size > 1) {
                    item {
                        ScheduleMountainFilterTabs(
                            mountains = uiState.mountains,
                            selectedMountainId = uiState.selectedMountainId,
                            palette = palette,
                            onSelectMountain = viewModel::onMountainFilterChanged
                        )
                    }
                }

                // 4b. Date Filter Tabs (LazyRow preserves exact indices 0..4 for UI tests)
                item {
                    ScheduleDateFilterTabs(
                        selectedDateFilter = uiState.selectedDateFilter,
                        selectedSpecificDate = uiState.selectedSpecificDate,
                        palette = palette,
                        onSelectDateFilter = { filter ->
                            if (filter == ScheduleDateFilter.SPECIFIC_DATE) {
                                showDatePicker = true
                            } else {
                                viewModel.onDateFilterChanged(filter)
                            }
                        },
                        onClearDateFilter = viewModel::clearDateFilter
                    )
                }

                // 5. Status Filter Tabs
                item {
                    ScheduleStatusFilterTabs(
                        selectedStatus = uiState.selectedStatus,
                        totalCount = uiState.totalCount,
                        openCount = uiState.openCount,
                        fullCount = uiState.fullCount,
                        closedCount = uiState.closedCount,
                        palette = palette,
                        onSelectStatus = viewModel::onStatusFilterChanged
                    )
                }

                item {
                    HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)
                }

                // 6. Loading, Empty State, or Schedule Cards
                if (uiState.isLoading && uiState.schedules.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = colors.emerald)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Memuat data jadwal...",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                } else if (uiState.filteredSchedules.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = palette.tonalCard,
                            border = BorderStroke(0.75.dp, palette.hairline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp, horizontal = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(colors.emeraldBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EventBusy,
                                        contentDescription = null,
                                        tint = colors.emeraldText,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Tidak Ada Jadwal Ditemukan",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = if (uiState.searchQuery.isNotBlank() ||
                                        uiState.selectedMountainId != "Semua" ||
                                        uiState.selectedStatus != "Semua" ||
                                        uiState.selectedDateFilter != ScheduleDateFilter.ALL
                                    ) {
                                        "Sesuaikan kata kunci atau filter tanggal dan status di atas."
                                    } else {
                                        "Belum ada kuota jadwal pendakian. Ketuk tombol di bawah untuk membuka jadwal."
                                    },
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                } else {
                    items(uiState.filteredSchedules, key = { it.id }) { schedule ->
                        val mountain = uiState.mountains.find { it.id == schedule.mountainId }
                        AdminScheduleCardElevated(
                            schedule = schedule,
                            mountainName = mountain?.name ?: "Gunung ${schedule.mountainId}",
                            palette = palette,
                            canDelete = uiState.canDeleteSchedules,
                            isSelectionMode = uiState.canDeleteSchedules && uiState.isSelectionMode,
                            isSelected = schedule.id in uiState.selectedScheduleIds,
                            onToggleSelect = { viewModel.toggleScheduleSelection(schedule.id) },
                            onEditClick = { onNavigateToEditSchedule(schedule.id, schedule.mountainId) },
                            onDeleteClick = {
                                deleteReasonInput = "Dihapus oleh administrator"
                                viewModel.confirmDeleteSchedule(schedule)
                            }
                        )
                    }
                }
            }

            // Floating Bottom Dock: Buka Jadwal Baru (eliminates FAB collision with bottom card Edit icon)
            if (!uiState.isSelectionMode) {
                ScheduleBottomAddDock(
                    colors = colors,
                    onAddClick = {
                        val mId = if (uiState.selectedMountainId != "Semua") {
                            uiState.selectedMountainId
                        } else {
                            uiState.mountains.singleOrNull()?.id
                        }
                        onNavigateToAddSchedule(mId)
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.selectedSpecificDate
                ?.atStartOfDay(ZoneOffset.UTC)
                ?.toInstant()
                ?.toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val pickedMillis = datePickerState.selectedDateMillis
                        if (pickedMillis != null) {
                            val pickedDate = Instant.ofEpochMilli(pickedMillis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            viewModel.onDateFilterChanged(ScheduleDateFilter.SPECIFIC_DATE, pickedDate)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(
                        text = "Terapkan",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = colors.emeraldText
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(
                        text = "Batal",
                        fontFamily = PlusJakartaSansFontFamily,
                        color = colors.textSecondary
                    )
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Confirmation Dialog for Selective Schedule Quota Deletion (100% Solid Opaque)
    GoSummitModalItem(uiState.schedulesPendingDelete) { targets ->
        val isSingle = targets.size == 1
        val firstSched = targets.first()
        val mountain = uiState.mountains.find { it.id == firstSched.mountainId }
        val mountainName = mountain?.name ?: "Gunung ${firstSched.mountainId}"
        val impact = uiState.scheduleDeleteImpact
        val isBlocked = impact?.isBlocked == true
        val canConfirm = !uiState.isDeleting && !uiState.isInspectingDelete && !isBlocked

        GoSummitConfirmationDialog(
            onDismissRequest = { if (!uiState.isDeleting) viewModel.dismissDeleteDialog() },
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
                    text = if (isSingle) "Hapus Jadwal & Kuota?" else "Hapus ${targets.size} Kuota Terpilih?",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val dateLabel = formatScheduleDates(firstSched.startDate, firstSched.endDate)
                    Text(
                        text = if (isSingle) {
                            "Jadwal pendakian untuk $mountainName pada tanggal $dateLabel akan dihapus dan dicatat di audit log."
                        } else {
                            "Hanya ${targets.size} kuota jadwal gunung yang Anda pilih akan dihapus dan dicatat di audit log."
                        },
                        fontFamily = PlusJakartaSansFontFamily,
                        color = colors.textSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                    if (uiState.isInspectingDelete) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = colors.emerald)
                            Text(
                                text = "Memeriksa keterisian kuota & booking aktif...",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 12.sp,
                                color = colors.textSecondary
                            )
                        }
                    } else if (impact != null) {
                        val lines = buildList {
                            if (impact.isBlocked) {
                                add("${impact.totalReservedAndConfirmedQuota} kuota masih terisi / ${impact.activeBookingsCount} booking aktif terhubung")
                                add("Penghapusan diblokir agar tidak merusak transaksi pendaki aktif.")
                            } else {
                                add("Kuota terisi: 0 · Aman untuk dihapus")
                                if (impact.historicalBookingsCount > 0) {
                                    add("${impact.historicalBookingsCount} riwayat booking selesai/batal tetap aman di arsip")
                                }
                            }
                        }
                        AdminImpactBox(
                            icon = if (isBlocked) Icons.Default.WarningAmber else Icons.Default.Info,
                            title = if (isBlocked) "Kuota Sedang Digunakan" else "Pemeriksaan Kuota",
                            lines = lines,
                            isBlockedOrDanger = isBlocked,
                            isWarning = !isBlocked
                        )
                    }
                    if (!isBlocked) {
                        AdminReasonTextField(
                            value = deleteReasonInput,
                            onValueChange = { deleteReasonInput = it },
                            label = "Alasan Penghapusan",
                            placeholder = "Contoh: Jadwal salah tanggal / kuota dibatalkan"
                        )
                    }
                }
            },
            confirmButton = {
                GoSummitConfirmButton(
                    onClick = { viewModel.executeDeleteSchedule(deleteReasonInput) },
                    enabled = canConfirm,
                    destructive = true
                ) {
                    if (uiState.isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = colors.dangerText
                        )
                    } else {
                        Text(
                            text = if (isBlocked) "Tidak Dapat Dihapus" else "Ya, Hapus Jadwal",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            dismissButton = {
                GoSummitDismissButton(
                    onClick = { viewModel.dismissDeleteDialog() },
                    enabled = !uiState.isDeleting
                ) {
                    Text(
                        text = if (isBlocked) "Tutup" else "Batal",
                        fontFamily = PlusJakartaSansFontFamily
                    )
                }
            }
        )
    }
}

@Composable
private fun WeekendFilterBanner(
    weekendStart: LocalDate,
    palette: ScheduleAtelierPalette,
    onClearWeekend: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val formatter = remember { DateTimeFormatter.ofPattern("d MMM yyyy", ScheduleLocale) }
    val dateLabel = "${weekendStart.format(formatter)} – ${weekendStart.plusDays(1).format(formatter)}"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.infoBg,
        border = BorderStroke(0.75.dp, colors.infoBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = colors.skyAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Filter Akhir Pekan Aktif",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = colors.skyAccent,
                        fontSize = 12.sp
                    )
                    Text(
                        text = dateLabel,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = colors.textSecondary,
                        fontSize = 10.5.sp
                    )
                }
            }

            TextButton(
                onClick = onClearWeekend,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "Reset",
                    fontFamily = PlusJakartaSansFontFamily,
                    color = colors.dangerText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp
                )
            }
        }
    }
}

/**
 * Calm Open Atelier Telemetry Strip (replaces heavy emerald gradient stats banner).
 */
@Composable
private fun ScheduleAtelierStatsStrip(
    uiState: AdminScheduleUiState,
    palette: ScheduleAtelierPalette
) {
    val colors = GoSummitThemeColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = palette.tonalCard,
        border = BorderStroke(0.75.dp, palette.hairline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ScheduleStatColumn(
                value = uiState.totalCount,
                label = "Total",
                valueColor = colors.textPrimary,
                dotColor = null,
                modifier = Modifier.weight(1f)
            )
            ScheduleVerticalHairline(palette.hairline)
            ScheduleStatColumn(
                value = uiState.openCount,
                label = "Buka",
                valueColor = if (uiState.openCount > 0) colors.emeraldText else colors.textSecondary,
                dotColor = colors.emerald,
                modifier = Modifier.weight(1f)
            )
            ScheduleVerticalHairline(palette.hairline)
            ScheduleStatColumn(
                value = uiState.fullCount,
                label = "Penuh",
                valueColor = if (uiState.fullCount > 0) colors.warningText else colors.textSecondary,
                dotColor = colors.warningText,
                modifier = Modifier.weight(1f)
            )
            ScheduleVerticalHairline(palette.hairline)
            ScheduleStatColumn(
                value = uiState.closedCount,
                label = "Tutup",
                valueColor = if (uiState.closedCount > 0) colors.dangerText else colors.textSecondary,
                dotColor = colors.dangerText,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ScheduleStatColumn(
    value: Int,
    label: String,
    valueColor: Color,
    dotColor: Color?,
    modifier: Modifier = Modifier
) {
    val colors = GoSummitThemeColors.current
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "$value",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
            Text(
                text = label,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 10.5.sp,
                color = colors.textMuted
            )
        }
    }
}

@Composable
private fun ScheduleVerticalHairline(color: Color) {
    Box(
        modifier = Modifier
            .width(0.75.dp)
            .fillMaxHeight(0.68f)
            .background(color)
    )
}

@Composable
private fun ScheduleSearchPill(
    query: String,
    palette: ScheduleAtelierPalette,
    onQueryChanged: (String) -> Unit
) {
    val colors = GoSummitThemeColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        shape = RoundedCornerShape(14.dp),
        color = palette.tonalCard,
        border = BorderStroke(0.75.dp, palette.hairline)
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
                value = query,
                onValueChange = onQueryChanged,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary
                ),
                cursorBrush = SolidColor(colors.emerald),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Cari tanggal, bulan, atau nama gunung...",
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
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChanged("") },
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

@Composable
private fun ScheduleMountainFilterTabs(
    mountains: List<Mountain>,
    selectedMountainId: String,
    palette: ScheduleAtelierPalette,
    onSelectMountain: (String) -> Unit
) {
    val colors = GoSummitThemeColors.current
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            val isSelected = selectedMountainId == "Semua"
            ScheduleCapsuleChip(
                label = "Semua Gunung",
                selected = isSelected,
                selectedBg = colors.emeraldBg,
                selectedBorder = colors.emeraldBorder,
                selectedFg = colors.emeraldText,
                palette = palette,
                onClick = { onSelectMountain("Semua") }
            )
        }
        items(mountains, key = { it.id }) { mountain ->
            val isSelected = selectedMountainId == mountain.id
            ScheduleCapsuleChip(
                label = mountain.name,
                selected = isSelected,
                selectedBg = colors.emeraldBg,
                selectedBorder = colors.emeraldBorder,
                selectedFg = colors.emeraldText,
                palette = palette,
                onClick = { onSelectMountain(mountain.id) }
            )
        }
    }
}

@Composable
private fun ScheduleDateFilterTabs(
    selectedDateFilter: ScheduleDateFilter,
    selectedSpecificDate: LocalDate?,
    palette: ScheduleAtelierPalette,
    onSelectDateFilter: (ScheduleDateFilter) -> Unit,
    onClearDateFilter: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val specificFormatter = remember { DateTimeFormatter.ofPattern("d MMM yyyy", ScheduleLocale) }
    val hasActiveFilter = selectedDateFilter != ScheduleDateFilter.ALL || selectedSpecificDate != null

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(ScheduleDateFilter.entries, key = { it.name }) { filter ->
            val isSelected = selectedDateFilter == filter
            val label = if (filter == ScheduleDateFilter.SPECIFIC_DATE && selectedSpecificDate != null) {
                selectedSpecificDate.format(specificFormatter)
            } else {
                filter.label
            }
            val interaction = remember { MutableInteractionSource() }

            Surface(
                shape = CircleShape,
                color = if (isSelected) colors.infoBg else Color.Transparent,
                border = BorderStroke(0.75.dp, if (isSelected) colors.infoBorder else palette.hairline),
                modifier = Modifier
                    .pressScale(interactionSource = interaction)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = interaction,
                        indication = LocalIndication.current
                    ) { onSelectDateFilter(filter) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (filter == ScheduleDateFilter.SPECIFIC_DATE) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = if (isSelected) colors.skyAccent else colors.textMuted,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Text(
                        text = label,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) colors.skyAccent else colors.textSecondary,
                        fontSize = 11.5.sp
                    )
                }
            }
        }

        if (hasActiveFilter) {
            item {
                Surface(
                    shape = CircleShape,
                    color = colors.dangerBg,
                    border = BorderStroke(0.75.dp, colors.dangerBorder),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onClearDateFilter() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Reset tanggal",
                            tint = colors.dangerText,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Reset",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.dangerText,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduleStatusFilterTabs(
    selectedStatus: String,
    totalCount: Int,
    openCount: Int,
    fullCount: Int,
    closedCount: Int,
    palette: ScheduleAtelierPalette,
    onSelectStatus: (String) -> Unit
) {
    val colors = GoSummitThemeColors.current
    val items = listOf(
        Triple("Semua", "Semua ($totalCount)", null),
        Triple("open", "Buka ($openCount)", colors.emerald),
        Triple("full", "Penuh ($fullCount)", colors.warningText),
        Triple("closed", "Tutup ($closedCount)", colors.dangerText)
    )

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items) { (key, label, dotColor) ->
            val isSelected = selectedStatus == key
            val interaction = remember { MutableInteractionSource() }
            Surface(
                shape = CircleShape,
                color = if (isSelected) colors.primarySolid else Color.Transparent,
                border = BorderStroke(0.75.dp, if (isSelected) colors.primarySolid else palette.hairline),
                modifier = Modifier
                    .pressScale(interactionSource = interaction)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = interaction,
                        indication = LocalIndication.current
                    ) { onSelectStatus(key) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (dotColor != null && !isSelected) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                    Text(
                        text = label,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else colors.textSecondary,
                        fontSize = 11.5.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleCapsuleChip(
    label: String,
    selected: Boolean,
    selectedBg: Color,
    selectedBorder: Color,
    selectedFg: Color,
    palette: ScheduleAtelierPalette,
    onClick: () -> Unit
) {
    val colors = GoSummitThemeColors.current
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
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) selectedFg else colors.textSecondary,
            fontSize = 11.5.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun AdminScheduleCardElevated(
    schedule: Schedule,
    mountainName: String,
    palette: ScheduleAtelierPalette,
    canDelete: Boolean = true,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onToggleSelect: () -> Unit = {},
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    val totalBooked = schedule.reservedCount + schedule.confirmedCount
    val capacity = schedule.capacity.coerceAtLeast(1)
    val ratio = (totalBooked.toFloat() / capacity.toFloat()).coerceIn(0f, 1f)
    val percentage = (ratio * 100).toInt()

    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(ScheduleLocale).apply {
            maximumFractionDigits = 0
        }
    }

    val (pillBg, pillDotColor, pillLabel) = when (schedule.status) {
        "open" -> Triple(colors.emeraldBg, colors.emeraldText, "Buka")
        "full" -> Triple(colors.warningBg, colors.warningText, "Penuh")
        else -> Triple(colors.dangerBg, colors.dangerText, "Tutup")
    }

    val cardInteraction = remember { MutableInteractionSource() }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.tonalCard,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 0.75.dp,
            color = if (isSelected) colors.emeraldText else palette.hairline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource = cardInteraction)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = cardInteraction,
                indication = LocalIndication.current
            ) {
                if (isSelectionMode) onToggleSelect() else onEditClick()
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp)
        ) {
            // Row 1: Date Focus + Mountain Subtitle + Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isSelectionMode) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { onToggleSelect() },
                            colors = CheckboxDefaults.colors(
                                checkedColor = colors.emeraldText,
                                checkmarkColor = Color.White
                            ),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Column {
                        Text(
                            text = formatScheduleDates(schedule.startDate, schedule.endDate),
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            fontSize = 15.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = mountainName,
                            fontFamily = PlusJakartaSansFontFamily,
                            color = colors.textSecondary,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = pillBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(pillDotColor)
                            )
                            Text(
                                text = pillLabel,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                color = pillDotColor,
                                fontSize = 10.5.sp
                            )
                        }
                    }

                    Text(
                        text = currencyFormatter.format(schedule.price),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        fontSize = 13.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Row 2: Inline Quota Occupancy Bar (zero nested box clutter)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (schedule.availableQuota > 0) {
                    val quotaColor = if (ratio >= 0.85f) colors.warningText else colors.emeraldText
                    Text(
                        text = "${schedule.availableQuota} kuota tersisa",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = quotaColor,
                        fontSize = 12.sp
                    )
                } else {
                    Text(
                        text = "Kuota Habis",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.dangerText,
                        fontSize = 12.sp
                    )
                }

                Text(
                    text = "$totalBooked / ${schedule.capacity} terisi ($percentage%)",
                    fontFamily = JetBrainsMonoFontFamily,
                    color = colors.textSecondary,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(7.dp))

            val progressColor = when {
                ratio >= 1.0f -> colors.dangerText
                ratio >= 0.75f -> colors.warningText
                else -> colors.emerald
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(palette.trackBg)
            ) {
                if (ratio > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(ratio.coerceAtLeast(0.03f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(progressColor)
                    )
                }
            }

            Spacer(modifier = Modifier.height(11.dp))
            HorizontalDivider(color = palette.hairline, thickness = 0.75.dp)
            Spacer(modifier = Modifier.height(9.dp))

            // Row 3: Deadline + Clean Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (schedule.bookingDeadline.isNotBlank()) {
                        "Batas: ${schedule.bookingDeadline}"
                    } else {
                        "Batas booking fleksibel"
                    },
                    fontFamily = PlusJakartaSansFontFamily,
                    color = colors.textMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Transparent,
                        border = BorderStroke(0.75.dp, palette.hairline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onEditClick)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Jadwal",
                                tint = colors.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Edit",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                        }
                    }

                    if (canDelete && !isSelectionMode) {
                        Surface(
                            modifier = Modifier
                                .size(31.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onDeleteClick),
                            shape = RoundedCornerShape(10.dp),
                            color = colors.dangerBg,
                            border = BorderStroke(0.75.dp, colors.dangerBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Hapus Jadwal",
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
private fun ScheduleBottomAddDock(
    colors: GoSummitColors,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to Color.Transparent,
                        0.34f to colors.bg.copy(alpha = 0.88f),
                        1.00f to colors.bg
                    )
                )
            )
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (colors.isDark) 12.dp else 8.dp,
                    shape = RoundedCornerShape(16.dp),
                    ambientColor = Color(0xFF047857).copy(alpha = 0.40f),
                    spotColor = Color(0xFF047857).copy(alpha = 0.40f)
                )
                .pressScale(interactionSource = interaction)
                .clip(RoundedCornerShape(16.dp))
                .clickable(
                    interactionSource = interaction,
                    indication = LocalIndication.current,
                    onClick = onAddClick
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
                        color = Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = "Buka Jadwal Baru",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

private fun formatScheduleDates(startDate: String, endDate: String): String {
    if (startDate.isBlank()) return "-"
    val startParsed = parseAdminScheduleDate(startDate)
    val endParsed = if (endDate.isNotBlank()) parseAdminScheduleDate(endDate) else null

    val formatter = DateTimeFormatter.ofPattern("d MMM yyyy", ScheduleLocale)

    return when {
        startParsed != null && endParsed != null -> {
            if (startParsed == endParsed) {
                startParsed.format(formatter)
            } else {
                "${startParsed.format(formatter)} – ${endParsed.format(formatter)}"
            }
        }
        startParsed != null -> startParsed.format(formatter)
        endDate.isNotBlank() && startDate != endDate -> "$startDate – $endDate"
        else -> startDate
    }
}
