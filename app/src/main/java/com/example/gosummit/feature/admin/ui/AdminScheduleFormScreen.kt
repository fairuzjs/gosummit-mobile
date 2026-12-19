package com.example.gosummit.feature.admin.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gosummit.core.common.LocalGoSummitNotifications
import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.domain.model.AdminConstants
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.feature.admin.viewmodel.AdminScheduleFormViewModel
import com.example.gosummit.ui.theme.AlpineEmeraldDark
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily
import java.text.NumberFormat
import java.util.Locale

private data class ScheduleFormAtelierPalette(
    val cardSurface: Color,
    val insetSurface: Color,
    val modalContainer: Color,
    val hairline: Color,
    val controlSurface: Color,
    val segmentTrack: Color,
    val segmentSelectedBg: Color,
    val emeraldGlow: Color,
    val emeraldBorder: Color
)

@Composable
private fun rememberScheduleFormPalette(isDark: Boolean): ScheduleFormAtelierPalette = remember(isDark) {
    if (isDark) {
        ScheduleFormAtelierPalette(
            cardSurface = Color(0xFF121C30),
            insetSurface = Color(0xFF0D1526),
            modalContainer = Color(0xFF0E1729),
            hairline = Color.White.copy(alpha = 0.08f),
            controlSurface = Color.White.copy(alpha = 0.05f),
            segmentTrack = Color(0xFF0B1322),
            segmentSelectedBg = Color(0xFF1A2742),
            emeraldGlow = AlpineEmeraldDark.copy(alpha = 0.14f),
            emeraldBorder = AlpineEmeraldDark.copy(alpha = 0.34f)
        )
    } else {
        ScheduleFormAtelierPalette(
            cardSurface = Color.White,
            insetSurface = Color(0xFFF8FAFC),
            modalContainer = Color.White,
            hairline = Color(0xFFE2E8F0),
            controlSurface = Color(0xFFF1F5F9),
            segmentTrack = Color(0xFFF1F5F9),
            segmentSelectedBg = Color.White,
            emeraldGlow = Color(0xFF059669).copy(alpha = 0.08f),
            emeraldBorder = Color(0xFF059669).copy(alpha = 0.28f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScheduleFormScreen(
    scheduleId: String? = null,
    preselectedMountainId: String? = null,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AdminScheduleFormViewModel = viewModel()
) {
    val colors = GoSummitThemeColors.current
    val palette = rememberScheduleFormPalette(colors.isDark)
    val formState by viewModel.formState.collectAsState()
    val snackbarHostState = LocalGoSummitNotifications.current

    var mountainDropdownExpanded by remember { mutableStateOf(false) }

    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
            maximumFractionDigits = 0
        }
    }

    LaunchedEffect(scheduleId, preselectedMountainId) {
        viewModel.initForm(scheduleId, preselectedMountainId)
    }

    LaunchedEffect(formState.isSavedSuccess) {
        if (formState.isSavedSuccess) {
            onNavigateBack()
        }
    }

    LaunchedEffect(formState.errorMessage, formState.successMessage) {
        val msg = formState.successMessage ?: formState.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(
                msg,
                status = if (formState.successMessage != null) NotificationStatus.Success else NotificationStatus.Error
            )
            viewModel.clearFeedback()
        }
    }

    val selectedMountain = formState.mountains.find { it.id == formState.mountainId }
    val priceVal = formState.price.toDoubleOrNull() ?: 0.0
    val capacityVal = formState.capacity.toIntOrNull() ?: 0
    val bookedCount = (formState.reservedCount.toIntOrNull() ?: 0) + (formState.confirmedCount.toIntOrNull() ?: 0)

    val submitLabel = when {
        formState.isEditMode -> "Perbarui Jadwal"
        formState.selectedDates.size > 1 -> "Buka ${formState.selectedDates.size} Jadwal Sekaligus"
        formState.selectedDates.size == 1 -> "Buka Jadwal Pendakian (1 Tanggal)"
        else -> "Buka Jadwal Pendakian"
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            ScheduleFormTopBar(
                title = if (formState.isEditMode) "Edit Jadwal Pendakian" else "Buka Jadwal Baru",
                subtitle = if (formState.isEditMode) "PERBARUI KUOTA & TARIF" else "PEMBUKAAN KUOTA HARIAN",
                isSaving = formState.isSaving,
                palette = palette,
                onBack = onNavigateBack,
                onSave = { viewModel.saveSchedule() }
            )
        },
        containerColor = colors.bg
    ) { innerPadding ->
        if (formState.isLoadingData) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = colors.emerald,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(30.dp)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(top = 18.dp, bottom = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    // Edit-mode current occupancy snapshot
                    if (formState.isEditMode) {
                        EditOccupancySnapshotCard(
                            bookedCount = bookedCount,
                            capacity = capacityVal,
                            confirmedCount = formState.confirmedCount.toIntOrNull() ?: 0,
                            reservedCount = formState.reservedCount.toIntOrNull() ?: 0,
                            palette = palette
                        )
                    }

                    // Section 1: Gunung Tujuan
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FormSectionEyebrow(
                            title = "GUNUNG TUJUAN",
                            trailingBadge = if (formState.mountains.size <= 1) "WILAYAH POSKO" else null
                        )

                        MountainTargetSelector(
                            mountains = formState.mountains,
                            selectedMountain = selectedMountain,
                            fallbackMountainId = formState.mountainId,
                            expanded = mountainDropdownExpanded,
                            onExpandedChange = { mountainDropdownExpanded = it },
                            onSelectMountain = { mountain ->
                                viewModel.onMountainIdChange(mountain.id)
                                mountainDropdownExpanded = false
                            },
                            palette = palette
                        )
                    }

                    // Section 2: Tanggal Pendakian (zero double-box nesting)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FormSectionEyebrow(
                            title = if (formState.isEditMode) "TANGGAL PENDAKIAN" else "PILIH TANGGAL PENDAKIAN",
                            trailingBadge = if (formState.selectedDates.isNotEmpty()) {
                                if (formState.isEditMode) "1 TANGGAL" else "${formState.selectedDates.size} HARI"
                            } else {
                                null
                            }
                        )

                        AdminMultiSelectCalendarView(
                            selectedDates = formState.selectedDates,
                            onDateToggled = { viewModel.onDateToggled(it) },
                            onDatesBatchAdded = { viewModel.onDatesBatchAdded(it) },
                            onClearAll = { viewModel.onClearAllDates() },
                            onRemoveDate = { viewModel.onRemoveDate(it) },
                            isSingleSelect = formState.isEditMode
                        )
                    }

                    // Section 3: Tarif, Kapasitas & Status
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FormSectionEyebrow(title = "TARIF & KUOTA HARIAN")

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(palette.cardSurface)
                                .border(0.75.dp, palette.hairline, RoundedCornerShape(18.dp))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Tarif Tiket
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Tarif Tiket per Pendaki",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = colors.textPrimary
                                    )
                                    if (priceVal > 0.0) {
                                        Text(
                                            text = "${currencyFormatter.format(priceVal)} / org",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.5.sp,
                                            color = colors.emeraldText
                                        )
                                    }
                                }

                                AtelierNumericInputBox(
                                    value = formState.price,
                                    onValueChange = { viewModel.onPriceChange(it) },
                                    placeholder = "150000",
                                    prefix = "Rp",
                                    palette = palette
                                )
                            }

                            HorizontalDivider(thickness = 0.75.dp, color = palette.hairline)

                            // Kapasitas Kuota
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Kapasitas Kuota Harian",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "Maks. pendaki / hari",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.sp,
                                        color = colors.textMuted
                                    )
                                }

                                AtelierNumericInputBox(
                                    value = formState.capacity,
                                    onValueChange = { viewModel.onCapacityChange(it) },
                                    placeholder = "50",
                                    suffix = "orang",
                                    palette = palette
                                )

                                // Quick-fill quota presets
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("25", "50", "75", "100", "150").forEach { preset ->
                                        val isCurrent = formState.capacity == preset
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(if (isCurrent) palette.emeraldGlow else palette.controlSurface)
                                                .border(
                                                    0.75.dp,
                                                    if (isCurrent) palette.emeraldBorder else palette.hairline,
                                                    CircleShape
                                                )
                                                .clickable { viewModel.onCapacityChange(preset) }
                                                .padding(horizontal = 12.dp, vertical = 5.dp)
                                        ) {
                                            Text(
                                                text = "$preset org",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 11.sp,
                                                color = if (isCurrent) colors.emeraldText else colors.textSecondary
                                            )
                                        }
                                    }
                                }

                                if (formState.isEditMode && capacityVal in 1 until bookedCount) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(colors.warningBg)
                                            .border(0.75.dp, colors.warningBorder, RoundedCornerShape(10.dp))
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.WarningAmber,
                                            contentDescription = null,
                                            tint = colors.warningText,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Kapasitas di bawah jumlah pendaki terdaftar ($bookedCount orang).",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 11.5.sp,
                                            color = colors.warningText,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(thickness = 0.75.dp, color = palette.hairline)

                            // Status Pembukaan Tiket (3-Segment Atelier Control)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Status Pembukaan Tiket",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = colors.textPrimary
                                )

                                ScheduleStatusSegmentedControl(
                                    selectedStatus = formState.status,
                                    onStatusSelected = { viewModel.onStatusChange(it) },
                                    palette = palette
                                )
                            }
                        }
                    }

                    // Batch Calculation Summary (multi-date create mode)
                    if (!formState.isEditMode && formState.selectedDates.isNotEmpty()) {
                        val dayCount = formState.selectedDates.size
                        val totalQuota = dayCount * capacityVal
                        val totalRevenue = totalQuota * priceVal

                        BatchScheduleSummaryCard(
                            dayCount = dayCount,
                            totalQuota = totalQuota,
                            formattedRevenue = currencyFormatter.format(totalRevenue),
                            palette = palette
                        )
                    }
                }

                // Sticky Bottom Save Dock
                ScheduleFormBottomDock(
                    label = submitLabel,
                    isSaving = formState.isSaving,
                    onClick = { viewModel.saveSchedule() },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}

@Composable
private fun ScheduleFormTopBar(
    title: String,
    subtitle: String,
    isSaving: Boolean,
    palette: ScheduleFormAtelierPalette,
    onBack: () -> Unit,
    onSave: () -> Unit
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
                        text = title,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = colors.textPrimary,
                        letterSpacing = (-0.3).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.sp,
                        color = colors.textMuted,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(palette.emeraldGlow)
                    .border(0.75.dp, palette.emeraldBorder, CircleShape)
                    .clickable(enabled = !isSaving, onClick = onSave)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = colors.emeraldText
                    )
                } else {
                    Text(
                        text = "Simpan",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        color = colors.emeraldText
                    )
                }
            }
        }
        HorizontalDivider(thickness = 0.75.dp, color = palette.hairline)
    }
}

@Composable
private fun FormSectionEyebrow(
    title: String,
    trailingBadge: String? = null
) {
    val colors = GoSummitThemeColors.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.5.sp,
            color = colors.textMuted,
            letterSpacing = 1.1.sp
        )
        if (!trailingBadge.isNullOrBlank()) {
            Text(
                text = trailingBadge,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.5.sp,
                color = colors.emeraldText,
                letterSpacing = 0.6.sp
            )
        }
    }
}

@Composable
private fun EditOccupancySnapshotCard(
    bookedCount: Int,
    capacity: Int,
    confirmedCount: Int,
    reservedCount: Int,
    palette: ScheduleFormAtelierPalette
) {
    val colors = GoSummitThemeColors.current
    val remaining = (capacity - bookedCount).coerceAtLeast(0)
    val progress = if (capacity > 0) (bookedCount.toFloat() / capacity).coerceIn(0f, 1f) else 0f
    val barColor = when {
        bookedCount > capacity && capacity > 0 -> colors.dangerText
        progress >= 0.9f -> colors.warningText
        else -> colors.emerald
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.cardSurface)
            .border(0.75.dp, palette.hairline, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "OKUPANSI SAAT INI",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    color = colors.textMuted,
                    letterSpacing = 0.9.sp
                )
                Text(
                    text = "$bookedCount terisi · $remaining tersisa",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    color = colors.textPrimary
                )
            }

            Text(
                text = "$confirmedCount lunas · $reservedCount tunggu",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = colors.textSecondary
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(palette.controlSurface)
        ) {
            if (progress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(barColor)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MountainTargetSelector(
    mountains: List<Mountain>,
    selectedMountain: Mountain?,
    fallbackMountainId: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelectMountain: (Mountain) -> Unit,
    palette: ScheduleFormAtelierPalette
) {
    val colors = GoSummitThemeColors.current
    val displayTitle = selectedMountain?.name
        ?: if (fallbackMountainId.isNotBlank()) "Gunung ID: $fallbackMountainId" else "Pilih Gunung Tujuan"
    val displaySubtitle = selectedMountain?.province?.takeIf { it.isNotBlank() }

    if (mountains.size <= 1) {
        // Clean locked card for single-mountain Basecamp Manager
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.cardSurface)
                .border(0.75.dp, palette.hairline, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                    text = displayTitle,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (displaySubtitle != null) {
                    Text(
                        text = displaySubtitle,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(colors.emerald)
            )
        }
    } else {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = onExpandedChange,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.cardSurface)
                    .border(
                        0.75.dp,
                        if (expanded) colors.emerald else palette.hairline,
                        RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                        text = displayTitle,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (displaySubtitle != null) {
                        Text(
                            text = displaySubtitle,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Pilih Gunung",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            // 100% solid opaque dropdown menu
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { onExpandedChange(false) },
                containerColor = palette.modalContainer
            ) {
                mountains.forEach { mountain ->
                    val isSelected = mountain.id == selectedMountain?.id
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(
                                    text = mountain.name,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = if (isSelected) colors.emeraldText else colors.textPrimary
                                )
                                if (mountain.province.isNotBlank()) {
                                    Text(
                                        text = mountain.province,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 11.5.sp,
                                        color = colors.textMuted
                                    )
                                }
                            }
                        },
                        onClick = { onSelectMountain(mountain) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AtelierNumericInputBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    palette: ScheduleFormAtelierPalette,
    prefix: String? = null,
    suffix: String? = null
) {
    val colors = GoSummitThemeColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(palette.insetSurface)
            .border(0.75.dp, palette.hairline, RoundedCornerShape(13.dp))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (!prefix.isNullOrBlank()) {
            Text(
                text = prefix,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = colors.textMuted
            )
        }

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.5.sp,
                color = colors.textPrimary
            ),
            cursorBrush = SolidColor(colors.emerald),
            modifier = Modifier.weight(1f),
            decorationBox = { innerTextField ->
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 15.sp,
                        color = colors.textMuted.copy(alpha = 0.55f)
                    )
                }
                innerTextField()
            }
        )

        if (!suffix.isNullOrBlank()) {
            Text(
                text = suffix,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                color = colors.textMuted
            )
        }
    }
}

@Composable
private fun ScheduleStatusSegmentedControl(
    selectedStatus: String,
    onStatusSelected: (String) -> Unit,
    palette: ScheduleFormAtelierPalette
) {
    val colors = GoSummitThemeColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(palette.segmentTrack)
            .border(0.75.dp, palette.hairline, RoundedCornerShape(13.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        AdminConstants.SCHEDULE_STATUSES.forEach { (statusKey, _) ->
            val isSelected = selectedStatus == statusKey
            val shortLabel = when (statusKey) {
                "open" -> "Buka"
                "full" -> "Penuh"
                "closed" -> "Tutup"
                else -> statusKey
            }
            val dotColor = when (statusKey) {
                "open" -> colors.emerald
                "full" -> colors.warningText
                "closed" -> colors.dangerText
                else -> colors.textMuted
            }
            val activeTextColor = when (statusKey) {
                "open" -> colors.emeraldText
                "full" -> colors.warningText
                "closed" -> colors.dangerText
                else -> colors.textPrimary
            }
            val segmentBg by animateColorAsState(
                targetValue = if (isSelected) palette.segmentSelectedBg else Color.Transparent,
                label = "scheduleStatusSegmentBg"
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(segmentBg)
                    .then(
                        if (isSelected) {
                            Modifier.border(0.75.dp, dotColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onStatusSelected(statusKey) },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) dotColor else dotColor.copy(alpha = 0.4f))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = shortLabel,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.5.sp,
                    color = if (isSelected) activeTextColor else colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun BatchScheduleSummaryCard(
    dayCount: Int,
    totalQuota: Int,
    formattedRevenue: String,
    palette: ScheduleFormAtelierPalette
) {
    val colors = GoSummitThemeColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.emeraldGlow)
            .border(0.75.dp, palette.emeraldBorder, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = "TOTAL KUOTA ($dayCount HARI)",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                color = colors.emeraldText,
                letterSpacing = 0.7.sp
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "$totalQuota",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = colors.textPrimary
                )
                Text(
                    text = "tiket",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.sp,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .width(0.75.dp)
                .height(34.dp)
                .background(palette.emeraldBorder)
        )

        Column(
            modifier = Modifier
                .weight(1.15f)
                .padding(start = 16.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = "POTENSI RETRIBUSI",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                color = colors.emeraldText,
                letterSpacing = 0.7.sp
            )
            Text(
                text = formattedRevenue,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = colors.emeraldText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ScheduleFormBottomDock(
    label: String,
    isSaving: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = GoSummitThemeColors.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        colors.bg.copy(alpha = 0.92f),
                        colors.bg
                    )
                )
            )
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(AlpineEmeraldDark)
                .clickable(enabled = !isSaving, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.2.dp,
                    color = Color.White
                )
            } else {
                Text(
                    text = label,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    color = Color.White
                )
            }
        }
    }
}
