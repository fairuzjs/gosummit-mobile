package com.example.gosummit.feature.hiking_time.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gosummit.core.common.Formatters
import com.example.gosummit.core.common.GoSummitConfirmButton
import com.example.gosummit.core.common.GoSummitConfirmationDialog
import com.example.gosummit.core.common.GoSummitDialogIconBadge
import com.example.gosummit.core.common.GoSummitModalVisibility
import com.example.gosummit.core.common.LocalGoSummitNotifications
import com.example.gosummit.core.common.NotificationStatus
import com.example.gosummit.domain.model.HikerPaceProfile
import com.example.gosummit.domain.model.HikingTimeMethod
import com.example.gosummit.domain.model.PackLoadCategory
import com.example.gosummit.domain.model.SchedulePlanMode
import com.example.gosummit.domain.model.SlopeCategory
import com.example.gosummit.domain.model.TrailSurfaceCondition
import com.example.gosummit.domain.model.formatClockTime
import com.example.gosummit.domain.model.formatDurationMinutesId
import com.example.gosummit.domain.model.formatHikingTimeShareText
import com.example.gosummit.feature.hiking_time.viewmodel.HikingTimeViewModel
import com.example.gosummit.ui.theme.AlpineCardSurface
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.LiquidGlassTier
import com.example.gosummit.ui.theme.ambientAlpineBackdrop
import com.example.gosummit.ui.theme.liquidGlass
import java.util.Locale
import kotlin.math.roundToInt

private const val TIME_FORMULA_INFO =
    "1. Aturan Naismith (Modifikasi Langmuir):\n" +
        "Menghitung 1 jam untuk setiap 5 km jarak datar ditambah 1 jam per 600 m kenaikan elevasi. Saat turun, koreksi Langmuir mempercepat lereng sedang (5°–12°) dan memperlambat lereng curam (> 12°).\n\n" +
        "2. Fungsi Tobler (Tobler's Hiking Function):\n" +
        "Menggunakan kurva eksponensial kecepatan v = 6 · e^(−3,5 |s + 0,05|) berdasarkan gradien aktual lereng. Umumnya lebih akurat untuk tanjakan panjang & terjal.\n\n" +
        "3. Batas Aman Putar Balik (Turn-Around Time):\n" +
        "Dihitung mundur dari pukul 17:30 agar rombongan tiba kembali di basecamp sebelum gelap."

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HikingTimeScreen(
    onNavigateBack: () -> Unit,
    viewModel: HikingTimeViewModel = viewModel()
) {
    val colors = GoSummitThemeColors.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val notifications = LocalGoSummitNotifications.current
    val idLocale = remember { Locale.forLanguageTag("id-ID") }

    var showPresetMenu by remember { mutableStateOf(false) }
    var showFormulaDialog by remember { mutableStateOf(false) }

    val result = state.result
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = colors.primarySolid,
        selectedLabelColor = Color.White,
        containerColor = colors.surfaceInset,
        labelColor = colors.textPrimary
    )

    val slopeAccent = when (result.slopeCategory) {
        SlopeCategory.GENTLE -> Color(0xFF10B981)
        SlopeCategory.MODERATE -> Color(0xFF38BDF8)
        SlopeCategory.STEEP -> Color(0xFFF59E0B)
        SlopeCategory.EXTREME -> Color(0xFFEF4444)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .ambientAlpineBackdrop(),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Estimasi Waktu Tempuh",
                            fontWeight = FontWeight.Bold,
                            color = colors.headerContent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Naismith, Tobler & Perencana Summit Attack",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.headerSubtitle
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali", tint = colors.headerContent)
                    }
                },
                actions = {
                    IconButton(onClick = { showFormulaDialog = true }) {
                        Icon(Icons.Default.Info, "Penjelasan rumus", tint = colors.skyAccent)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
        ) {
            // 1. Hero Duration Card
            item(key = "time_hero") {
                val heroShape = RoundedCornerShape(26.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(heroShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF122645), Color(0xFF1E3A5F))
                            )
                        )
                        .liquidGlass(
                            shape = heroShape,
                            tier = LiquidGlassTier.Card,
                            tintOverride = Color.Transparent,
                            borderOverride = slopeAccent.copy(alpha = 0.42f)
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = slopeAccent.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, slopeAccent.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.TrendingUp, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "${result.slopeCategory.label} · ${String.format(idLocale, "%.1f", result.averageSlopeDegrees)}° (${result.averageSlopePercent.roundToInt()}%)",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Text(
                                text = "Metode ${state.method.label}",
                                color = Color.White.copy(alpha = 0.80f),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Column {
                            Text(
                                text = "Total Estimasi Pulang-Pergi (PP)",
                                color = Color.White.copy(alpha = 0.76f),
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                text = formatDurationMinutesId(result.totalRoundTripMinutes),
                                fontSize = 42.sp,
                                fontWeight = FontWeight.Light,
                                color = Color.White
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HeroDurationPill(
                                label = "Estimasi Naik",
                                value = formatDurationMinutesId(result.ascentMinutes),
                                accent = Color(0xFF38BDF8),
                                modifier = Modifier.weight(1f)
                            )
                            HeroDurationPill(
                                label = "Estimasi Turun",
                                value = formatDurationMinutesId(result.descentMinutes),
                                accent = Color(0xFF34D399),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Text(
                            text = "Perbandingan PP — Naismith: ${formatDurationMinutesId(result.naismithRoundTripMinutes)} · Tobler: ${formatDurationMinutesId(result.toblerRoundTripMinutes)}",
                            color = Color.White.copy(alpha = 0.75f),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            // 2. Method Switcher (Naismith vs Tobler)
            item(key = "time_method") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HikingTimeMethod.entries.forEach { method ->
                        val selected = state.method == method
                        val shape = RoundedCornerShape(16.dp)
                        Surface(
                            onClick = { viewModel.selectMethod(method) },
                            shape = shape,
                            color = if (selected) colors.primarySolid else colors.surface,
                            border = BorderStroke(1.dp, if (selected) colors.primarySolid else colors.border),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = method.label,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else colors.textPrimary,
                                    fontSize = 13.5.sp
                                )
                                Text(
                                    text = method.shortDescription,
                                    color = if (selected) Color.White.copy(alpha = 0.82f) else colors.textSecondary,
                                    fontSize = 10.5.sp,
                                    lineHeight = 13.5.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 3. Summit Attack / Schedule Planner & Turn-Around Time
            item(key = "time_itinerary") {
                TimePanel {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Schedule, null, tint = colors.skyAccent, modifier = Modifier.size(20.dp))
                        Text(
                            text = "Perencana Jam Berangkat & Summit",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SchedulePlanMode.entries.forEach { mode ->
                            FilterChip(
                                selected = state.scheduleMode == mode,
                                onClick = { viewModel.selectScheduleMode(mode) },
                                label = { Text(mode.label, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                colors = chipColors,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Anchor Time Stepper
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                            .background(colors.surfaceInset)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewModel.adjustAnchorMinutes(-15) }) {
                            Text("−15m", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (state.scheduleMode == SchedulePlanMode.FROM_DEPARTURE) "Jam Berangkat" else "Target Tiba Puncak",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                            Text(
                                text = "${formatClockTime(state.anchorTimeMinutesOfDay)} WIB",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = colors.textPrimary
                            )
                        }
                        IconButton(onClick = { viewModel.adjustAnchorMinutes(+15) }) {
                            Text("+15m", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.skyAccent)
                        }
                    }

                    // Quick Clock Presets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickClockChip("01:00 Summit") { viewModel.setAnchorTime(1, 0) }
                        QuickClockChip("05:30 Sunrise") { viewModel.setAnchorTime(5, 30) }
                        QuickClockChip("07:00 Pagi") { viewModel.setAnchorTime(7, 0) }
                    }

                    HorizontalDivider(color = colors.border)

                    // 4-point itinerary timeline
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TimelineStepBox("Berangkat", formatClockTime(result.departureMinutesOfDay), colors.infoBg, colors.infoText, Modifier.weight(1f))
                        TimelineStepBox("Puncak", formatClockTime(result.summitArrivalMinutesOfDay), colors.warningBg, colors.warningText, Modifier.weight(1f))
                        TimelineStepBox("Turun", formatClockTime(result.summitDepartureMinutesOfDay), colors.purpleBg, colors.purpleText, Modifier.weight(1f))
                        TimelineStepBox("Basecamp", formatClockTime(result.basecampReturnMinutesOfDay), colors.emeraldBg, colors.emeraldText, Modifier.weight(1f))
                    }

                    // Turn-Around Time & Dark Return Warning
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (result.finishesAfterDark) colors.warningBg else colors.emeraldBg,
                        border = BorderStroke(1.dp, if (result.finishesAfterDark) colors.warningBorder else colors.emeraldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = if (result.finishesAfterDark) Icons.Default.NightsStay else Icons.Default.Flag,
                                contentDescription = null,
                                tint = if (result.finishesAfterDark) colors.warningText else colors.emeraldText,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Turn-Around Time: ${formatClockTime(result.turnAroundMinutesOfDay)} WIB",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = if (result.finishesAfterDark) colors.warningText else colors.emeraldText
                                )
                                Text(
                                    text = if (result.finishesAfterDark) {
                                        "Estimasi tiba basecamp melewati jam gelap (≥ 18:00). Wajib bawa headlamp & baterai cadangan atau majukan jam berangkat."
                                    } else {
                                        "Batas aman putar balik agar kembali ke basecamp sebelum gelap (17:30 WIB)."
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            // 4. Trail Preset + Distance & Elevation Gain
            item(key = "time_trail_params") {
                TimePanel {
                    Text(
                        text = "1. Jalur, Jarak & Kenaikan Elevasi",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    Box {
                        OutlinedTextField(
                            value = state.trailName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Preset Jalur Gunung Populer") },
                            trailingIcon = {
                                IconButton(onClick = { showPresetMenu = !showPresetMenu }) {
                                    Icon(Icons.Default.ArrowDropDown, null)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showPresetMenu = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.skyAccent,
                                unfocusedBorderColor = colors.border,
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary
                            )
                        )
                        DropdownMenu(
                            expanded = showPresetMenu,
                            onDismissRequest = { showPresetMenu = false },
                            containerColor = if (colors.isDark) AlpineCardSurface else Color.White
                        ) {
                            state.presets.forEach { preset ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "${preset.name} · ${preset.trailSubtitle} (${String.format(idLocale, "%.1f", preset.oneWayDistanceKm)} km, +${Formatters.formatIntegerId(preset.elevationGainMeters)} m)",
                                            color = colors.textPrimary
                                        )
                                    },
                                    onClick = {
                                        viewModel.selectPreset(preset)
                                        showPresetMenu = false
                                    }
                                )
                            }
                        }
                    }

                    TimeSliderRow(
                        label = "Jarak Satu Arah",
                        valueLabel = "${String.format(idLocale, "%.1f", state.oneWayDistanceKm)} km",
                        value = state.oneWayDistanceKm,
                        range = 0.5f..25f,
                        onValueChange = { viewModel.setDistanceKm((it * 2f).roundToInt() / 2f) }
                    )

                    TimeSliderRow(
                        label = "Kenaikan Elevasi (Δh)",
                        valueLabel = "+${Formatters.formatIntegerId(state.elevationGainMeters)} m",
                        value = state.elevationGainMeters.toFloat(),
                        range = 100f..3000f,
                        onValueChange = { viewModel.setElevationGain((it / 50f).roundToInt() * 50) }
                    )
                }
            }

            // 5. Hiker Pace, Load, Terrain & Rest Breaks
            item(key = "time_profile") {
                TimePanel {
                    Text(
                        text = "2. Kondisi Pendaki, Beban & Istirahat",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Kecepatan / Kebugaran (Pace)", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HikerPaceProfile.entries.forEach { pace ->
                                FilterChip(
                                    selected = state.pace == pace,
                                    onClick = { viewModel.selectPace(pace) },
                                    label = { Text(pace.label.substringBefore(" /"), fontSize = 11.5.sp, maxLines = 1) },
                                    colors = chipColors,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Beban Carrier", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PackLoadCategory.entries.forEach { load ->
                                FilterChip(
                                    selected = state.packLoad == load,
                                    onClick = { viewModel.selectPackLoad(load) },
                                    label = { Text(load.label.substringBefore(" ("), fontSize = 11.5.sp, maxLines = 1) },
                                    colors = chipColors,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Kondisi Permukaan Jalur", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TrailSurfaceCondition.entries.forEach { surf ->
                                FilterChip(
                                    selected = state.terrain == surf,
                                    onClick = { viewModel.selectTerrain(surf) },
                                    label = { Text(surf.label, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    colors = chipColors,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Istirahat per Jam Berjalan", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0, 5, 10, 15).forEach { mins ->
                                FilterChip(
                                    selected = state.restMinutesPerHour == mins,
                                    onClick = { viewModel.selectRestMinutesPerHour(mins) },
                                    label = { Text("${mins}m", fontSize = 11.5.sp) },
                                    colors = chipColors,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Durasi Istirahat / Foto di Puncak", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15, 30, 45, 60).forEach { mins ->
                                FilterChip(
                                    selected = state.summitBreakMinutes == mins,
                                    onClick = { viewModel.selectSummitBreakMinutes(mins) },
                                    label = { Text("${mins}m", fontSize = 11.5.sp) },
                                    colors = chipColors,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // 6. Copy Itinerary Button
            item(key = "time_copy") {
                Button(
                    onClick = {
                        val text = formatHikingTimeShareText(state.input, result)
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Itinerary GoSummit", text))
                        notifications.show("Estimasi waktu & itinerary disalin", NotificationStatus.Success)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ContentCopy, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Salin Estimasi & Jadwal Pendakian", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    GoSummitModalVisibility(showFormulaDialog) {
        GoSummitConfirmationDialog(
            onDismissRequest = { showFormulaDialog = false },
            containerColor = colors.surface,
            icon = {
                GoSummitDialogIconBadge(
                    imageVector = Icons.Default.Timer,
                    tint = colors.infoText,
                    containerColor = colors.infoBg,
                    borderColor = colors.infoBorder
                )
            },
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text("Metode Naismith & Tobler", fontWeight = FontWeight.Bold, color = colors.textPrimary) },
            text = { Text(TIME_FORMULA_INFO, color = colors.textSecondary) },
            confirmButton = {
                GoSummitConfirmButton(onClick = { showFormulaDialog = false }) { Text("Mengerti") }
            }
        )
    }
}

@Composable
private fun TimePanel(content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Surface(
        shape = shape,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = shape, tier = LiquidGlassTier.Card)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
private fun HeroDurationPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(label, fontSize = 10.5.sp, color = Color.White.copy(alpha = 0.72f))
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = accent
            )
        }
    }
}

@Composable
private fun TimelineStepBox(
    label: String,
    time: String,
    bg: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 9.5.sp, color = textColor.copy(alpha = 0.85f), maxLines = 1)
            Text(
                text = time,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = textColor
            )
        }
    }
}

@Composable
private fun QuickClockChip(
    label: String,
    onClick: () -> Unit
) {
    val colors = GoSummitThemeColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = colors.surfaceInset,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(Icons.Default.AccessTime, null, tint = colors.skyAccent, modifier = Modifier.size(13.dp))
            Text(label, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
        }
    }
}

@Composable
private fun TimeSliderRow(
    label: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val colors = GoSummitThemeColors.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
            Text(
                text = valueLabel,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = colors.textPrimary
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = colors.primarySolid,
                activeTrackColor = colors.primarySolid,
                inactiveTrackColor = colors.surfaceInset
            )
        )
    }
}
